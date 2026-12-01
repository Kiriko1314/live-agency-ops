package org.dromara.business.stats.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.dromara.business.domain.Product;
import org.dromara.business.domain.Rule;
import org.dromara.business.domain.SelectionPlan;
import org.dromara.business.domain.VariantMap;
import org.dromara.business.mapper.ProductMapper;
import org.dromara.business.mapper.RuleMapper;
import org.dromara.business.mapper.SelectionPlanMapper;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.business.mapper.SupplySurfaceMapper;
import org.dromara.business.mapper.VariantMapMapper;
import org.dromara.business.review.core.AcAutomaton;
import org.dromara.business.review.core.VariantNormalizer;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 选品中心：商品库 / 选品会排品 / 合规预检（复用审查引擎 AC 自动机）
 * 预估 GMV 口径：单价 × 坑位分钟 × 6 件/分钟。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/selection")
public class SelectionController extends BaseController {

    private final SupplySurfaceMapper supplyMapper;
    private final SurfaceMapper surfaceMapper;
    private final ProductMapper productMapper;
    private final SelectionPlanMapper planMapper;
    private final RuleMapper ruleMapper;
    private final VariantMapMapper variantMapMapper;

    @SaCheckPermission("business:selection:list")
    @GetMapping("/products")
    public R<List<Map<String, Object>>> products() {
        return R.ok(supplyMapper.selectProducts());
    }

    @SaCheckPermission("business:selection:list")
    @GetMapping("/sessions")
    public R<List<Map<String, Object>>> sessions() {
        return R.ok(surfaceMapper.selectSessions());
    }

    @SaCheckPermission("business:selection:list")
    @GetMapping("/plan/{id}")
    public R<Map<String, Object>> plan(@PathVariable("id") Long id) {
        List<Map<String, Object>> rows = supplyMapper.selectPlanFull(id);
        double total = 0;
        for (Map<String, Object> r : rows) {
            double est = num(r.get("price")) * num(r.get("slotMinutes")) * 6;
            r.put("estGmv", Math.round(est));
            total += est;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("items", rows);
        data.put("estTotal", Math.round(total));
        return R.ok(data);
    }

    @Transactional(rollbackFor = Exception.class)
    @SaCheckPermission("business:selection:edit")
    @PostMapping("/plan/{id}")
    public R<Void> savePlan(@PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
        List<Map<String, Object>> items = castItems(body.get("items"));
        planMapper.delete(new LambdaQueryWrapper<SelectionPlan>().eq(SelectionPlan::getSessionId, id));
        int seq = 1;
        for (Map<String, Object> it : items) {
            Long productId = Long.valueOf(String.valueOf(it.get("productId")));
            if (productMapper.selectById(productId) == null) {
                throw new IllegalArgumentException("商品不存在: " + productId);
            }
            SelectionPlan p = new SelectionPlan();
            p.setSessionId(id);
            p.setProductId(productId);
            p.setSeq(seq++);
            p.setSlotMinutes(it.get("slotMinutes") != null ? Integer.parseInt(String.valueOf(it.get("slotMinutes"))) : 5);
            p.setScriptText(it.get("scriptText") == null ? null : String.valueOf(it.get("scriptText")));
            p.setStatus(it.get("status") == null ? "待讲" : String.valueOf(it.get("status")));
            planMapper.insert(p);
        }
        return R.ok();
    }

    @Transactional(rollbackFor = Exception.class)
    @SaCheckPermission("business:selection:edit")
    @PostMapping("/copy")
    public R<Void> copy(@RequestBody Map<String, Object> body) {
        Long from = Long.valueOf(String.valueOf(body.get("from")));
        Long to = Long.valueOf(String.valueOf(body.get("to")));
        if (from.equals(to)) {
            return R.fail("源场次与目标场次相同");
        }
        List<Map<String, Object>> src = supplyMapper.selectPlanFull(from);
        if (src.isEmpty()) {
            return R.fail("源场次暂无排品");
        }
        planMapper.delete(new LambdaQueryWrapper<SelectionPlan>().eq(SelectionPlan::getSessionId, to));
        for (Map<String, Object> r : src) {
            SelectionPlan p = new SelectionPlan();
            p.setSessionId(to);
            p.setProductId(((Number) r.get("productId")).longValue());
            p.setSeq(((Number) r.get("seq")).intValue());
            p.setSlotMinutes(((Number) r.get("slotMinutes")).intValue());
            p.setScriptText(r.get("scriptText") == null ? null : String.valueOf(r.get("scriptText")));
            p.setStatus("待讲");
            planMapper.insert(p);
        }
        return R.ok();
    }

    /**
     * 合规预检：商品名+供应商过一遍启用规则（AC 自动机 + 变体还原），命中则标高风险待预检。
     */
    @SaCheckPermission("business:selection:edit")
    @PostMapping("/precheck/{productId}")
    public R<Map<String, Object>> precheck(@PathVariable("productId") Long productId) {
        Product p = productMapper.selectById(productId);
        if (p == null) {
            return R.fail("商品不存在");
        }
        VariantNormalizer normalizer = new VariantNormalizer();
        variantMapMapper.selectList(new LambdaQueryWrapper<VariantMap>().eq(VariantMap::getDeleted, 0))
            .forEach(v -> normalizer.addMapping(v.getVariantForm(), v.getStandardForm()));
        AcAutomaton ac = new AcAutomaton();
        for (Rule r : ruleMapper.selectList(new LambdaQueryWrapper<Rule>().eq(Rule::getEnabled, 1))) {
            if (r.getPattern() != null && !r.getPattern().isEmpty()) {
                ac.addPattern(normalizer.normalizeBase(r.getPattern()));
            }
        }
        ac.build();
        String text = p.getProductName() + " " + (p.getSupplier() == null ? "" : p.getSupplier());
        Set<String> hits = new LinkedHashSet<>();
        ac.match(normalizer.normalizeBase(text)).forEach(h -> hits.add(h.word()));
        ac.match(normalizer.normalize(text)).forEach(h -> hits.add(h.word()));
        boolean passed = hits.isEmpty();
        if (!passed) {
            p.setRiskLevel("高");
            p.setStatus("待预检");
        } else if ("待预检".equals(p.getStatus())) {
            p.setStatus("在库");
        }
        productMapper.updateById(p);
        Map<String, Object> data = new HashMap<>();
        data.put("passed", passed);
        data.put("hits", new ArrayList<>(hits));
        data.put("riskLevel", p.getRiskLevel());
        data.put("status", p.getStatus());
        return R.ok(data);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castItems(Object o) {
        if (o instanceof List<?> l) {
            return (List<Map<String, Object>>) l;
        }
        return List.of();
    }

    private static double num(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }
}
package org.dromara.business.stats.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.business.domain.Settlement;
import org.dromara.business.mapper.SettlementMapper;
import org.dromara.business.mapper.SupplySurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * 结算中心：汇总 / 账期泳道 / 分账明细 / 标记结算 / 生成结算单
 * 分账口径：平台费 6%；主播分成 金牌20% 银牌15% 铜牌10% 其他8%；毛利 = 应结 - 平台费 - 分成 - 成本。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/settlement")
public class SettlementController extends BaseController {

    private final SupplySurfaceMapper supplyMapper;
    private final SettlementMapper settlementMapper;

    @SaCheckPermission("business:settlement:list")
    @GetMapping("/summary")
    public R<Map<String, Object>> summary() {
        List<Map<String, Object>> groups = supplyMapper.selectSettlementSummary();
        Map<String, Object> data = new HashMap<>();
        double pending = 0, settled = 0, overdue = 0, monthGross = 0;
        int pendingCnt = 0, settledCnt = 0, overdueCnt = 0;
        LocalDate now = LocalDate.now();
        for (Map<String, Object> g : groups) {
            String s = String.valueOf(g.get("status"));
            double amt = num(g.get("amount"));
            if ("待结算".equals(s)) { pending = amt; pendingCnt = (int) num(g.get("cnt")); }
            if ("已结算".equals(s)) { settled = amt; settledCnt = (int) num(g.get("cnt")); }
            if ("逾期".equals(s)) { overdue = amt; overdueCnt = (int) num(g.get("cnt")); }
        }
        for (Map<String, Object> r : supplyMapper.selectSettlements()) {
            // 本月毛利口径：本月入账（created_at）结算单的毛利合计
            Object sa = r.get("createdAt");
            LocalDate ld = toLocal(sa);
            if (ld != null && ld.getMonth() == now.getMonth() && ld.getYear() == now.getYear()) {
                monthGross += num(r.get("grossProfit"));
            }
        }
        data.put("pending", pending);
        data.put("pendingCnt", pendingCnt);
        data.put("settled", settled);
        data.put("settledCnt", settledCnt);
        data.put("overdue", overdue);
        data.put("overdueCnt", overdueCnt);
        data.put("monthGross", Math.round(monthGross));
        return R.ok(data);
    }

    @SaCheckPermission("business:settlement:list")
    @GetMapping("/list")
    public R<Map<String, Object>> list() {
        List<Map<String, Object>> rows = supplyMapper.selectSettlements();
        LocalDate today = LocalDate.now();
        Map<String, List<Map<String, Object>>> lanes = new LinkedHashMap<>();
        lanes.put("已逾期", new ArrayList<>());
        lanes.put("7天内", new ArrayList<>());
        lanes.put("30天内", new ArrayList<>());
        lanes.put("更晚", new ArrayList<>());
        lanes.put("已结算", new ArrayList<>());
        for (Map<String, Object> r : rows) {
            String lane;
            if ("已结算".equals(r.get("status"))) {
                lane = "已结算";
            } else {
                LocalDate due = toLocal(r.get("dueDate"));
                if (due == null || !due.isAfter(today)) lane = "已逾期";
                else if (!due.isAfter(today.plusDays(7))) lane = "7天内";
                else if (!due.isAfter(today.plusDays(30))) lane = "30天内";
                else lane = "更晚";
            }
            r.put("lane", lane);
            lanes.get(lane).add(r);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("lanes", lanes);
        return R.ok(data);
    }

    @SaCheckPermission("business:settlement:settle")
    @PostMapping("/settle/{id}")
    public R<Void> settle(@PathVariable("id") Long id) {
        Settlement s = settlementMapper.selectById(id);
        if (s == null) {
            return R.fail("结算单不存在");
        }
        if ("已结算".equals(s.getStatus())) {
            return R.fail("该单已结算");
        }
        s.setStatus("已结算");
        s.setSettledAt(new Date());
        settlementMapper.updateById(s);
        return R.ok();
    }

    @SaCheckPermission("business:settlement:settle")
    @PostMapping("/generate")
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> generate() {
        List<Map<String, Object>> orders = supplyMapper.selectOrdersWithoutSettlement();
        int n = 0;
        for (Map<String, Object> o : orders) {
            BigDecimal amount = BigDecimal.valueOf(num(o.get("amount")));
            BigDecimal fee = amount.multiply(BigDecimal.valueOf(0.06)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal rate = switch (String.valueOf(o.get("anchorLevel"))) {
                case "金牌" -> BigDecimal.valueOf(0.20);
                case "银牌" -> BigDecimal.valueOf(0.15);
                case "铜牌" -> BigDecimal.valueOf(0.10);
                default -> BigDecimal.valueOf(0.08);
            };
            BigDecimal share = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal cost = BigDecimal.valueOf(num(o.get("cost")));
            Settlement s = new Settlement();
            s.setOrderId(((Number) o.get("orderId")).longValue());
            s.setAnchorId(o.get("anchorId") == null ? null : ((Number) o.get("anchorId")).longValue());
            s.setSettleAmount(amount);
            s.setPlatformFee(fee);
            s.setAnchorShare(share);
            s.setCost(cost);
            s.setGrossProfit(amount.subtract(fee).subtract(share).subtract(cost));
            s.setStatus("待结算");
            s.setDueDate(Date.from(LocalDate.now().plusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant()));
            settlementMapper.insert(s);
            n++;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("generated", n);
        return R.ok(data);
    }

    private LocalDate toLocal(Object o) {
        if (o instanceof java.sql.Date sd) {
            return sd.toLocalDate();
        }
        if (o instanceof Date d) {
            return new Date(d.getTime()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (o instanceof LocalDate ld) return ld;
        if (o instanceof java.time.LocalDateTime ldt) return ldt.toLocalDate();
        if (o != null) {
            try {
                return LocalDate.parse(String.valueOf(o).substring(0, 10));
            } catch (Exception ignored) {
            }
        }
        return null;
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
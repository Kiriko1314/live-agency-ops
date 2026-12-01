package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * 合规驾驶舱：合规任务流图谱、主播×命中来源热力、违规/整改趋势、规则命中 Top
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/cockpit")
public class ComplianceCockpitController extends BaseController {

    private final SurfaceMapper surfaceMapper;

    @GetMapping("/compliance")
    public R<Map<String, Object>> compliance() {
        Map<String, Object> s = surfaceMapper.selectComplianceSummary();
        Map<String, Object> risk = surfaceMapper.selectRiskSummary();
        long violationTotal = l(s.get("violationTotal"));
        long rectifyTotal = l(s.get("rectifyTotal"));
        long rectifyDone = l(s.get("rectifyDone"));
        long overdue = l(s.get("rectifyOverdue"));
        long pendingTasks = l(s.get("pendingTasks"));
        long materialsPending = l(s.get("materialsPending"));
        long rulePending = l(s.get("rulePending"));
        long recheckPending = l(s.get("recheckPending"));

        Map<String, Object> kpis = new HashMap<>();
        kpis.put("avgScore", s.get("avgScore"));
        kpis.put("violationTotal", violationTotal);
        kpis.put("rectifyTotal", rectifyTotal);
        kpis.put("rectifyDone", rectifyDone);
        kpis.put("rectifyRate", rate(rectifyDone, rectifyTotal));
        kpis.put("overdue", overdue);
        kpis.put("pendingTasks", pendingTasks);
        kpis.put("materialsPending", materialsPending);
        kpis.put("rulePending", rulePending);
        kpis.put("recheckPending", recheckPending);

        // 任务流图谱
        List<Map<String, Object>> nodes = new ArrayList<>();
        nodes.add(node("待审素材", materialsPending, "warn", "/liveOps/materials"));
        nodes.add(node("审查任务", pendingTasks, "wait", "/complianceCenter/workbench"));
        nodes.add(node("违规项", violationTotal, "bad", "/complianceCenter/rectify"));
        nodes.add(node("整改中", Math.max(0, rectifyTotal - rectifyDone), "warn", "/complianceCenter/rectify"));
        nodes.add(node("待复审", recheckPending, "wait", "/complianceCenter/rectify"));
        nodes.add(node("已闭环", rectifyDone, "ok", "/complianceCenter/dashboard"));

        List<Map<String, Object>> links = new ArrayList<>();
        links.add(link("待审素材", "审查任务", pendingTasks));
        links.add(link("审查任务", "违规项", Math.max(pendingTasks, violationTotal)));
        links.add(link("违规项", "整改中", Math.max(1, rectifyTotal)));
        links.add(link("整改中", "待复审", Math.max(1, recheckPending)));
        links.add(link("待复审", "已闭环", Math.max(1, rectifyDone)));
        Map<String, Object> flow = new HashMap<>();
        flow.put("nodes", nodes);
        flow.put("links", links);

        // 14 日趋势
        Map<String, Long> vio = byDate(surfaceMapper.selectViolationTrend());
        Map<String, Long> done = byDate(surfaceMapper.selectRectifyTrend());
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(13);
        for (int i = 0; i < 14; i++) {
            LocalDate d = start.plusDays(i);
            String key = d.toString();
            Map<String, Object> item = new HashMap<>();
            item.put("date", key.substring(5));
            item.put("violations", vio.getOrDefault(key, 0L));
            item.put("done", done.getOrDefault(key, 0L));
            trend.add(item);
        }

        Map<String, Object> todos = new HashMap<>();
        todos.put("待复核", pendingTasks);
        todos.put("待复审", recheckPending);
        todos.put("证照临期", l(risk.get("certDue")));
        todos.put("合同临期", l(risk.get("contractDue")));
        todos.put("规则待发布", rulePending);

        Map<String, Object> data = new HashMap<>();
        data.put("kpis", kpis);
        data.put("flow", flow);
        data.put("heat", surfaceMapper.selectComplianceHeat());
        data.put("trend", trend);
        data.put("topRules", surfaceMapper.selectComplianceTopRules());
        data.put("todos", todos);
        data.put("materialTotal", surfaceMapper.countMaterials());
        return R.ok(data);
    }

    private static Map<String, Object> node(String name, long value, String status, String path) {
        Map<String, Object> n = new HashMap<>();
        n.put("name", name);
        n.put("value", value);
        n.put("status", status);
        n.put("path", path);
        return n;
    }

    private static Map<String, Object> link(String source, String target, long value) {
        Map<String, Object> l = new HashMap<>();
        l.put("source", source);
        l.put("target", target);
        l.put("value", Math.max(1, value));
        return l;
    }

    private static Map<String, Long> byDate(List<Map<String, Object>> rows) {
        Map<String, Long> m = new HashMap<>();
        for (Map<String, Object> r : rows) {
            Object d = r.get("d");
            String key = d instanceof java.sql.Date sqlDate ? sqlDate.toLocalDate().toString()
                : d instanceof LocalDate ld ? ld.toString() : String.valueOf(d);
            m.put(key.length() >= 10 ? key.substring(0, 10) : key, l(r.get("cnt")));
        }
        return m;
    }

    private static long l(Object o) {
        if (o == null) return 0L;
        if (o instanceof Number n) return n.longValue();
        return Long.parseLong(o.toString());
    }

    private static BigDecimal rate(long part, long total) {
        if (total <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP);
    }
}

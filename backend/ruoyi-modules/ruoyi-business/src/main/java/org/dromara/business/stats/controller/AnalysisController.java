package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.AnalysisMapper;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 分析页聚合：内容生产分析 / 违规与整改分析
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/stats")
public class AnalysisController extends BaseController {

    private final AnalysisMapper analysisMapper;
    private final SurfaceMapper surfaceMapper;

    private static final DateTimeFormatter MM_DD = DateTimeFormatter.ofPattern("MM-dd");

    @GetMapping("/contentAnalysis")
    public R<Map<String, Object>> contentAnalysis() {
        List<Map<String, Object>> rows = analysisMapper.selectMaterialRows();
        Map<String, Long> status = new LinkedHashMap<>();
        Map<String, Long> types = new LinkedHashMap<>();
        double ageSum = 0;
        int pending = 0;
        int rejected = 0;
        for (Map<String, Object> r : rows) {
            String st = String.valueOf(r.get("status"));
            status.merge(st, 1L, Long::sum);
            types.merge(String.valueOf(r.get("type")), 1L, Long::sum);
            if ("已驳回".equals(st)) rejected++;
            if (!"已归档".equals(st)) {
                LocalDate created = toDate(r.get("createdAt"));
                long age = created == null ? 0 : ChronoUnit.DAYS.between(created, LocalDate.now());
                r.put("ageDays", Math.max(0, age));
                ageSum += Math.max(0, age);
                pending++;
            } else {
                r.put("ageDays", 0);
            }
        }
        long total = rows.size();
        long unsubmitted = status.getOrDefault("未提交", 0L);
        long reviewing = status.getOrDefault("审查中", 0L);
        long recheck = status.getOrDefault("待复核", 0L);
        long archived = status.getOrDefault("已归档", 0L);

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("total", total);
        kpis.put("unsubmitted", unsubmitted);
        kpis.put("reviewing", reviewing);
        kpis.put("pendingRecheck", recheck);
        kpis.put("rejected", rejected);
        kpis.put("archived", archived);
        kpis.put("rejectRate", total == 0 ? 0 : Math.round(rejected * 1000.0 / total) / 10.0);
        kpis.put("avgPendingDays", pending == 0 ? 0 : Math.round(ageSum * 10 / pending) / 10.0);

        List<Map<String, Object>> statusDist = new ArrayList<>();
        status.forEach((k, v) -> statusDist.add(Map.of("name", k, "value", v)));
        List<Map<String, Object>> typeDist = new ArrayList<>();
        types.forEach((k, v) -> typeDist.add(Map.of("name", k, "value", v)));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpis", kpis);
        data.put("statusDist", statusDist);
        data.put("typeDist", typeDist);
        data.put("trend", mergeTrend(analysisMapper.selectMaterialCreatedTrend(),
            analysisMapper.selectSubmitTrend(), analysisMapper.selectRejectTrend()));
        data.put("topOwners", analysisMapper.selectTopOwners());
        data.put("feedback", analysisMapper.selectReviewFeedback());
        data.put("rows", rows);
        return R.ok(data);
    }

    @GetMapping("/violationAnalysis")
    public R<Map<String, Object>> violationAnalysis() {
        Map<String, Object> summary = surfaceMapper.selectComplianceSummary();
        List<Map<String, Object>> bySev = analysisMapper.selectViolationBySeverity();
        List<Map<String, Object>> byType = analysisMapper.selectViolationByType();
        long total = byType.stream().mapToLong(x -> num(x.get("cnt"))).sum();
        long high = bySev.stream().filter(s -> "高".equals(s.get("name")) || "严重".equals(s.get("name")))
            .mapToLong(x -> num(x.get("cnt"))).sum();

        long rectTotal = num(summary == null ? null : summary.get("rectifyTotal"));
        long rectDone = num(summary == null ? null : summary.get("rectifyDone"));
        long overdue = num(summary == null ? null : summary.get("rectifyOverdue"));
        long recheck = num(summary == null ? null : summary.get("recheckPending"));

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("total", total);
        kpis.put("high", high);
        kpis.put("highRate", total == 0 ? 0 : Math.round(high * 1000.0 / total) / 10.0);
        kpis.put("rectifyRate", rectTotal == 0 ? 0 : Math.round(rectDone * 100.0 / rectTotal));
        kpis.put("rectifyTotal", rectTotal);
        kpis.put("rectifyDone", rectDone);
        kpis.put("overdue", overdue);
        kpis.put("recheckPending", recheck);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpis", kpis);
        data.put("bySeverity", bySev);
        data.put("byType", byType);
        data.put("trend", mergeTrend(analysisMapper.selectViolationTrend(),
            analysisMapper.selectRectifyDoneTrend(), List.of()));
        data.put("topRules", surfaceMapper.selectComplianceTopRules());
        data.put("topAnchors", analysisMapper.selectViolationTopAnchors());
        data.put("rectifies", analysisMapper.selectRectifyRows());
        data.put("violations", analysisMapper.selectViolationRows());
        return R.ok(data);
    }

    @GetMapping("/anchorReadiness")
    public R<Map<String, Object>> anchorReadiness() {
        List<Map<String, Object>> anchors = analysisMapper.selectReadinessAnchors();
        List<Map<String, Object>> certs = analysisMapper.selectReadinessCerts();
        List<Map<String, Object>> contracts = analysisMapper.selectReadinessContracts();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> c : certs) {
            Map<String, Object> r = new LinkedHashMap<>(c);
            r.put("kind", "证照");
            r.put("type", c.get("kind"));
            r.put("status", dueStatus(num(c.get("days"))));
            rows.add(r);
        }
        for (Map<String, Object> c : contracts) {
            Map<String, Object> r = new LinkedHashMap<>(c);
            r.put("kind", "合同");
            r.put("type", c.get("contractStatus"));
            r.put("status", dueStatus(num(c.get("days"))));
            rows.add(r);
        }
        rows.sort(Comparator.comparingLong(r -> num(r.get("days"))));

        long signed = anchors.size();
        long contractActive = contracts.stream()
            .filter(c -> "履约中".equals(c.get("contractStatus")) || "生效中".equals(c.get("contractStatus"))).count();
        long certDue = certs.stream().filter(c -> num(c.get("days")) >= 0 && num(c.get("days")) <= 60).count();
        long contractDue = contracts.stream().filter(c -> num(c.get("days")) >= 0 && num(c.get("days")) <= 60).count();
        long expired = rows.stream().filter(r -> num(r.get("days")) < 0).count();
        long valid = rows.stream().filter(r -> num(r.get("days")) > 60).count();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("signed", signed);
        kpis.put("contractActive", contractActive);
        kpis.put("certDue", certDue);
        kpis.put("contractDue", contractDue);
        kpis.put("expired", expired);

        // 90 天时间轴分桶
        int[][] buckets = {{0, 7}, {8, 30}, {31, 60}, {61, 90}};
        String[] bucketNames = {"7 天内", "8-30 天", "31-60 天", "61-90 天"};
        List<Map<String, Object>> timeline = new ArrayList<>();
        for (int i = 0; i < buckets.length; i++) {
            int lo = buckets[i][0], hi = buckets[i][1];
            List<Map<String, Object>> items = rows.stream()
                .filter(r -> num(r.get("days")) >= lo && num(r.get("days")) <= hi)
                .limit(5).collect(Collectors.toList());
            long cnt = rows.stream().filter(r -> num(r.get("days")) >= lo && num(r.get("days")) <= hi).count();
            Map<String, Object> b = new LinkedHashMap<>();
            b.put("name", bucketNames[i]);
            b.put("count", cnt);
            b.put("items", items);
            timeline.add(b);
        }

        // 平台分布 & 品类分布
        Map<String, Long> plat = new LinkedHashMap<>();
        Map<String, Long> cat = new LinkedHashMap<>();
        for (Map<String, Object> a : anchors) {
            plat.merge(String.valueOf(a.get("platform")), 1L, Long::sum);
            cat.merge(String.valueOf(a.get("category")), 1L, Long::sum);
        }
        Set<Long> dueAnchorIds = rows.stream()
            .filter(r -> num(r.get("days")) <= 60)
            .map(r -> num(r.get("anchorId")))
            .collect(Collectors.toSet());
        List<Map<String, Object>> byPlatform = new ArrayList<>();
        for (Map.Entry<String, Long> e : plat.entrySet()) {
            long due = anchors.stream()
                .filter(a -> e.getKey().equals(a.get("platform")) && dueAnchorIds.contains(num(a.get("id"))))
                .count();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", e.getKey());
            m.put("signed", e.getValue());
            m.put("due", due);
            byPlatform.add(m);
        }
        byPlatform.sort((a, b) -> Long.compare(num(b.get("signed")), num(a.get("signed"))));
        List<Map<String, Object>> byCategory = new ArrayList<>();
        cat.forEach((k, v) -> byCategory.add(Map.of("name", k, "signed", v)));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpis", kpis);
        data.put("health", Map.of("valid", valid, "near", certDue + contractDue, "expired", expired));
        data.put("timeline", timeline);
        data.put("byPlatform", byPlatform);
        data.put("byCategory", byCategory);
        data.put("rows", rows);
        data.put("anchors", anchors);
        return R.ok(data);
    }

    @GetMapping("/engineTrace")
    public R<List<Map<String, Object>>> engineTrace() {
        return R.ok(analysisMapper.selectTraceSteps());
    }

    @GetMapping("/orderAnalysis")
    public R<Map<String, Object>> orderAnalysis() {
        List<Map<String, Object>> orders = analysisMapper.selectOrderRows();
        List<Map<String, Object>> goods = analysisMapper.selectOrderGoods();
        List<Map<String, Object>> schedules = analysisMapper.selectScheduleWindow();

        Map<Long, List<String>> goodsMap = new HashMap<>();
        for (Map<String, Object> g : goods) {
            long oid = num(g.get("orderId"));
            goodsMap.computeIfAbsent(oid, k -> new ArrayList<>()).add(String.valueOf(g.get("goodsName")));
        }
        for (Map<String, Object> o : orders) {
            List<String> names = goodsMap.getOrDefault(num(o.get("id")), List.of());
            o.put("goods", names.isEmpty() ? "—" : String.join(" / ", names.subList(0, Math.min(3, names.size()))));
        }

        long total = orders.size();
        double amount = orders.stream().mapToDouble(o -> num(o.get("amount"))).sum();
        double gross = orders.stream().mapToDouble(o -> num(o.get("gross"))).sum();
        long pass = orders.stream().filter(o -> List.of("预检通过", "已排期", "已完播").contains(String.valueOf(o.get("status")))).count();
        long fail = orders.stream().filter(o -> "预检不通过".equals(o.get("status"))).count();
        long conflicts = schedules.stream().filter(s -> num(s.get("conflictFlag")) == 1).count();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("total", total);
        kpis.put("amount", amount);
        kpis.put("gross", gross);
        kpis.put("marginRate", amount == 0 ? 0 : Math.round(gross * 1000 / amount) / 10.0);
        kpis.put("precheckPassRate", pass + fail == 0 ? 0 : Math.round(pass * 100.0 / (pass + fail)));
        kpis.put("weekSchedule", schedules.size());
        kpis.put("conflicts", conflicts);

        String[][] stageDef = {{"待评审", "待评审"}, {"预检中", "预检中"}, {"预检通过", "预检通过"},
            {"已排期", "已排期"}, {"已完播", "已完播"}, {"已驳回", "已驳回"}};
        List<Map<String, Object>> stages = new ArrayList<>();
        long maxStage = 1;
        for (String[] def : stageDef) {
            long cnt = orders.stream().filter(o -> def[0].equals(o.get("status"))).count();
            double amt = orders.stream().filter(o -> def[0].equals(o.get("status"))).mapToDouble(o -> num(o.get("amount"))).sum();
            maxStage = Math.max(maxStage, cnt);
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("name", def[1]);
            s.put("count", cnt);
            s.put("amount", amt);
            stages.add(s);
        }
        for (Map<String, Object> s : stages) {
            s.put("pct", Math.round(num(s.get("count")) * 100.0 / maxStage));
        }

        List<Map<String, Object>> precheckFails = orders.stream()
            .filter(o -> "预检不通过".equals(o.get("status")))
            .map(o -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", o.get("id"));
                m.put("orderNo", o.get("orderNo"));
                m.put("clientName", o.get("clientName"));
                m.put("goods", o.get("goods"));
                m.put("amount", o.get("amount"));
                return m;
            }).collect(Collectors.toList());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpis", kpis);
        data.put("stages", stages);
        data.put("byClient", analysisMapper.selectOrderByClient());
        data.put("byCategory", analysisMapper.selectOrderByCategory());
        data.put("precheckFails", precheckFails);
        data.put("schedules", schedules);
        data.put("rows", orders);
        return R.ok(data);
    }

    private String dueStatus(long days) {
        if (days < 0) return "已过期";
        if (days <= 60) return "临期";
        return "正常";
    }

    /**
     * 14 天补齐：created / submitted / rejected 三条序列
     */
    private List<Map<String, Object>> mergeTrend(List<Map<String, Object>> a,
                                                 List<Map<String, Object>> b,
                                                 List<Map<String, Object>> c) {
        Map<String, Long> ma = index(a), mb = index(b), mc = index(c);
        List<Map<String, Object>> out = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 13; i >= 0; i--) {
            String label = today.minusDays(i).format(MM_DD);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", label);
            row.put("a", ma.getOrDefault(label, 0L));
            row.put("b", mb.getOrDefault(label, 0L));
            row.put("c", mc.getOrDefault(label, 0L));
            out.add(row);
        }
        return out;
    }

    private Map<String, Long> index(List<Map<String, Object>> rows) {
        Map<String, Long> m = new HashMap<>();
        for (Map<String, Object> r : rows) {
            m.put(String.valueOf(r.get("label")), num(r.get("cnt")));
        }
        return m;
    }

    private LocalDate toDate(Object o) {
        if (o instanceof java.sql.Date d) return d.toLocalDate();
        if (o instanceof Date d) return new Date(d.getTime()).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        if (o instanceof LocalDate d) return d;
        if (o != null) {
            try {
                return LocalDate.parse(String.valueOf(o).substring(0, 10));
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static long num(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.longValue();
        try {
            return Math.round(Double.parseDouble(String.valueOf(o)));
        } catch (Exception e) {
            return 0;
        }
    }
}
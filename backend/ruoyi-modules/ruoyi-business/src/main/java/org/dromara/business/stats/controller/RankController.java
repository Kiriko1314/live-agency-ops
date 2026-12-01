package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.business.mapper.TalentSurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 绩效排行榜：GMV / 场次 / 时长 / 合规分 / 进步最快 五榜 + 平台筛选
 * 环比口径：最近一场 vs 上一场（合规分榜无环比）。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/rank")
public class RankController extends BaseController {

    private final TalentSurfaceMapper talentMapper;
    private final SurfaceMapper surfaceMapper;

    @GetMapping
    public R<Map<String, Object>> rank(@RequestParam(defaultValue = "gmv") String metric,
                                       @RequestParam(defaultValue = "") String platform) {
        List<Map<String, Object>> sessions = surfaceMapper.selectSessions();
        List<Map<String, Object>> rows = new ArrayList<>();
        Set<String> platforms = new TreeSet<>();
        for (Map<String, Object> a : talentMapper.selectSignedAnchors()) {
            platforms.add(String.valueOf(a.get("platform")));
            if (!platform.isEmpty() && !platform.equals(a.get("platform"))) continue;
            Long id = ((Number) a.get("anchorId")).longValue();
            List<Map<String, Object>> mine = sessions.stream()
                .filter(s -> ((Number) s.get("anchorId")).longValue() == id)
                .sorted(Comparator.comparing(s -> String.valueOf(s.get("startTime"))))
                .toList();
            double gmv = mine.stream().mapToDouble(s -> num(s.get("gmv"))).sum();
            double hours = mine.stream().mapToDouble(this::hours).sum();
            double lastGmv = mine.isEmpty() ? 0 : num(mine.get(mine.size() - 1).get("gmv"));
            double prevGmv = mine.size() > 1 ? num(mine.get(mine.size() - 2).get("gmv")) : 0;
            double delta = prevGmv > 0 ? Math.round((lastGmv - prevGmv) * 1000.0 / prevGmv) / 10.0 : 0;

            Map<String, Object> row = new HashMap<>(a);
            row.put("sessions", mine.size());
            row.put("gmv", gmv);
            row.put("hours", Math.round(hours * 10) / 10.0);
            row.put("delta", delta);
            row.put("lastGmv", lastGmv);
            row.put("prevGmv", prevGmv);
            List<Double> recent = mine.stream().map(s -> num(s.get("gmv"))).toList();
            row.put("recent", recent.subList(Math.max(0, recent.size() - 6), recent.size()));
            double value = switch (metric) {
                case "sessions" -> mine.size();
                case "hours" -> hours;
                case "compliance" -> num(a.get("riskScore"));
                case "progress" -> delta;
                default -> gmv;
            };
            row.put("value", value);
            row.put("hasDelta", !"compliance".equals(metric) && mine.size() > 1);
            rows.add(row);
        }
        rows.sort((x, y) -> Double.compare(num(y.get("value")), num(x.get("value"))));
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).put("rank", i + 1);
        }
        // 最近一场 / 上一场 GMV 名次：用于“名次爬升”坡线，与当前榜单指标无关
        List<Map<String, Object>> byLast = rows.stream()
            .sorted((x, y) -> Double.compare(num(y.get("lastGmv")), num(x.get("lastGmv"))))
            .toList();
        for (int i = 0; i < byLast.size(); i++) {
            byLast.get(i).put("lastRank", i + 1);
            byLast.get(i).put("prevRank", 0);
        }
        List<Map<String, Object>> byPrev = rows.stream()
            .filter(r -> num(r.get("prevGmv")) > 0)
            .sorted((x, y) -> Double.compare(num(y.get("prevGmv")), num(x.get("prevGmv"))))
            .toList();
        for (int i = 0; i < byPrev.size(); i++) {
            byPrev.get(i).put("prevRank", i + 1);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("platforms", new ArrayList<>(platforms));
        data.put("metric", metric);
        return R.ok(data);
    }

    private double hours(Map<String, Object> s) {
        Object st = s.get("startTime");
        Object en = s.get("endTime");
        if (st instanceof Date d1 && en instanceof Date d2 && d2.after(d1)) {
            return (d2.getTime() - d1.getTime()) / 3600000.0;
        }
        return 2; // 无结束时间按 2 小时演示口径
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
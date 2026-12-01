package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 直播作战室 / 场次复盘
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/live")
public class LiveController extends BaseController {

    private final SurfaceMapper surfaceMapper;

    @GetMapping("/sessions")
    public R<List<Map<String, Object>>> sessions() {
        return R.ok(surfaceMapper.selectSessions());
    }

    @GetMapping("/room/{id}")
    public R<Map<String, Object>> room(@PathVariable("id") Long id) {
        Map<String, Object> session = surfaceMapper.selectSession(id);
        if (session == null) {
            return R.fail("场次不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("session", session);
        data.put("metrics", surfaceMapper.selectMetrics(id));
        data.put("plan", surfaceMapper.selectPlan(id));
        // 本场已审文案：上播申请批准后绑进档期的那几条（审查链归档后的真实下游）
        data.put("materials", surfaceMapper.selectSessionMaterials(id));
        return R.ok(data);
    }

    @GetMapping("/review/{id}")
    public R<Map<String, Object>> review(@PathVariable("id") Long id) {
        Map<String, Object> session = surfaceMapper.selectSession(id);
        if (session == null) {
            return R.fail("场次不存在");
        }
        List<Map<String, Object>> metrics = surfaceMapper.selectMetrics(id);
        if (metrics.isEmpty()) {
            return R.fail("该场次暂无分钟指标，无法复盘");
        }
        List<Map<String, Object>> plan = surfaceMapper.selectPlan(id);
        Map<String, Object> last = metrics.get(metrics.size() - 1);

        double gmv = num(last.get("gmv"));
        double viewers = num(last.get("viewers"));
        double avgEnter = metrics.stream().mapToDouble(m -> num(m.get("enterRate"))).average().orElse(0);
        double avgClick = metrics.stream().mapToDouble(m -> num(m.get("clickRate"))).average().orElse(0);
        double peak = metrics.stream().mapToDouble(m -> num(m.get("online"))).max().orElse(0);
        double comments = metrics.stream().mapToDouble(m -> num(m.get("comments"))).sum();
        double likes = metrics.stream().mapToDouble(m -> num(m.get("likes"))).sum();
        long violations = metrics.stream().filter(m -> "违规".equals(m.get("eventType"))).count();
        long warns = metrics.stream().filter(m -> "预警".equals(m.get("eventType"))).count();

        // 转化漏斗（按本场均值估算）
        double exposure = avgEnter > 0 ? viewers * 100 / avgEnter : viewers;
        double clicks = viewers * avgClick / 100;
        double deals = clicks * 0.082;
        List<Map<String, Object>> funnel = List.of(
            funnelItem("曝光", exposure), funnelItem("进入", viewers),
            funnelItem("点击", clicks), funnelItem("成交(估)", deals)
        );

        // 四维评分
        int flowScore = clamp((int) Math.round(peak / 50.0));
        int convScore = clamp((int) Math.round(gmv / 6000.0));
        int contentScore = clamp((int) Math.round(100 - warns * 8));
        int compScore = clamp((int) Math.round(100 - violations * 15));
        int total = clamp((int) Math.round(flowScore * .25 + convScore * .35 + contentScore * .15 + compScore * .25));
        Map<String, Object> scores = new HashMap<>();
        scores.put("flow", flowScore);
        scores.put("conversion", convScore);
        scores.put("content", contentScore);
        scores.put("compliance", compScore);
        scores.put("total", total);
        scores.put("level", total >= 85 ? "优秀" : total >= 70 ? "良好" : total >= 55 ? "合格" : "待改进");

        // 对比：上一场 / 团队均值
        List<Map<String, Object>> sessions = surfaceMapper.selectSessions();
        int idx = -1;
        for (int i = 0; i < sessions.size(); i++) {
            if (String.valueOf(sessions.get(i).get("sessionId")).equals(String.valueOf(id))) {
                idx = i;
                break;
            }
        }
        double teamGmv = sessions.stream().mapToDouble(s -> num(s.get("gmv"))).average().orElse(0);
        Map<String, Object> compare = new HashMap<>();
        compare.put("teamGmv", round(teamGmv));
        compare.put("teamViewers", round(sessions.stream().mapToDouble(s -> num(s.get("viewers"))).average().orElse(0)));
        // 环比口径：同主播上一场（按开播时间），无则空
        Map<String, Object> prev = null;
        for (int i = idx - 1; i >= 0; i--) {
            if (String.valueOf(sessions.get(i).get("anchorId")).equals(String.valueOf(session.get("anchorId")))) {
                prev = sessions.get(i);
                break;
            }
        }
        if (prev != null) {
            compare.put("prevName", prev.get("anchorName") + " " + String.valueOf(prev.get("startTime")).substring(5, 16).replace('T', ' '));
            compare.put("prevGmv", round(num(prev.get("gmv"))));
            compare.put("prevViewers", round(num(prev.get("viewers"))));
            compare.put("gmvDelta", pct(gmv, num(prev.get("gmv"))));
        } else {
            compare.put("prevName", null);
            compare.put("prevGmv", 0);
            compare.put("prevViewers", 0);
            compare.put("gmvDelta", 0);
        }
        compare.put("teamDelta", pct(gmv, teamGmv));

        // 商品贡献（按价格 × 讲解时长估算）
        double weightSum = plan.stream().mapToDouble(p -> num(p.get("price")) * Math.max(1, num(p.get("slotMinutes")))).sum();
        List<Map<String, Object>> products = new ArrayList<>();
        for (Map<String, Object> p : plan) {
            double w = num(p.get("price")) * Math.max(1, num(p.get("slotMinutes")));
            double share = weightSum > 0 ? w / weightSum : 0;
            Map<String, Object> item = new HashMap<>();
            item.put("productName", p.get("productName"));
            item.put("category", p.get("category"));
            item.put("price", p.get("price"));
            item.put("riskLevel", p.get("riskLevel"));
            item.put("share", round(share * 100));
            item.put("amount", round(gmv * share));
            products.add(item);
        }
        products.sort((a, b) -> Double.compare(num(b.get("amount")), num(a.get("amount"))));
        if (products.size() > 5) {
            products = new ArrayList<>(products.subList(0, 5));
        }

        // 违规/预警事件
        List<Map<String, Object>> events = new ArrayList<>();
        for (Map<String, Object> m : metrics) {
            String t = String.valueOf(m.get("eventType"));
            if ("违规".equals(t) || "预警".equals(t)) {
                Map<String, Object> e = new HashMap<>();
                e.put("time", hhmm(m.get("statTime")));
                e.put("type", t);
                e.put("label", m.get("eventLabel"));
                e.put("refId", m.get("eventRefId"));
                events.add(e);
            }
        }

        // 结论卡
        List<Map<String, Object>> conclusions = new ArrayList<>();
        double teamDelta = teamGmv > 0 ? (gmv - teamGmv) / teamGmv * 100 : 0;
        conclusions.add(conclusion("成交表现",
            String.format("本场成交 %s 元，%s团队均值 %.1f%%", money(gmv), teamDelta >= 0 ? "高于" : "低于", Math.abs(teamDelta)),
            teamDelta >= 0 ? "ok" : "warn"));
        conclusions.add(conclusion("合规表现",
            violations > 0
                ? String.format("命中违规 %d 次、预警 %d 条，建议逐条复盘话术", violations, warns)
                : "未命中违禁词，合规表现稳定",
            violations > 0 ? "bad" : "ok"));
        double lastThird = metrics.subList(metrics.size() * 2 / 3, metrics.size()).stream()
            .mapToDouble(m -> num(m.get("online"))).average().orElse(0);
        boolean drop = peak > 0 && lastThird < peak * 0.5;
        conclusions.add(conclusion("节奏建议",
            drop ? "后半程在线回落超过一半，建议把福利款或抽奖提前 10 分钟" : "在线节奏平稳，可保持当前排品与讲解时长",
            drop ? "warn" : "ok"));
        if (!products.isEmpty()) {
            double topShare = num(products.get(0).get("share"));
            conclusions.add(conclusion("商品结构",
                String.format("「%s」贡献约 %.1f%%，%s", products.get(0).get("productName"), topShare,
                    topShare > 35 ? "头部集中度偏高，建议增加第二主推" : "结构较均衡"),
                topShare > 35 ? "warn" : "ok"));
        }

        Map<String, Object> data = new HashMap<>();
        data.put("session", session);
        data.put("sessions", sessions);
        data.put("metrics", metrics);
        data.put("plan", plan);
        // 复盘也要能回答「这场到底念了哪几条已审文案」，否则审查链的结论回不到经营侧
        data.put("materials", surfaceMapper.selectSessionMaterials(id));
        data.put("scores", scores);
        data.put("funnel", funnel);
        data.put("compare", compare);
        data.put("products", products);
        data.put("events", events);
        data.put("conclusions", conclusions);
        data.put("gmv", round(gmv));
        data.put("viewers", round(viewers));
        data.put("peakOnline", round(peak));
        data.put("comments", round(comments));
        data.put("likes", round(likes));
        data.put("avgEnter", round(avgEnter));
        data.put("avgClick", round(avgClick));
        data.put("violations", violations);
        data.put("warns", warns);
        return R.ok(data);
    }

    private Map<String, Object> funnelItem(String name, double value) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("value", Math.round(value));
        return m;
    }

    private Map<String, Object> conclusion(String title, String text, String level) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("text", text);
        m.put("level", level);
        return m;
    }

    private static String hhmm(Object o) {
        String s = String.valueOf(o);
        return s.length() >= 16 ? s.substring(11, 16) : s;
    }

    private static String money(double v) {
        return v >= 10000 ? String.format("%.1f 万", v / 10000) : String.format("%.0f", v);
    }

    private static double num(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.doubleValue();
        return Double.parseDouble(o.toString());
    }

    private static double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private static double pct(double cur, double base) {
        if (base <= 0) return 0;
        return BigDecimal.valueOf((cur - base) / base * 100).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}

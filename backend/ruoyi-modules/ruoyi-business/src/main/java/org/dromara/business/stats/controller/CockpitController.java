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
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 经营驾驶舱：经营链路桑基、KPI、排行、品类、地域、风险
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/cockpit")
public class CockpitController extends BaseController {

    private static final BigDecimal TARGET = new BigDecimal("2100000");

    private final SurfaceMapper surfaceMapper;

    @GetMapping("/manager")
    public R<Map<String, Object>> manager() {
        List<Map<String, Object>> clients = surfaceMapper.selectTopClients();
        List<Map<String, Object>> anchors = surfaceMapper.selectAnchorRevenue();
        List<Map<String, Object>> categories = surfaceMapper.selectCategoryRevenue();
        List<Map<String, Object>> flow = surfaceMapper.selectClientAnchorFlow();
        List<Map<String, Object>> provinces = surfaceMapper.selectProvinceRevenue();
        List<Map<String, Object>> sessions = surfaceMapper.selectSessions();
        Map<String, Object> risks = surfaceMapper.selectRiskSummary();
        Long signedAnchors = surfaceMapper.countSignedAnchors();

        BigDecimal gmv = BigDecimal.ZERO;
        BigDecimal gross = BigDecimal.ZERO;
        long orderCount = 0;
        Map<String, BigDecimal> clientTotal = new LinkedHashMap<>();
        for (Map<String, Object> c : clients) {
            BigDecimal amount = dec(c.get("amount"));
            gmv = gmv.add(amount);
            gross = gross.add(dec(c.get("gross")));
            orderCount += c.get("orders") == null ? 0 : ((Number) c.get("orders")).longValue();
            clientTotal.put(String.valueOf(c.get("name")), amount);
        }
        BigDecimal scheduled = BigDecimal.ZERO;
        for (Map<String, Object> f : flow) {
            scheduled = scheduled.add(dec(f.get("amount")));
        }

        Map<String, Object> kpis = new HashMap<>();
        kpis.put("gmv", gmv);
        kpis.put("gross", gross);
        kpis.put("marginRate", rate(gross, gmv));
        kpis.put("orderCount", orderCount);
        kpis.put("sessionCount", sessions.size());
        kpis.put("anchorCount", signedAnchors == null ? 0 : signedAnchors);
        kpis.put("avgPerAnchor", signedAnchors == null || signedAnchors == 0 ? BigDecimal.ZERO
            : gmv.divide(BigDecimal.valueOf(signedAnchors), 0, RoundingMode.HALF_UP));
        kpis.put("target", TARGET);
        kpis.put("achievement", rate(gmv, TARGET));
        kpis.put("scheduledAmount", scheduled);
        kpis.put("scheduleRate", rate(scheduled, gmv));

        // 近 6 场趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        int from = Math.max(0, sessions.size() - 6);
        SimpleDateFormat fmt = new SimpleDateFormat("MM-dd");
        for (Map<String, Object> s : sessions.subList(from, sessions.size())) {
            Map<String, Object> item = new HashMap<>();
            Object startObj = s.get("startTime");
            String label = "-";
            if (startObj instanceof java.time.LocalDateTime ldt) {
                label = String.format("%02d-%02d", ldt.getMonthValue(), ldt.getDayOfMonth());
            } else if (startObj instanceof Date d) {
                label = fmt.format(d);
            }
            item.put("name", label);
            item.put("sessionId", s.get("sessionId"));
            item.put("startTime", s.get("startTime"));
            item.put("anchorName", s.get("anchorName"));
            item.put("gmv", dec(s.get("gmv")));
            item.put("viewers", s.get("viewers"));
            item.put("violations", s.get("violations"));
            trend.add(item);
        }

        // 经营链路桑基：客户 → 主播 / 待排期 → 结算
        LinkedHashMap<String, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        List<Map<String, Object>> links = new ArrayList<>();
        Map<String, BigDecimal> anchorTotal = new LinkedHashMap<>();
        Map<String, BigDecimal> clientScheduled = new LinkedHashMap<>();
        for (Map<String, Object> f : flow) {
            String client = "客·" + f.get("clientName");
            String anchor = "主·" + f.get("anchorName");
            BigDecimal amount = dec(f.get("amount"));
            nodeMap.putIfAbsent(client, node(client, "client"));
            nodeMap.putIfAbsent(anchor, node(anchor, "anchor"));
            links.add(link(client, anchor, amount));
            anchorTotal.merge(anchor, amount, BigDecimal::add);
            clientScheduled.merge(client, amount, BigDecimal::add);
        }
        nodeMap.putIfAbsent("待排期", node("待排期", "pending"));
        for (Map.Entry<String, BigDecimal> e : clientTotal.entrySet()) {
            String client = "客·" + e.getKey();
            nodeMap.putIfAbsent(client, node(client, "client"));
            BigDecimal rest = e.getValue().subtract(clientScheduled.getOrDefault(client, BigDecimal.ZERO));
            if (rest.compareTo(BigDecimal.ZERO) > 0) {
                links.add(link(client, "待排期", rest));
            }
        }
        if (!anchorTotal.isEmpty()) {
            nodeMap.putIfAbsent("结算·回款", node("结算·回款", "settle"));
            for (Map.Entry<String, BigDecimal> e : anchorTotal.entrySet()) {
                links.add(link(e.getKey(), "结算·回款", e.getValue()));
            }
        }
        Map<String, Object> sankey = new HashMap<>();
        sankey.put("nodes", new ArrayList<>(nodeMap.values()));
        sankey.put("links", links);

        Map<String, Object> data = new HashMap<>();
        data.put("generatedAt", new SimpleDateFormat("HH:mm").format(new Date()));
        data.put("kpis", kpis);
        data.put("trend", trend);
        data.put("clients", head(clients, 5));
        data.put("anchors", head(anchors, 8));
        data.put("categories", categories);
        data.put("sankey", sankey);
        data.put("provinces", provinces);
        data.put("risks", risks);
        data.put("sessions", sessions);
        return R.ok(data);
    }

    private static Map<String, Object> node(String name, String type) {
        Map<String, Object> n = new HashMap<>();
        n.put("name", name);
        n.put("type", type);
        return n;
    }

    private static Map<String, Object> link(String source, String target, BigDecimal value) {
        Map<String, Object> l = new HashMap<>();
        l.put("source", source);
        l.put("target", target);
        l.put("value", value);
        return l;
    }

    private static List<Map<String, Object>> head(List<Map<String, Object>> list, int n) {
        return list.size() <= n ? list : new ArrayList<>(list.subList(0, n));
    }

    private static BigDecimal dec(Object o) {
        if (o == null) {
            return BigDecimal.ZERO;
        }
        if (o instanceof BigDecimal b) {
            return b;
        }
        if (o instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        return new BigDecimal(o.toString());
    }

    private static BigDecimal rate(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
    }
}

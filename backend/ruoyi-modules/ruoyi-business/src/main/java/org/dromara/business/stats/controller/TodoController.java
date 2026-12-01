package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.MineSurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.core.domain.dto.RoleDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.*;

/**
 * 我的待办：按角色聚合 待送审/待复核/整改/预警/证照/合同/结算/排期冲突，
 * 分「逾期 / 今天 / 本周及以后」三段，每项带来源与跳转。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/todo")
public class TodoController extends BaseController {

    private final MineSurfaceMapper mineMapper;

    @GetMapping
    public R<Map<String, Object>> todo() {
        String role = resolveRole();
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> items = new ArrayList<>();

        boolean op = role.equals("operator") || role.equals("admin");
        boolean mg = role.equals("manager") || role.equals("admin");
        boolean rc = role.equals("rechecker") || role.equals("admin");

        if (op) {
            for (Map<String, Object> m : mineMapper.selectTodoMaterials()) {
                boolean rejected = "已驳回".equals(m.get("status"));
                items.add(item((rejected ? "驳回素材待修改：" : "素材待自检送审：") + m.get("type") + " #" + m.get("id"),
                    rejected ? "素材被驳回" : "素材自检", null, rejected ? "bad" : "warn", "/liveOps/materials"));
            }
            for (Map<String, Object> r : mineMapper.selectTodoRectify()) {
                if (!"整改中".equals(r.get("status"))) continue;
                items.add(item("整改任务 #" + r.get("id") + "（" + r.get("anchorName") + "）", "整改提交",
                    str(r.get("due")), null, "/complianceCenter/rectify"));
            }
        }
        if (rc) {
            for (Map<String, Object> t : mineMapper.selectTodoTasks()) {
                items.add(item("审查任务 #" + t.get("id") + " 待复核（" + t.get("materialType") + "）", "合规复核",
                    null, "warn", "/complianceCenter/workbench"));
            }
            for (Map<String, Object> r : mineMapper.selectTodoRectify()) {
                if (!"待复审".equals(r.get("status"))) continue;
                items.add(item("整改 #" + r.get("id") + " 待复审（" + r.get("anchorName") + "）", "整改复审",
                    str(r.get("due")), null, "/complianceCenter/rectify"));
            }
        }
        if (mg) {
            for (Map<String, Object> a : mineMapper.selectTodoAlerts()) {
                String kind = String.valueOf(a.get("kind"));
                String kindText = switch (kind) {
                    case "cert" -> "证照临期";
                    case "contract" -> "合同临期";
                    case "rectify" -> "整改逾期";
                    default -> kind;
                };
                items.add(item(kindText + " 预警 #" + a.get("id") + " 待分诊", "预警分诊",
                    null, "warn", "/liveOps/alerts"));
            }
            for (Map<String, Object> s : mineMapper.selectTodoSettlements()) {
                items.add(item("结算单 " + s.get("orderNo") + " 待结算 ¥" + s.get("amount"), "结算账期",
                    str(s.get("due")), null, "/supply/settlement"));
            }
            for (Map<String, Object> c : mineMapper.selectTodoCerts()) {
                items.add(item(c.get("anchorName") + " 证照临期（" + c.get("certType") + "）", "证照到期",
                    str(c.get("due")), null, "/talent/anchors"));
            }
            for (Map<String, Object> c : mineMapper.selectTodoContracts()) {
                items.add(item(c.get("anchorName") + " 合同临期（" + c.get("contractNo") + "）", "合同到期",
                    str(c.get("due")), null, "/talent/anchors"));
            }
            for (Map<String, Object> c : mineMapper.selectTodoConflicts()) {
                items.add(item("排期冲突待裁决（" + c.get("anchorName") + "）", "排期裁决",
                    str(c.get("due")), "bad", "/liveOps/schedule"));
            }
        }

        // 分桶 + 级别
        Map<String, List<Map<String, Object>>> buckets = new LinkedHashMap<>();
        buckets.put("overdue", new ArrayList<>());
        buckets.put("today", new ArrayList<>());
        buckets.put("week", new ArrayList<>());
        buckets.put("later", new ArrayList<>());
        for (Map<String, Object> it : items) {
            String due = str(it.get("due"));
            String level = str(it.get("level"));
            if (due != null) {
                LocalDate d = LocalDate.parse(due);
                if (d.isBefore(today)) {
                    it.put("bucket", "overdue");
                    if ("warn".equals(level)) it.put("level", "bad");
                } else if (d.isEqual(today)) {
                    it.put("bucket", "today");
                } else if (!d.isAfter(today.plusDays(7))) {
                    it.put("bucket", "week");
                } else {
                    it.put("bucket", "later");
                }
            } else {
                it.put("bucket", "week");
            }
            buckets.get(str(it.get("bucket"))).add(it);
        }
        int todayCount = buckets.get("overdue").size() + buckets.get("today").size();
        Map<String, Object> data = new HashMap<>();
        data.put("role", role);
        data.put("todayCount", todayCount);
        data.put("total", items.size());
        data.put("buckets", buckets);
        return R.ok(data);
    }

    private Map<String, Object> item(String title, String source, String due, String level, String path) {
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("source", source);
        m.put("due", due);
        m.put("level", level == null ? "warn" : level);
        m.put("path", path);
        return m;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private String resolveRole() {
        try {
            List<RoleDTO> roles = LoginHelper.getLoginUser().getRoles();
            if (roles != null) {
                Set<String> keys = roles.stream().map(RoleDTO::getRoleKey).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());
                if (keys.contains("superadmin")) return "admin";
                if (keys.contains("operator")) return "operator";
                if (keys.contains("rechecker")) return "rechecker";
            }
        } catch (Exception ignore) {
            // 兜底按运营经理处理
        }
        return "manager";
    }
}
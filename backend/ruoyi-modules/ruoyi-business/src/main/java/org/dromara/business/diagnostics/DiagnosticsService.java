package org.dromara.business.diagnostics;

import lombok.RequiredArgsConstructor;
import org.dromara.business.ai.AiAssistantService;
import org.dromara.business.mapper.DiagnosticsMapper;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统体检 + 数据一致性 + 流程合规自检（只读）。
 *
 * @author zhaohaibo
 */
@RequiredArgsConstructor
@Service
public class DiagnosticsService {

    private final DiagnosticsMapper mapper;
    private final AiAssistantService ai;

    /* ===== 系统体检：连通性与核心能力 ===== */
    public Map<String, Object> health() {
        List<Map<String, Object>> items = new ArrayList<>();

        long t0 = System.currentTimeMillis();
        boolean dbOk;
        try {
            mapper.ping();
            dbOk = true;
        } catch (Exception e) {
            dbOk = false;
        }
        items.add(node("db", "数据库", dbOk ? "ok" : "fail", dbOk ? "已连接" : "不可用", "MySQL live_agency", System.currentTimeMillis() - t0));

        long rules = nz(mapper.enabledRules());
        long variants = nz(mapper.variantCount());
        items.add(node("engine", "审查引擎", rules > 0 ? "ok" : "warn", rules + " 规则", "启用规则 " + rules + " · 变体映射 " + variants, 0));

        long clauses = nz(mapper.clauseCount());
        items.add(node("rule", "规则依据", (rules + clauses) > 0 ? "ok" : "warn", rules + " / " + clauses, "规则 / 法条", 0));

        Map<String, Object> aiStatus;
        try {
            aiStatus = ai.status(true);
        } catch (Exception e) {
            aiStatus = new HashMap<>();
        }
        boolean aiEnabled = Boolean.TRUE.equals(aiStatus.get("enabled"));
        boolean aiReachable = Boolean.TRUE.equals(aiStatus.get("reachable"));
        items.add(node("ai", "AI 引擎", aiReachable ? "ok" : aiEnabled ? "bad" : "unknown",
            aiReachable ? "已连接" : aiEnabled ? "不可达" : "未启用",
            String.valueOf(aiStatus.getOrDefault("model", "DeepSeek · 辅助")), 0));

        long wf = nz(mapper.workflowCount());
        items.add(node("workflow", "流程中心", "ok", wf + " 单", "跨角色流程单", 0));

        items.add(node("data", "业务数据", "ok", nz(mapper.orderCount()) + " / " + nz(mapper.materialCount()), "商单 / 素材在库", 0));

        long ok = items.stream().filter(m -> "ok".equals(m.get("status"))).count();
        Map<String, Object> data = new HashMap<>();
        data.put("items", items);
        data.put("ok", ok);
        data.put("total", items.size());
        data.put("generatedAt", new SimpleDateFormat("HH:mm:ss").format(new Date()));
        return data;
    }

    /* ===== 数据一致性 ===== */
    public Map<String, Object> consistency() {
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(check("orphanMaterial", "孤儿素材（无归属主播）", nz(mapper.orphanMaterials()), "/liveOps/materials"));
        items.add(check("orphanTask", "审查任务无对应素材", nz(mapper.orphanTasks()), "/complianceCenter/reviewTask"));
        items.add(check("orphanViolation", "违规项无对应任务", nz(mapper.orphanViolations()), "/complianceCenter/violation"));
        items.add(check("overdueRectify", "整改逾期未闭环", nz(mapper.overdueRectify()), "/complianceCenter/rectify"));
        items.add(check("workflowNoAction", "流程单无动作记录", nz(mapper.workflowNoAction()), "/mine/workflow"));

        long bad = items.stream().filter(m -> ((Number) m.get("count")).longValue() > 0).count();
        Map<String, Object> data = new HashMap<>();
        data.put("items", items);
        data.put("bad", bad);
        data.put("total", items.size());
        return data;
    }

    /* ===== 流程合规自检：四条链不变量 ===== */
    public Map<String, Object> compliance() {
        List<Map<String, Object>> items = new ArrayList<>();
        long conflicts = nz(mapper.unresolvedConflicts());
        long precheckFail = nz(mapper.precheckFail());
        long archivedNoReview = nz(mapper.archivedWithoutReview());
        long rejectedNoRectify = nz(mapper.rejectedWithoutRectify());
        long enabledRules = nz(mapper.enabledRules());
        long noBinding = nz(mapper.approvedPublishWithoutBinding());
        long unarchivedBound = nz(mapper.bindingWithUnarchivedMaterial());
        long dimDrift = nz(mapper.profileDimDrift());
        long alertNotClosed = nz(mapper.closedExceptionWithOpenAlert());

        items.add(rule("上播链", "排期冲突均已裁决", conflicts == 0, conflicts, "冲突未裁决不得开播", "/liveOps/schedule"));
        items.add(rule("上播链", "商单预检均通过", precheckFail == 0, precheckFail, "预检不通过禁止进排期", "/operationManage/order"));
        items.add(rule("上播链", "批准的上播单均已绑定素材", noBinding == 0, noBinding, "批准即写入排期-素材关联，不能只推进流程单状态", "/liveOps/room"));
        items.add(rule("上播链", "绑进排期的素材均为已归档", unarchivedBound == 0, unarchivedBound, "未归档文案不得进入排期", "/liveOps/schedule"));
        items.add(rule("审查链", "归档素材均有审查任务", archivedNoReview == 0, archivedNoReview, "通过归档必来自复核结论", "/complianceCenter/reviewTask"));
        items.add(rule("审查链", "驳回任务均生成整改", rejectedNoRectify == 0, rejectedNoRectify, "驳回必生成整改且闭环", "/complianceCenter/rectify"));
        items.add(rule("审查链", "画像维度与实算口径一致", dimDrift == 0, dimDrift, "改完整改/判定必须刷新画像，防止派生值失真", "/talent/profile"));
        items.add(rule("规则链", "规则库存在启用规则", enabledRules > 0, enabledRules, "规则库非空方可审查", "/complianceCenter/rule"));
        items.add(rule("异常链", "闭环的处置单对应预警已闭环", alertNotClosed == 0, alertNotClosed, "确认闭环必须回写预警，不能两边各说各话", "/liveOps/alerts"));

        long pass = items.stream().filter(m -> Boolean.TRUE.equals(m.get("pass"))).count();
        Map<String, Object> data = new HashMap<>();
        data.put("items", items);
        data.put("pass", pass);
        data.put("total", items.size());
        return data;
    }

    /* ===== 一键自检：体检 + 一致性 + 合规 ===== */
    public Map<String, Object> selfCheck() {
        Map<String, Object> data = new HashMap<>();
        data.put("health", health());
        data.put("consistency", consistency());
        data.put("compliance", compliance());
        data.put("generatedAt", new SimpleDateFormat("HH:mm:ss").format(new Date()));
        return data;
    }

    private static long nz(Long v) {
        return v == null ? 0L : v;
    }

    private Map<String, Object> node(String key, String name, String status, String value, String foot, long ms) {
        Map<String, Object> m = new HashMap<>();
        m.put("key", key);
        m.put("name", name);
        m.put("status", status);
        m.put("value", value);
        m.put("foot", foot);
        m.put("ms", ms);
        return m;
    }

    private Map<String, Object> check(String key, String name, long count, String path) {
        Map<String, Object> m = new HashMap<>();
        m.put("key", key);
        m.put("name", name);
        m.put("count", count);
        m.put("status", count == 0 ? "ok" : "warn");
        m.put("path", path);
        return m;
    }

    private Map<String, Object> rule(String chain, String name, boolean pass, long count, String detail, String path) {
        Map<String, Object> m = new HashMap<>();
        m.put("chain", chain);
        m.put("name", name);
        m.put("pass", pass);
        m.put("count", count);
        m.put("detail", detail);
        m.put("path", path);
        return m;
    }
}
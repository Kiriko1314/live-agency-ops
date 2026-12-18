package org.dromara.business.workflow;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.business.domain.AlertTriage;
import org.dromara.business.mapper.AlertTriageMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.domain.dto.RoleDTO;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 跨角色流程中心：上播申请 / 规则变更 / 异常处置。
 * 固定节点，不做通用 BPM；所有状态变化写 t_workflow_action，并给下一节点投递站内消息。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/workflow")
public class WorkflowController extends BaseController {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json = new ObjectMapper();
    private final AlertTriageMapper triageMapper;

    @GetMapping("/list")
    public R<Map<String, Object>> list(@RequestParam(defaultValue = "pending") String box,
                                       @RequestParam(required = false) String type) {
        String role = currentRole();
        Long uid = LoginHelper.getUserId();
        if (role.isEmpty()) {
            Map<String, Object> none = new LinkedHashMap<>();
            none.put("role", "");
            none.put("items", List.of());
            none.put("pending", 0);
            none.put("initiated", count("initiated", "", uid));
            return R.ok(none);
        }
        StringBuilder sql = new StringBuilder("select * from t_workflow_request where deleted=0");
        List<Object> args = new ArrayList<>();
        if (type != null && !type.isBlank()) {
            sql.append(" and type=?"); args.add(type);
        }
        if ("initiated".equals(box)) {
            sql.append(" and initiator_id=?"); args.add(uid);
        } else if ("all".equals(box)) {
            if (!"admin".equals(role)) {
                sql.append(" and (current_role=? or initiator_id=?)"); args.add(role); args.add(uid);
            }
        } else {
            sql.append(" and current_role=? and status not in ('COMPLETED','PUBLISHED','CLOSED')");
            args.add(role);
        }
        sql.append(" order by updated_at desc limit 100");
        List<Map<String, Object>> rows = jdbc.queryForList(sql.toString(), args.toArray());
        rows.forEach(this::parsePayload);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("role", role);
        data.put("items", rows);
        data.put("pending", count("pending", role, uid));
        data.put("initiated", count("initiated", role, uid));
        return R.ok(data);
    }

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        try {
            Map<String, Object> row = jdbc.queryForMap(
                "select * from t_workflow_request where request_id=? and deleted=0", id);
            parsePayload(row);
            row.put("actions", jdbc.queryForList(
                "select action,from_role,to_role,actor_name,comment,created_at from t_workflow_action where request_id=? order by action_id", id));
            return R.ok(row);
        } catch (Exception e) {
            return R.fail("流程单不存在");
        }
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String type = str(body.get("type"));
        String title = str(body.get("title"));
        if (title.isBlank()) return R.fail("请填写流程标题");
        String role = currentRole();
        if (role.isEmpty()) return R.fail("当前账号未分配业务角色，无法使用流程中心");
        String expected = "PUBLISH".equals(type) ? "operator" : "RULE_CHANGE".equals(type) ? "rechecker" : "EXCEPTION".equals(type) ? "manager" : "";
        if (expected.isBlank()) return R.fail("未知流程类型");
        if (!expected.equals(role) && !"admin".equals(role)) return R.fail("当前角色不能发起该流程");
        Map<String, Object> payload = map(body.get("payload"));
        String nextRole = "PUBLISH".equals(type) ? "manager" : "RULE_CHANGE".equals(type) ? "admin" : str(payload.get("assigneeRole"));
        if ("EXCEPTION".equals(type) && !in(nextRole, "operator", "rechecker", "admin")) nextRole = "operator";
        String status = "PUBLISH".equals(type) ? "PENDING_MANAGER" : "RULE_CHANGE".equals(type) ? "PENDING_ADMIN" : "PENDING_HANDLER";
        String initiatorName = safeName();
        Long initiatorId = LoginHelper.getUserId();
        String payloadJson = write(payload);
        // related_id 这一列表结构设计时就是给「关联业务对象」用的，此前前端不传、后端不读；
        // 现在允许从 payload.sourceId 兜底带进来，异常处置单才真能指回那条预警。
        Object relatedId = body.get("relatedId") != null ? body.get("relatedId") : payload.get("sourceId");
        jdbc.update("""
            insert into t_workflow_request
            (type,title,initiator_id,initiator_name,initiator_role,current_role,status,payload,related_id,created_at,updated_at,deleted)
            values (?,?,?,?,?,?,?,?,?,now(),now(),0)
            """, type, title, initiatorId, initiatorName, role, nextRole, status, payloadJson, relatedId);
        Long id = jdbc.queryForObject("select last_insert_id()", Long.class);
        action(id, "提交", role, nextRole, "发起流程", initiatorName);
        notify(nextRole, "流程待处理｜" + title, initiatorName + " 提交了「" + title + "」，请处理。");
        return detail(id);
    }

    @PostMapping("/{id}/approve")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> approve(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        return transition(id, "approve", body);
    }

    @PostMapping("/{id}/return")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> returnBack(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        return transition(id, "return", body);
    }

    @PostMapping("/{id}/resubmit")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> resubmit(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> req;
        try {
            req = jdbc.queryForMap("select * from t_workflow_request where request_id=? and deleted=0", id);
        } catch (Exception e) {
            return R.fail("流程单不存在");
        }
        String role = currentRole();
        if (role.isEmpty()) return R.fail("当前账号未分配业务角色，无法使用流程中心");
        if (!role.equals(str(req.get("current_role"))) || !"RETURNED".equals(str(req.get("status")))) {
            return R.fail("当前流程不在你的重新提交节点");
        }
        String type = str(req.get("type"));
        String title = body != null && !str(body.get("title")).isBlank() ? str(body.get("title")) : str(req.get("title"));
        // 重提允许改素材/档期：与旧 payload 合并而不是整块替换，否则前端只传档期就会把 materialId 丢掉，
        // 丢掉之后这张单又会撞回「必须同时关联素材与档期」，等于白重提一次。
        Map<String, Object> mergedPayload = map(req.get("payload"));
        if (body != null && body.get("payload") instanceof Map<?, ?> incoming) {
            incoming.forEach((k, v) -> mergedPayload.put(String.valueOf(k), v));
        }
        String payload = write(mergedPayload);
        String nextRole = "PUBLISH".equals(type) ? "manager" : "RULE_CHANGE".equals(type) ? "admin" : "manager";
        String status = "PUBLISH".equals(type) ? "PENDING_MANAGER" : "RULE_CHANGE".equals(type) ? "PENDING_ADMIN" : "PENDING_MANAGER";
        jdbc.update("update t_workflow_request set title=?,payload=?,current_role=?,status=?,updated_at=now() where request_id=?",
            title, payload, nextRole, status, id);
        action(id, "重新提交", role, nextRole, "根据退回意见修改后重提", safeName());
        notify(nextRole, "流程待处理｜" + title, safeName() + " 已重新提交「" + title + "」。");
        return detail(id);
    }

    @PostMapping("/{id}/complete")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> complete(@PathVariable Long id) {
        Map<String, Object> req;
        try {
            req = jdbc.queryForMap("select * from t_workflow_request where request_id=? and deleted=0", id);
        } catch (Exception e) {
            return R.fail("流程单不存在");
        }
        String role = currentRole();
        if (role.isEmpty()) return R.fail("当前账号未分配业务角色，无法使用流程中心");
        if (!role.equals(str(req.get("current_role"))) || !"APPROVED".equals(str(req.get("status")))) {
            return R.fail("当前流程不在你的完成节点");
        }
        jdbc.update("update t_workflow_request set status='COMPLETED',current_role=null,updated_at=now() where request_id=?", id);
        action(id, "完成", currentRole(), null, "流程执行完成", safeName());
        return detail(id);
    }

    private R<Map<String, Object>> transition(Long id, String action, Map<String, Object> body) {
        Map<String, Object> req;
        try {
            req = jdbc.queryForMap("select * from t_workflow_request where request_id=? and deleted=0", id);
        } catch (Exception e) {
            return R.fail("流程单不存在");
        }
        String role = currentRole();
        if (role.isEmpty()) return R.fail("当前账号未分配业务角色，无法使用流程中心");
        if (!role.equals(str(req.get("current_role")))) return R.fail("当前流程不在你的处理节点");
        String type = str(req.get("type"));
        String status = str(req.get("status"));
        // 审批动作只允许发生在对应类型的待处理状态：堵住「退回后发起人在 RETURNED 状态自批自过」的绕道（2026-11-20 大排查修复）
        String requiredStatus = "PUBLISH".equals(type) ? "PENDING_MANAGER" : "RULE_CHANGE".equals(type) ? "PENDING_ADMIN" : null;
        if ("approve".equals(action)) {
            if (requiredStatus != null && !requiredStatus.equals(status)) return R.fail("当前状态不可审批");
            if ("EXCEPTION".equals(type) && !in(status, "PENDING_HANDLER", "PENDING_MANAGER")) return R.fail("当前状态不可审批");
        }
        String comment = body == null ? "" : str(body.get("comment"));
        Map<String, Object> payloadMap = map(req.get("payload"));
        // 经理定档期：批准时若单子上缺素材/档期（历史种子单只填了 desiredSlot），允许在批准弹窗里补选并写回 payload。
        // 不给这个出口，「必须同时关联素材与档期」的守卫就会把单子永久卡死——退回后重提是原样回传旧 payload，也补不了。
        Object bodySchedule = body == null ? null : body.get("scheduleId");
        Object bodyMaterial = body == null ? null : body.get("materialId");
        boolean payloadMerged = false;
        if (bodySchedule != null && !str(bodySchedule).isBlank()) { payloadMap.put("scheduleId", bodySchedule); payloadMerged = true; }
        if (bodyMaterial != null && !str(bodyMaterial).isBlank()) { payloadMap.put("materialId", bodyMaterial); payloadMerged = true; }
        if (payloadMerged) {
            jdbc.update("update t_workflow_request set payload=?, updated_at=now() where request_id=?", write(payloadMap), id);
        }
        String initiatorRole = str(req.get("initiator_role"));
        String title = str(req.get("title"));

        if ("return".equals(action)) {
            String target = "EXCEPTION".equals(type) ? str(payloadMap.get("assigneeRole")) : initiatorRole;
            if (target == null || target.isBlank()) target = initiatorRole;
            jdbc.update("update t_workflow_request set status='RETURNED',current_role=?,updated_at=now() where request_id=?", target, id);
            action(id, "退回", role, target, comment.isBlank() ? "请修改后重新提交" : comment, safeName());
            notify(target, "流程退回｜" + title, comment.isBlank() ? "流程被退回，请修改后重新提交。" : comment);
            return detail(id);
        }

        if ("PUBLISH".equals(type)) {
            // 上播链落点：批准即把已归档文案绑到档期。此前这里只推进流程单自身状态，
            // payload.materialId / payload.scheduleId 全系统无人解析，归档→使用那半圈是断的。
            bindScheduledMaterial(payloadMap, id);
            jdbc.update("update t_workflow_request set status='APPROVED',current_role=?,updated_at=now() where request_id=?",
                initiatorRole, id);
            action(id, "通过", role, initiatorRole, comment.isBlank() ? "业务审核通过，已绑定已审文案到档期" : comment, safeName());
            notify(initiatorRole, "流程通过｜" + title, "上播申请已通过，关联文案已绑定到档期，请按确认档期执行。");
        } else if ("RULE_CHANGE".equals(type)) {
            publishRule(payloadMap);
            jdbc.update("update t_workflow_request set status='PUBLISHED',current_role=null,updated_at=now() where request_id=?", id);
            action(id, "审核发布", role, null, comment.isBlank() ? "规则已审核发布" : comment, safeName());
            notify(initiatorRole, "规则已发布｜" + title, "规则变更已审核发布，请使用新版本继续审查。");
            notify("manager", "规则更新｜" + title, "规则库已更新，请关注相关审查口径。");
            notify("operator", "规则更新｜" + title, "规则库已更新，请按新口径准备素材。");
        } else {
            if ("PENDING_HANDLER".equals(status)) {
                jdbc.update("update t_workflow_request set status='PENDING_MANAGER',current_role='manager',updated_at=now() where request_id=?", id);
                action(id, "提交回执", role, "manager", comment.isBlank() ? "已提交处置回执" : comment, safeName());
                notify("manager", "流程回执｜" + title, "处置回执已提交，请确认闭环。");
            } else {
                // 异常链落点：确认闭环时回写关联预警为已闭环（用表里现成的 related_id + payload.alertKind，
                // 此前这两个口子没人用，处置单闭环了预警还挂在预警中心）
                closeLinkedAlert(req, payloadMap);
                jdbc.update("update t_workflow_request set status='CLOSED',current_role=null,updated_at=now() where request_id=?", id);
                action(id, "确认闭环", role, null, comment.isBlank() ? "异常处置闭环" : comment, safeName());
                notify(initiatorRole, "流程闭环｜" + title, "异常处置已确认闭环。");
            }
        }
        return detail(id);
    }

    private void publishRule(Map<String, Object> payload) {
        String pattern = str(payload.get("pattern"));
        // 词为空以前是直接 return：流程单照样被标 PUBLISHED、照样广播「规则已发布」，属于假成功。
        // 现在让它失败回滚整单事务——发布不出去就必须说清楚，不能既报成功又什么都没写。
        if (pattern.isBlank()) {
            throw new ServiceException("规则变更单缺少规则词，无法发布");
        }
        String ruleType = str(payload.get("ruleType"));
        if (ruleType.isBlank()) ruleType = "绝对化用语";
        String severity = str(payload.get("severity"));
        if (severity.isBlank()) severity = "中";
        // 版本随 1 号包当前已发布版本走，保持与词库既有 v1.x 口径一致（此前硬编码 v1 属数据口径不自洽）
        String version = "";
        try {
            version = jdbc.queryForObject(
                "select version from t_rule_pack where pack_id=1 and pub_status='published' limit 1", String.class);
        } catch (Exception ignored) { }
        if (version == null || version.isBlank()) version = "v1.1";
        int n = jdbc.update("""
            insert into t_rule(pack_id,pattern,type,severity,weight,enabled,pub_status,version,created_at,updated_at,deleted)
            values (1,?,?,?,1,1,'published',?,now(),now(),0)
            """, pattern, ruleType, severity, version);
        if (n <= 0) {
            throw new ServiceException("规则写入失败，本次发布未生效");
        }
    }

    /**
     * 上播链落点：批准时把「已归档素材」绑到档期，写 t_schedule_material。
     * 校验一律放后端——前端下拉只是体验，不能当守门（否则绕过界面就能让未归档文案上播）。
     */
    private void bindScheduledMaterial(Map<String, Object> payload, Long requestId) {
        Long materialId = longOf(payload.get("materialId"));
        Long scheduleId = longOf(payload.get("scheduleId"));
        if (materialId == null || scheduleId == null) {
            throw new ServiceException("上播申请必须同时关联素材与档期，不能只填标题");
        }
        String status;
        try {
            status = jdbc.queryForObject(
                "select review_status from t_material where material_id=? and deleted=0", String.class, materialId);
        } catch (Exception e) {
            throw new ServiceException("关联素材不存在");
        }
        if (!"已归档".equals(status)) {
            throw new ServiceException("素材当前状态为「" + status + "」，未归档的文案不能安排上播");
        }
        Long sched;
        try {
            sched = jdbc.queryForObject("select schedule_id from t_schedule where schedule_id=? and deleted=0", Long.class, scheduleId);
        } catch (Exception e) {
            throw new ServiceException("关联档期不存在");
        }
        if (sched == null) {
            throw new ServiceException("关联档期不存在");
        }
        // 归属守卫：文案的主人必须和档期的主播是同一人，否则等于把 A 主播的合规结论挂到 B 主播的场次上
        Long matOwner = jdbc.queryForObject(
            "select owner_id from t_material where material_id=? and deleted=0", Long.class, materialId);
        Long schedAnchor = jdbc.queryForObject(
            "select anchor_id from t_schedule where schedule_id=? and deleted=0", Long.class, scheduleId);
        if (matOwner != null && schedAnchor != null && !matOwner.equals(schedAnchor)) {
            throw new ServiceException("文案归属与档期主播不一致：文案属于「" + anchorNameOf(matOwner)
                + "」，档期是「" + anchorNameOf(schedAnchor) + "」的，请改选同一主播的文案或档期");
        }
        // 幂等：同素材同档期重复批准只更新来源与批准人，不堆重复行
        jdbc.update("""
            insert into t_schedule_material(schedule_id, material_id, request_id, bound_by, bound_by_name, bound_at, deleted)
            values (?,?,?,?,?,now(),0)
            on duplicate key update request_id=values(request_id), bound_by=values(bound_by),
                                    bound_by_name=values(bound_by_name), bound_at=now(), deleted=0
            """, scheduleId, materialId, requestId, LoginHelper.getUserId(), safeName());
    }

    private String anchorNameOf(Long anchorId) {
        try {
            return jdbc.queryForObject("select name from t_anchor where anchor_id=? and deleted=0", String.class, anchorId);
        } catch (Exception e) {
            return "#" + anchorId;
        }
    }

    /**
     * 异常链落点：处置单确认闭环时，把关联的那条预警写成已闭环。
     * 关联缺失时不报错——允许自由文本形式的异常单，但那种单本来就不对应任何预警。
     *
     * 注意必须走 AlertTriageMapper 而不是裸 SQL 插入：t_alert_triage.triage_id 建表时
     * 没有 auto_increment（见 stageK_manager_workflow.sql），裸 insert 不给主键会直接失败并回滚整单闭环。
     * 状态口径也和预警中心自己的 upsert 保持一致。
     */
    private void closeLinkedAlert(Map<String, Object> req, Map<String, Object> payload) {
        Long sourceId = longOf(req.get("related_id"));
        if (sourceId == null) sourceId = longOf(payload.get("sourceId"));
        String kind = str(payload.get("alertKind"));
        if (sourceId == null || kind.isBlank()) return;
        // 预警派生视图只认这三种来源；不认识的 kind 直接跳过，避免塞进对不上任何预警的孤儿记录
        if (!in(kind, "cert", "contract", "rectify")) return;
        AlertTriage exist = triageMapper.selectOne(Wrappers.<AlertTriage>lambdaQuery()
            .eq(AlertTriage::getKind, kind).eq(AlertTriage::getSourceId, sourceId).eq(AlertTriage::getDeleted, 0));
        Date now = new Date();
        if (exist == null) {
            AlertTriage t = new AlertTriage();
            t.setKind(kind);
            t.setSourceId(sourceId);
            t.setStatus("closed");
            t.setNote("异常处置单确认闭环");
            t.setCreatedAt(now);
            t.setUpdatedAt(now);
            t.setDeleted(0L);
            triageMapper.insert(t);
            return;
        }
        exist.setStatus("closed");
        exist.setNote("异常处置单确认闭环");
        exist.setUpdatedAt(now);
        triageMapper.updateById(exist);
    }

    private Long longOf(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.valueOf(String.valueOf(v).trim()); } catch (Exception e) { return null; }
    }

    private void action(Long requestId, String action, String fromRole, String toRole, String comment, String actor) {
        jdbc.update("""
            insert into t_workflow_action(request_id,action,from_role,to_role,actor_id,actor_name,comment,created_at)
            values (?,?,?,?,?,?,?,now())
            """, requestId, action, fromRole, toRole, LoginHelper.getUserId(), actor, comment);
    }

    private void notify(String role, String title, String content) {
        if (role == null || role.isBlank()) return;
        jdbc.update("insert into t_notice(title,content,type,level,target_role,created_at) values (?,?,?,?,?,now())",
            title.length() > 120 ? title.substring(0, 120) : title,
            content.length() > 480 ? content.substring(0, 480) : content,
            "流程", "普通", role);
    }

    private long count(String box, String role, Long uid) {
        if ("initiated".equals(box)) {
            Long n = jdbc.queryForObject("select count(*) from t_workflow_request where deleted=0 and initiator_id=?", Long.class, uid);
            return n == null ? 0 : n;
        }
        Long n = jdbc.queryForObject("""
            select count(*) from t_workflow_request where deleted=0 and current_role=?
            and status not in ('COMPLETED','PUBLISHED','CLOSED')
            """, Long.class, role);
        return n == null ? 0 : n;
    }

    private void parsePayload(Map<String, Object> row) {
        Object raw = row.get("payload");
        if (raw instanceof String s && !s.isBlank()) {
            try {
                row.put("payload", json.readValue(s, Map.class));
            } catch (Exception e) {
                row.put("payload", Map.of("note", s));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        if (value instanceof Map<?, ?> m) return (Map<String, Object>) m;
        if (value instanceof String s && !s.isBlank()) {
            try { return json.readValue(s, Map.class); } catch (Exception ignored) { }
        }
        return new LinkedHashMap<>();
    }

    private String write(Object value) {
        try { return json.writeValueAsString(value); } catch (Exception e) { return "{}"; }
    }

    private String str(Object v) { return v == null ? "" : String.valueOf(v); }

    private String safeName() {
        try {
            String n = LoginHelper.getLoginUser().getNickname();
            return n == null || n.isBlank() ? currentRole() : n;
        } catch (Exception e) { return currentRole(); }
    }

    private String currentRole() {
        try {
            List<RoleDTO> roles = LoginHelper.getLoginUser().getRoles();
            Set<String> keys = new HashSet<>();
            if (roles != null) roles.forEach(r -> { if (r.getRoleKey() != null) keys.add(r.getRoleKey()); });
            if (keys.contains("superadmin") || keys.contains("admin")) return "admin";
            if (keys.contains("manager")) return "manager";
            if (keys.contains("rechecker")) return "rechecker";
            if (keys.contains("operator")) return "operator";
        } catch (Exception ignored) { }
        // 无业务角色不再兜底成 manager：宁可拒绝操作，也不给旁路账号开经理权限（2026-11-20 大排查修复）
        return "";
    }

    private boolean in(String v, String... xs) { return Arrays.asList(xs).contains(v); }
}
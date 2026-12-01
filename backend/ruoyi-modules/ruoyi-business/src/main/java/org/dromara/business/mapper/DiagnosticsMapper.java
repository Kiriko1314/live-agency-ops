package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 系统体检 / 数据一致性 / 流程合规自检 只读查询。
 * 全部为 COUNT/SELECT 1，不写库。
 *
 * @author zhaohaibo
 */
@Mapper
public interface DiagnosticsMapper {

    @Select("SELECT 1")
    Integer ping();

    /* ===== 健康基数 ===== */
    @Select("SELECT COUNT(*) FROM t_rule WHERE deleted = 0 AND enabled = 1")
    Long enabledRules();

    @Select("SELECT COUNT(*) FROM t_variant_map WHERE deleted = 0")
    Long variantCount();

    @Select("SELECT COUNT(*) FROM t_law_clause WHERE deleted = 0")
    Long clauseCount();

    @Select("SELECT COUNT(*) FROM t_workflow_request WHERE deleted = 0")
    Long workflowCount();

    @Select("SELECT COUNT(*) FROM t_material WHERE deleted = 0")
    Long materialCount();

    @Select("SELECT COUNT(*) FROM t_order WHERE deleted = 0")
    Long orderCount();

    /* ===== 数据一致性 ===== */
    @Select("SELECT COUNT(*) FROM t_material m WHERE m.deleted = 0 AND (m.owner_id IS NULL OR NOT EXISTS (SELECT 1 FROM t_anchor a WHERE a.anchor_id = m.owner_id AND a.deleted = 0))")
    Long orphanMaterials();

    @Select("SELECT COUNT(*) FROM t_review_task t WHERE t.deleted = 0 AND NOT EXISTS (SELECT 1 FROM t_material m WHERE m.material_id = t.material_id AND m.deleted = 0)")
    Long orphanTasks();

    @Select("SELECT COUNT(*) FROM t_violation v WHERE v.deleted = 0 AND NOT EXISTS (SELECT 1 FROM t_review_task t WHERE t.task_id = v.task_id AND t.deleted = 0)")
    Long orphanViolations();

    @Select("SELECT COUNT(*) FROM t_rectify r WHERE r.deleted = 0 AND r.status = '整改中' AND r.deadline IS NOT NULL AND r.deadline < CURDATE()")
    Long overdueRectify();

    @Select("SELECT COUNT(*) FROM t_workflow_request w WHERE w.deleted = 0 AND NOT EXISTS (SELECT 1 FROM t_workflow_action a WHERE a.request_id = w.request_id)")
    Long workflowNoAction();

    /* ===== 流程合规链 ===== */
    @Select("SELECT COUNT(*) FROM t_schedule WHERE deleted = 0 AND conflict_flag = 1")
    Long unresolvedConflicts();

    /**
     * 上播链：预检不通过的商品有没有被硬塞进排期。
     *
     * <p>口径修正（2026-11-29）：旧判据是「只要表里存在 result&lt;&gt;通过 的预检记录就算红」，
     * 于是把系统按规则**正确拦下**的商单也算成违规——商品被拦、商单停在「预检不通过」、从没进过排期，
     * 这是链路做对了的样子，却会让这条规则永远红着（一条不可能变绿的规则等于没有规则，
     * 和「恒真度量」是同一类问题）。现在只数真正断链的情况：被拦下的商品所属商单已经进了排期。
     */
    @Select("SELECT COUNT(DISTINCT p.precheck_id) FROM t_goods_precheck p "
        + "JOIN t_order_goods g ON g.goods_id = p.goods_id AND g.deleted = 0 "
        + "JOIN t_order o ON o.order_id = g.order_id AND o.deleted = 0 "
        + "JOIN t_schedule sc ON sc.order_id = o.order_id AND sc.deleted = 0 "
        + "WHERE p.deleted = 0 AND p.result <> '通过'")
    Long precheckFail();

    @Select("SELECT COUNT(*) FROM t_material m WHERE m.deleted = 0 AND m.review_status = '已归档' AND NOT EXISTS (SELECT 1 FROM t_review_task t WHERE t.material_id = m.material_id AND t.deleted = 0)")
    Long archivedWithoutReview();

    @Select("SELECT COUNT(*) FROM t_review_task t WHERE t.deleted = 0 AND t.status = '已驳回' AND NOT EXISTS (SELECT 1 FROM t_violation v JOIN t_rectify r ON r.violation_id = v.violation_id AND r.deleted = 0 WHERE v.task_id = t.task_id AND v.deleted = 0)")
    Long rejectedWithoutRectify();

    /**
     * 上播链落点校验：已批准的上播申请，它要的「素材 × 档期」组合必须真的在关联表里。
     * 这条专门用来抓「流程单状态推进了、业务对象没动」那类半成品——正是 2026-11-25 审计发现的那类断链。
     * 注意判据按业务事实（payload 里的 materialId × scheduleId）而不是关联表的 request_id：
     * 同一素材同一档期只有一行（唯一键），request_id 记录的是最后一次批准，拿它判会把先前那张单误报成断链。
     */
    @Select("SELECT COUNT(*) FROM t_workflow_request w WHERE w.deleted = 0 AND w.type = 'PUBLISH' AND w.status IN ('APPROVED','COMPLETED') AND NOT EXISTS (SELECT 1 FROM t_schedule_material sm WHERE sm.deleted = 0 AND sm.material_id = CAST(JSON_EXTRACT(w.payload, '$.materialId') AS UNSIGNED) AND sm.schedule_id = CAST(JSON_EXTRACT(w.payload, '$.scheduleId') AS UNSIGNED))")
    Long approvedPublishWithoutBinding();

    /** 绑进排期的素材必须仍处于已归档；素材后来被改回未提交/驳回，说明有绕过归档的路径 */
    @Select("SELECT COUNT(*) FROM t_schedule_material sm JOIN t_material m ON m.material_id = sm.material_id WHERE sm.deleted = 0 AND m.review_status <> '已归档'")
    Long bindingWithUnarchivedMaterial();

    /**
     * 画像两维与实算口径漂移检测。
     * 抓的是「某条业务路径改了整改/违规数据但忘了刷画像」——比数值本身更容易腐坏。
     */
    @Select("SELECT COUNT(*) FROM t_profile p JOIN v_profile_dims d ON d.anchor_id = p.anchor_id WHERE p.dim_rectify <> d.dim_rectify OR p.dim_overturn <> d.dim_overturn")
    Long profileDimDrift();

    /**
     * 异常链落点校验：关联了预警的处置单确认闭环后，那条预警必须真的变成已闭环。
     * 只查 alertKind 属于预警派生视图认得的三种来源，避免把自由文本形式的处置单误判成断链。
     */
    @Select("SELECT COUNT(*) FROM t_workflow_request w WHERE w.deleted = 0 AND w.type = 'EXCEPTION' AND w.status = 'CLOSED' AND w.related_id IS NOT NULL AND JSON_UNQUOTE(JSON_EXTRACT(w.payload, '$.alertKind')) IN ('cert','contract','rectify') AND NOT EXISTS (SELECT 1 FROM t_alert_triage t WHERE t.kind = JSON_UNQUOTE(JSON_EXTRACT(w.payload, '$.alertKind')) AND t.source_id = w.related_id AND t.status = 'closed' AND t.deleted = 0)")
    Long closedExceptionWithOpenAlert();
}
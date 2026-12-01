package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 分析页聚合：内容生产分析 / 违规整改分析（只读）
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
public interface AnalysisMapper {

    /* ================= 内容生产分析 ================= */

    @Select("""
        select m.material_id as materialId, m.type, m.review_status as status,
               m.owner_id as ownerId, ifnull(a.name, '未归属') as ownerName,
               date(m.created_at) as createdAt, left(m.content, 42) as snippet
        from t_material m
        left join t_anchor a on a.anchor_id = m.owner_id
        where m.deleted = 0
        order by m.created_at desc
        """)
    List<Map<String, Object>> selectMaterialRows();

    @Select("""
        select date_format(created_at, '%m-%d') as label, count(*) as cnt
        from t_material
        where deleted = 0 and created_at >= date_sub(curdate(), interval 13 day)
        group by date(created_at), date_format(created_at, '%m-%d')
        order by date(created_at)
        """)
    List<Map<String, Object>> selectMaterialCreatedTrend();

    @Select("""
        select date_format(created_at, '%m-%d') as label, count(*) as cnt
        from t_review_task
        where deleted = 0 and created_at >= date_sub(curdate(), interval 13 day)
        group by date(created_at), date_format(created_at, '%m-%d')
        order by date(created_at)
        """)
    List<Map<String, Object>> selectSubmitTrend();

    @Select("""
        select date_format(updated_at, '%m-%d') as label, count(*) as cnt
        from t_material
        where deleted = 0 and review_status = '已驳回' and updated_at >= date_sub(curdate(), interval 13 day)
        group by date(updated_at), date_format(updated_at, '%m-%d')
        order by date(updated_at)
        """)
    List<Map<String, Object>> selectRejectTrend();

    @Select("""
        select ifnull(a.name, '未归属') as name, count(*) as pending,
               round(avg(datediff(curdate(), date(m.created_at))), 1) as avgDays
        from t_material m
        left join t_anchor a on a.anchor_id = m.owner_id
        where m.deleted = 0 and m.review_status <> '已归档'
        group by m.owner_id, a.name
        order by pending desc
        limit 6
        """)
    List<Map<String, Object>> selectTopOwners();

    /** 内容工作台：最近带复核意见的任务，供操作员直接看驳回原因 */
    @Select("""
        select t.task_id as taskId, t.material_id as materialId, t.status,
               t.review_comment as reviewComment,
               date_format(t.updated_at, '%m-%d %H:%i') as updatedAt,
               left(m.content, 72) as snippet,
               ifnull(a.name, '未归属') as ownerName
        from t_review_task t
        join t_material m on m.material_id = t.material_id
        left join t_anchor a on a.anchor_id = m.owner_id
        where t.deleted = 0 and m.deleted = 0
          and t.review_comment is not null and t.review_comment <> ''
        order by t.updated_at desc
        limit 8
        """)
    List<Map<String, Object>> selectReviewFeedback();

    /* ================= 违规与整改分析 ================= */

    @Select("""
        select v.violation_id as id, v.snippet, v.type, v.severity,
               date_format(v.created_at, '%m-%d %H:%i') as created,
               r.pattern as ruleName, ifnull(a.name, '未归属') as anchorName
        from t_violation v
        join t_review_task t on t.task_id = v.task_id
        join t_material m on m.material_id = t.material_id
        left join t_rule r on r.rule_id = v.clause_id
        left join t_anchor a on a.anchor_id = m.owner_id
        where v.deleted = 0
        order by v.created_at desc
        limit 80
        """)
    List<Map<String, Object>> selectViolationRows();

    @Select("""
        select date_format(created_at, '%m-%d') as label, count(*) as cnt
        from t_violation
        where deleted = 0 and created_at >= date_sub(curdate(), interval 13 day)
        group by date(created_at), date_format(created_at, '%m-%d')
        order by date(created_at)
        """)
    List<Map<String, Object>> selectViolationTrend();

    @Select("""
        select date_format(updated_at, '%m-%d') as label, count(*) as cnt
        from t_rectify
        where deleted = 0 and status in ('已完成', '已销项') and updated_at >= date_sub(curdate(), interval 13 day)
        group by date(updated_at), date_format(updated_at, '%m-%d')
        order by date(updated_at)
        """)
    List<Map<String, Object>> selectRectifyDoneTrend();

    @Select("""
        select ifnull(a.name, '未归属') as name, count(*) as cnt,
               ifnull(a.risk_score, 60) as riskScore,
               (select count(*) from t_session s where s.anchor_id = a.anchor_id and s.deleted = 0) as sessions
        from t_violation v
        join t_review_task t on t.task_id = v.task_id
        join t_material m on m.material_id = t.material_id
        left join t_anchor a on a.anchor_id = m.owner_id
        where v.deleted = 0
        group by m.owner_id, a.name, a.risk_score, a.anchor_id
        order by cnt desc
        limit 10
        """)
    List<Map<String, Object>> selectViolationTopAnchors();

    @Select("""
        select 'AC自动机' as name, count(*) as cnt from t_violation where deleted = 0 and type = 'AC自动机'
        union all
        select '变体还原' as name, count(*) as cnt from t_violation where deleted = 0 and type = '变体还原'
        union all
        select 'SimHash' as name, count(*) as cnt from t_violation where deleted = 0 and type = 'SimHash'
        union all
        select 'BM25' as name, count(*) as cnt from t_violation where deleted = 0 and type = 'BM25'
        union all
        select '加权评分' as name, count(*) as cnt from t_review_task where deleted = 0 and risk_score >= 60
        """)
    List<Map<String, Object>> selectTraceSteps();

    @Select("""
        select r.rectify_id as id, r.status, date_format(r.deadline, '%Y-%m-%d') as due,
               ifnull(a.name, '未归属') as ownerName, v.snippet, v.severity,
               datediff(curdate(), date(r.deadline)) as overdueDays
        from t_rectify r
        left join t_violation v on v.violation_id = r.violation_id
        left join t_anchor a on a.anchor_id = r.owner_id
        where r.deleted = 0
        order by r.deadline
        """)
    List<Map<String, Object>> selectRectifyRows();

    @Select("""
        select severity as name, count(*) as cnt
        from t_violation where deleted = 0 and severity is not null
        group by severity order by cnt desc
        """)
    List<Map<String, Object>> selectViolationBySeverity();

    @Select("""
        select type as name, count(*) as cnt
        from t_violation where deleted = 0 and type is not null
        group by type order by cnt desc
        """)
    List<Map<String, Object>> selectViolationByType();

    /* ================= 主播与履约 ================= */

    @Select("""
        select a.anchor_id as id, a.name, a.platform, a.category, a.level, a.risk_score as riskScore,
               (select date(min(c.expire_date)) from t_anchor_cert c
                 where c.anchor_id = a.anchor_id and c.deleted = 0) as certDue,
               (select date(min(c.end_date)) from t_contract c
                 where c.anchor_id = a.anchor_id and c.deleted = 0 and c.status in ('履约中', '生效中')) as contractDue
        from t_anchor a
        where a.deleted = 0 and a.sign_status = '已签约'
        order by a.anchor_id
        """)
    List<Map<String, Object>> selectReadinessAnchors();

    @Select("""
        select c.cert_id as id, c.cert_type as kind, c.cert_no as no,
               date(c.expire_date) as due, a.name as anchorName, a.anchor_id as anchorId,
               datediff(c.expire_date, curdate()) as days
        from t_anchor_cert c
        join t_anchor a on a.anchor_id = c.anchor_id
        where c.deleted = 0
        order by c.expire_date
        """)
    List<Map<String, Object>> selectReadinessCerts();

    @Select("""
        select c.contract_id as id, c.contract_no as no, date(c.end_date) as due,
               c.status as contractStatus, a.name as anchorName, a.anchor_id as anchorId,
               datediff(c.end_date, curdate()) as days
        from t_contract c
        join t_anchor a on a.anchor_id = c.anchor_id
        where c.deleted = 0
        order by c.end_date
        """)
    List<Map<String, Object>> selectReadinessContracts();

    /* ================= 商单经营分析 ================= */

    @Select("""
        select o.order_id as id, o.order_no as orderNo, o.amount, o.cost,
               (o.amount - o.cost) as gross, o.status, o.category,
               date(o.expect_start) as expectStart, c.client_name as clientName,
               a.name as anchorName
        from t_order o
        left join t_client c on c.client_id = o.client_id
        left join (select order_id, min(anchor_id) as anchor_id from t_schedule where deleted = 0 group by order_id) sc
               on sc.order_id = o.order_id
        left join t_anchor a on a.anchor_id = sc.anchor_id
        where o.deleted = 0
        order by o.order_id desc
        """)
    List<Map<String, Object>> selectOrderRows();

    @Select("""
        select g.order_id as orderId, g.goods_name as goodsName, g.precheck_status as precheckStatus
        from t_order_goods g
        where g.deleted = 0
        order by g.goods_id
        """)
    List<Map<String, Object>> selectOrderGoods();

    @Select("""
        select sc.schedule_id as id, date(sc.slot_start) as slotDate,
               date_format(sc.slot_start, '%H:%i') as slotTime, date_format(sc.slot_end, '%H:%i') as slotEnd,
               sc.conflict_flag as conflictFlag,
               st.studio_name as studioName, a.name as anchorName, o.order_no as orderNo
        from t_schedule sc
        left join t_studio st on st.studio_id = sc.studio_id
        left join t_anchor a on a.anchor_id = sc.anchor_id
        left join t_order o on o.order_id = sc.order_id
        where sc.deleted = 0 and sc.slot_start >= curdate()
              and sc.slot_start < date_add(curdate(), interval 9 day)
        order by sc.slot_start
        """)
    List<Map<String, Object>> selectScheduleWindow();

    @Select("""
        select c.client_name as name, sum(o.amount) as amount, sum(o.amount - o.cost) as gross, count(*) as cnt
        from t_order o
        join t_client c on c.client_id = o.client_id
        where o.deleted = 0
        group by c.client_id, c.client_name
        order by amount desc
        limit 8
        """)
    List<Map<String, Object>> selectOrderByClient();

    @Select("""
        select category as name, sum(amount) as amount, sum(amount - cost) as gross, count(*) as cnt
        from t_order
        where deleted = 0
        group by category
        order by amount desc
        """)
    List<Map<String, Object>> selectOrderByCategory();
}
package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 产品面扩容：直播作战室 / 经营驾驶舱 聚合查询
 * 只做只读统计，不承载实体映射。
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
public interface SurfaceMapper {

    @Select("""
        select s.session_id as sessionId, s.anchor_id as anchorId, s.order_id as orderId,
               s.start_time as startTime, s.end_time as endTime, s.archive_status as archiveStatus,
               a.name as anchorName, a.level as anchorLevel, a.category as anchorCategory,
               st.studio_name as studioName, o.order_no as orderNo, o.amount as orderAmount,
               (select max(m.gmv) from t_live_metric m where m.session_id = s.session_id) as gmv,
               (select max(m.viewers) from t_live_metric m where m.session_id = s.session_id) as viewers,
               (select max(m.online) from t_live_metric m where m.session_id = s.session_id) as peakOnline,
               (select count(*) from t_live_metric m where m.session_id = s.session_id and m.event_type = '违规') as violations
        from t_session s
        left join t_anchor a on a.anchor_id = s.anchor_id
        left join t_schedule sc on sc.schedule_id = s.schedule_id
        left join t_studio st on st.studio_id = sc.studio_id
        left join t_order o on o.order_id = s.order_id
        where s.deleted = 0
        order by s.start_time
        """)
    List<Map<String, Object>> selectSessions();

    @Select("""
        select s.session_id as sessionId, s.anchor_id as anchorId, s.order_id as orderId,
               s.schedule_id as scheduleId,
               s.start_time as startTime, s.end_time as endTime, s.archive_status as archiveStatus,
               a.name as anchorName, a.level as anchorLevel, a.category as anchorCategory, a.platform as platform,
               st.studio_name as studioName, o.order_no as orderNo, o.amount as orderAmount,
               (select max(m.gmv) from t_live_metric m where m.session_id = s.session_id) as gmv,
               (select max(m.viewers) from t_live_metric m where m.session_id = s.session_id) as viewers,
               (select max(m.online) from t_live_metric m where m.session_id = s.session_id) as peakOnline,
               (select count(*) from t_live_metric m where m.session_id = s.session_id and m.event_type = '违规') as violations
        from t_session s
        left join t_anchor a on a.anchor_id = s.anchor_id
        left join t_schedule sc on sc.schedule_id = s.schedule_id
        left join t_studio st on st.studio_id = sc.studio_id
        left join t_order o on o.order_id = s.order_id
        where s.deleted = 0 and s.session_id = #{id}
        """)
    Map<String, Object> selectSession(@Param("id") Long id);

    /**
     * 本场直播经上播申请批准并绑定的已归档文案。
     * 链路：t_session.schedule_id → t_schedule_material → t_material。
     * 这是审查链归档之后的真实下游消费方，作战室与场次复盘都读它。
     */
    @Select("""
        select sm.material_id as materialId, m.type, m.content, m.version,
               m.review_status as reviewStatus, sm.bound_at as boundAt,
               sm.bound_by_name as boundByName, sm.request_id as requestId,
               ifnull(a.name, '未归属') as ownerName
        from t_session s
        join t_schedule_material sm on sm.schedule_id = s.schedule_id and sm.deleted = 0
        join t_material m on m.material_id = sm.material_id and m.deleted = 0
        left join t_anchor a on a.anchor_id = m.owner_id
        where s.deleted = 0 and s.session_id = #{id}
        order by sm.bound_at desc
        """)
    List<Map<String, Object>> selectSessionMaterials(@Param("id") Long id);

    @Select("""
        select stat_time as statTime, online, viewers, enter_rate as enterRate, click_rate as clickRate,
               gmv, comments, likes, event_type as eventType, event_label as eventLabel, event_ref_id as eventRefId
        from t_live_metric
        where session_id = #{id}
        order by stat_time
        """)
    List<Map<String, Object>> selectMetrics(@Param("id") Long id);

    @Select("""
        select p.id as productId, p.product_name as productName, p.category, p.price,
               p.risk_level as riskLevel, sp.seq, sp.slot_minutes as slotMinutes,
               sp.script_text as scriptText, sp.status
        from t_selection_plan sp
        join t_product p on p.id = sp.product_id
        where sp.session_id = #{id}
        order by sp.seq
        """)
    List<Map<String, Object>> selectPlan(@Param("id") Long id);

    @Select("""
        select c.client_name as name, sum(o.amount) as amount, sum(o.amount - o.cost) as gross, count(*) as orders
        from t_order o
        join t_client c on c.client_id = o.client_id
        where o.deleted = 0 and c.deleted = 0
        group by c.client_id, c.client_name
        order by amount desc
        """)
    List<Map<String, Object>> selectTopClients();

    @Select("""
        select a.anchor_id as anchorId, a.name, a.level,
               sum(o.amount) as gmv, sum(o.amount - o.cost) as gross,
               count(distinct o.order_id) as orders,
               (select count(*) from t_session s
                 join (select order_id, min(anchor_id) as anchor_id from t_schedule where deleted = 0 group by order_id) sc2
                   on sc2.order_id = s.order_id
                 where sc2.anchor_id = a.anchor_id and s.deleted = 0) as sessions
        from t_order o
        join (select order_id, min(anchor_id) as anchor_id from t_schedule where deleted = 0 group by order_id) sc on sc.order_id = o.order_id
        join t_anchor a on a.anchor_id = sc.anchor_id and a.deleted = 0
        where o.deleted = 0
        group by a.anchor_id, a.name, a.level
        order by gmv desc
        """)
    List<Map<String, Object>> selectAnchorRevenue();

    @Select("""
        select category as name, sum(amount) as amount, sum(amount - cost) as gross, count(*) as orders
        from t_order
        where deleted = 0
        group by category
        order by amount desc
        """)
    List<Map<String, Object>> selectCategoryRevenue();

    @Select("""
        select c.client_name as clientName, a.name as anchorName, sum(o.amount) as amount, count(*) as orders
        from t_order o
        join t_client c on c.client_id = o.client_id
        join (select order_id, min(anchor_id) as anchor_id from t_schedule where deleted = 0 group by order_id) sc on sc.order_id = o.order_id
        join t_anchor a on a.anchor_id = sc.anchor_id
        where o.deleted = 0
        group by c.client_id, c.client_name, a.anchor_id, a.name
        order by amount desc
        """)
    List<Map<String, Object>> selectClientAnchorFlow();

    @Select("""
        select ifnull(c.province, '未标注') as province, sum(o.amount) as amount, count(*) as orders
        from t_order o
        join t_client c on c.client_id = o.client_id
        where o.deleted = 0
        group by ifnull(c.province, '未标注')
        order by amount desc
        """)
    List<Map<String, Object>> selectProvinceRevenue();

    @Select("""
        select
          (select count(*) from t_order where deleted = 0 and status = '预检不通过') as precheckFail,
          (select count(*) from t_settlement where status = '逾期') as settleOverdue,
          (select count(*) from t_anchor_cert where deleted = 0 and expire_date <= date_add(curdate(), interval 60 day)) as certDue,
          (select count(*) from t_contract where deleted = 0 and end_date <= date_add(curdate(), interval 60 day)) as contractDue,
          (select count(*) from t_alert_triage where deleted = 0 and status in ('new', 'triaged', 'assigned')) as alertOpen
        """)
    Map<String, Object> selectRiskSummary();

    @Select("""
        select count(*) as c
        from t_anchor
        where deleted = 0 and sign_status = '已签约'
        """)
    Long countSignedAnchors();

    @Select("""
        select
          (select round(avg(risk_score)) from t_anchor where deleted = 0 and sign_status = '已签约') as avgScore,
          (select count(*) from t_violation where deleted = 0) as violationTotal,
          (select count(*) from t_rectify where deleted = 0) as rectifyTotal,
          (select count(*) from t_rectify where deleted = 0 and status in ('已完成','已销项')) as rectifyDone,
          (select count(*) from t_rectify where deleted = 0 and status not in ('已完成','已销项') and deadline < curdate()) as rectifyOverdue,
          (select count(*) from t_review_task where deleted = 0 and status in ('待初审','待复核','待审批')) as pendingTasks,
          (select count(*) from t_material where deleted = 0 and review_status in ('待初审','待复核','待审批')) as materialsPending,
          (select count(*) from t_rule where deleted = 0 and pub_status <> 'published') as rulePending,
          (select count(*) from t_rectify where deleted = 0 and status = '待复审') as recheckPending
        """)
    Map<String, Object> selectComplianceSummary();

    @Select("""
        select ifnull(a.name, '未归属') as anchorName, v.type as type, count(*) as cnt
        from t_violation v
        join t_review_task t on t.task_id = v.task_id
        join t_material m on m.material_id = t.material_id
        left join t_anchor a on a.anchor_id = m.owner_id
        where v.deleted = 0
        group by ifnull(a.name, '未归属'), v.type
        order by cnt desc
        """)
    List<Map<String, Object>> selectComplianceHeat();

    @Select("""
        select date(created_at) as d, count(*) as cnt
        from t_violation
        where deleted = 0 and created_at >= date_sub(curdate(), interval 13 day)
        group by date(created_at)
        order by d
        """)
    List<Map<String, Object>> selectViolationTrend();

    @Select("""
        select date(updated_at) as d, count(*) as cnt
        from t_rectify
        where deleted = 0 and status in ('已完成','已销项') and updated_at >= date_sub(curdate(), interval 13 day)
        group by date(updated_at)
        order by d
        """)
    List<Map<String, Object>> selectRectifyTrend();

    @Select("""
        select r.pattern as name, r.severity as severity, count(*) as cnt
        from t_violation v
        join t_rule r on r.rule_id = v.clause_id
        where v.deleted = 0 and v.clause_id is not null
        group by r.pattern, r.severity
        order by cnt desc
        limit 10
        """)
    List<Map<String, Object>> selectComplianceTopRules();

    @Select("""
        select count(*) as c from t_material where deleted = 0
        """)
    Long countMaterials();
}

package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 产品面扩容 B5：我的待办 / 消息中心 聚合查询（只读）
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
public interface MineSurfaceMapper {

    @Select("""
        select material_id as id, type, review_status as status, owner_id as ownerId,
               date(created_at) as created, left(content, 24) as snippet
        from t_material
        where deleted = 0 and review_status in ('未提交', '已驳回')
        order by created_at desc
        """)
    List<Map<String, Object>> selectTodoMaterials();

    @Select("""
        select r.rectify_id as id, r.status, date(r.deadline) as due, a.name as anchorName
        from t_rectify r
        left join t_anchor a on a.anchor_id = r.owner_id
        where r.deleted = 0 and r.status in ('整改中', '待复审')
        order by r.deadline
        """)
    List<Map<String, Object>> selectTodoRectify();

    @Select("""
        select t.task_id as id, t.status, date(t.created_at) as created, m.type as materialType
        from t_review_task t
        left join t_material m on m.material_id = t.material_id
        where t.deleted = 0 and t.status = '待复核'
        order by t.created_at
        """)
    List<Map<String, Object>> selectTodoTasks();

    @Select("""
        select s.id, o.order_no as orderNo, s.status, date(s.due_date) as due, s.settle_amount as amount
        from t_settlement s
        left join t_order o on o.order_id = s.order_id
        where s.status <> '已结算'
        order by s.due_date
        """)
    List<Map<String, Object>> selectTodoSettlements();

    @Select("""
        select c.cert_id as id, a.name as anchorName, c.cert_type as certType, date(c.expire_date) as due
        from t_anchor_cert c
        left join t_anchor a on a.anchor_id = c.anchor_id
        where c.deleted = 0 and c.expire_date <= date_add(curdate(), interval 60 day)
        order by c.expire_date
        """)
    List<Map<String, Object>> selectTodoCerts();

    @Select("""
        select c.contract_id as id, a.name as anchorName, c.contract_no as contractNo, date(c.end_date) as due
        from t_contract c
        left join t_anchor a on a.anchor_id = c.anchor_id
        where c.deleted = 0 and c.end_date <= date_add(curdate(), interval 60 day)
        order by c.end_date
        """)
    List<Map<String, Object>> selectTodoContracts();

    @Select("""
        select triage_id as id, kind, status, date(created_at) as created
        from t_alert_triage
        where deleted = 0 and status in ('new', 'triaged', 'assigned')
        order by created_at
        """)
    List<Map<String, Object>> selectTodoAlerts();

    @Select("""
        select sc.schedule_id as id, a.name as anchorName, date(sc.slot_start) as due
        from t_schedule sc
        left join t_anchor a on a.anchor_id = sc.anchor_id
        where sc.deleted = 0 and sc.conflict_flag = 1
        order by sc.slot_start
        """)
    List<Map<String, Object>> selectTodoConflicts();

    @Select("""
        select n.id, n.title, n.content, n.type, n.level, n.target_role as targetRole, n.created_at as createdAt,
               (select count(*) from t_notice_read r where r.notice_id = n.id and r.user_id = #{userId}) as readFlag
        from t_notice n
        where (#{role} = 'admin' or n.target_role in ('all', #{role}))
        order by n.created_at desc, n.id desc
        """)
    List<Map<String, Object>> selectNotices(@org.apache.ibatis.annotations.Param("role") String role,
                                            @org.apache.ibatis.annotations.Param("userId") Long userId);

    @Select("""
        select n.id from t_notice n
        where (#{role} = 'admin' or n.target_role in ('all', #{role}))
          and not exists (select 1 from t_notice_read r where r.notice_id = n.id and r.user_id = #{userId})
        """)
    List<Long> selectUnreadNoticeIds(@org.apache.ibatis.annotations.Param("role") String role,
                                     @org.apache.ibatis.annotations.Param("userId") Long userId);

    @org.apache.ibatis.annotations.Insert("insert ignore into t_notice_read (user_id, notice_id) values (#{userId}, #{noticeId})")
    int markRead(@org.apache.ibatis.annotations.Param("userId") Long userId,
                 @org.apache.ibatis.annotations.Param("noticeId") Long noticeId);
}
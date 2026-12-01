package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 产品面扩容 B4：主播成长 / 绩效排行榜 聚合查询（只读）
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
public interface TalentSurfaceMapper {

    @Select("""
        select anchor_id as anchorId, name, level, category, platform,
               risk_score as riskScore, sign_status as signStatus
        from t_anchor
        where deleted = 0 and sign_status = '已签约'
        order by anchor_id
        """)
    List<Map<String, Object>> selectSignedAnchors();

    @Select("""
        select t.training_id as trainingId, t.anchor_id as anchorId, t.course_id as courseId,
               t.theme, t.train_date as trainDate, t.trainer, t.result, t.score, t.status,
               c.title as courseTitle, c.type as courseType, c.duration_min as durationMin, c.pass_score as passScore
        from t_anchor_training t
        left join t_course c on c.id = t.course_id
        where t.deleted = 0 and t.anchor_id = #{id}
        order by t.train_date desc
        """)
    List<Map<String, Object>> selectTrainings(@Param("id") Long anchorId);

    @Select("""
        select anchor_id as anchorId, total_score as totalScore, dim_violation as dimViolation,
               dim_rectify as dimRectify, dim_overturn as dimOverturn
        from t_profile
        where anchor_id = #{id}
        """)
    Map<String, Object> selectProfile(@Param("id") Long anchorId);

    @Select("""
        select count(*) as c
        from t_violation v
        join t_review_task t on t.task_id = v.task_id
        join t_material m on m.material_id = t.material_id
        where v.deleted = 0 and m.owner_id = #{id} and v.created_at >= date_sub(curdate(), interval 30 day)
        """)
    Long countRecentViolations(@Param("id") Long anchorId);
}
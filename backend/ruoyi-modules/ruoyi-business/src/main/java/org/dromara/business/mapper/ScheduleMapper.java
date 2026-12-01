package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.dromara.business.domain.Schedule;
import org.dromara.business.domain.vo.ScheduleVo;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.util.List;
import java.util.Map;

/**
 * 直播排期Mapper接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface ScheduleMapper extends BaseMapperPlus<Schedule, ScheduleVo> {

    /**
     * 某条素材被哪些档期用上过（上播申请批准时写入 t_schedule_material）。
     * 主线监督用它把「归档 → 排期使用」这半圈显示出来，没有它这条链在界面上就是断的。
     */
    @Select("""
        select sm.schedule_id as scheduleId, sc.slot_start as slotStart, sc.conflict_flag as conflictFlag,
               s.session_id as sessionId, sm.bound_at as boundAt,
               sm.bound_by_name as boundByName, sm.request_id as requestId
        from t_schedule_material sm
        left join t_schedule sc on sc.schedule_id = sm.schedule_id
        left join t_session s on s.schedule_id = sm.schedule_id and s.deleted = 0
        where sm.deleted = 0 and sm.material_id = #{materialId}
        order by sm.bound_at desc
        """)
    List<Map<String, Object>> selectUsageByMaterial(@Param("materialId") Long materialId);

    /**
     * 排期 → 主播名。t_schedule 只存 anchor_id，列表与「选择档期」下拉里 66 个纯时间选项
     * 无法分辨是哪位主播的哪场，经理批准上播单时没法定档期（2026-11-26 自检结论）。
     */
    @Select("""
        select sc.schedule_id as scheduleId, a.name as anchorName, a.level as anchorLevel
        from t_schedule sc
        left join t_anchor a on a.anchor_id = sc.anchor_id and a.deleted = 0
        where sc.deleted = 0
        """)
    List<Map<String, Object>> selectAnchorNames();
}

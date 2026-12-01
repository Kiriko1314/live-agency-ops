package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 直播排期对象 t_schedule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_schedule")
public class Schedule extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 排期ID
     */
    @TableId(value = "schedule_id")
    private Long scheduleId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 场地ID(→t_studio)
     */
    private Long studioId;

    /**
     * 关联商单ID(→t_order)
     */
    private Long orderId;

    /**
     * 档期开始
     */
    private Date slotStart;

    /**
     * 档期结束
     */
    private Date slotEnd;

    /**
     * 冲突标记 0无 1有
     */
    private Long conflictFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}

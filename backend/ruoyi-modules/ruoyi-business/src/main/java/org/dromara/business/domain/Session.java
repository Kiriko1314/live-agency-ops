package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 直播场次档案对象 t_session
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_session")
public class Session extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 场次ID
     */
    @TableId(value = "session_id")
    private Long sessionId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 关联商单ID(→t_order)
     */
    private Long orderId;

    /**
     * 关联排期ID(→t_schedule)
     */
    private Long scheduleId;

    /**
     * 开播时间
     */
    private Date startTime;

    /**
     * 下播时间
     */
    private Date endTime;

    /**
     * 归档状态(未归档/已归档)
     */
    private String archiveStatus;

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

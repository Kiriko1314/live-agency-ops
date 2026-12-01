package org.dromara.business.domain.bo;

import org.dromara.business.domain.Schedule;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 直播排期业务对象 t_schedule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Schedule.class, reverseConvertGenerate = false)
public class ScheduleBo extends BaseEntity {

    /**
     * 排期ID
     */
    @NotNull(message = "排期ID不能为空", groups = { EditGroup.class })
    private Long scheduleId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 场地ID
     */
    private Long studioId;

    /**
     * 关联商单ID
     */
    private Long orderId;

    /**
     * 档期开始
     */
    @NotNull(message = "档期开始不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date slotStart;

    /**
     * 档期结束
     */
    @NotNull(message = "档期结束不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date slotEnd;

    /**
     * 冲突标记
     */
    @NotNull(message = "冲突标记不能为空", groups = { AddGroup.class, EditGroup.class })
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
     * 逻辑删除
     */
    private Long deleted;


}

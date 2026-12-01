package org.dromara.business.domain.bo;

import org.dromara.business.domain.Session;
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
 * 直播场次档案业务对象 t_session
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Session.class, reverseConvertGenerate = false)
public class SessionBo extends BaseEntity {

    /**
     * 场次ID
     */
    @NotNull(message = "场次ID不能为空", groups = { EditGroup.class })
    private Long sessionId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 关联商单ID
     */
    private Long orderId;

    /**
     * 关联排期ID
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
     * 归档状态
     */
    @NotBlank(message = "归档状态不能为空", groups = { AddGroup.class, EditGroup.class })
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
     * 逻辑删除
     */
    private Long deleted;


}

package org.dromara.business.domain.bo;

import org.dromara.business.domain.Rectify;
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
 * 整改任务业务对象 t_rectify
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Rectify.class, reverseConvertGenerate = false)
public class RectifyBo extends BaseEntity {

    /**
     * 整改任务ID
     */
    @NotNull(message = "整改任务ID不能为空", groups = { EditGroup.class })
    private Long rectifyId;

    /**
     * 违规项ID
     */
    @NotNull(message = "违规项ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long violationId;

    /**
     * 责任人
     */
    private Long ownerId;

    /**
     * 整改期限
     */
    private Date deadline;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String status;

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

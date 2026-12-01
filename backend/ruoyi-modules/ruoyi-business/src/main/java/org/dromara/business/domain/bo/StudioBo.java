package org.dromara.business.domain.bo;

import org.dromara.business.domain.Studio;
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
 * 直播场地业务对象 t_studio
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Studio.class, reverseConvertGenerate = false)
public class StudioBo extends BaseEntity {

    /**
     * 场地ID
     */
    @NotNull(message = "场地ID不能为空", groups = { EditGroup.class })
    private Long studioId;

    /**
     * 场地名称
     */
    @NotBlank(message = "场地名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String studioName;

    /**
     * 场地类型
     */
    @NotBlank(message = "场地类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String type;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String status;

    /**
     * 备注
     */
    private String remark;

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

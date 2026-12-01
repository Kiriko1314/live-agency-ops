package org.dromara.business.domain.bo;

import org.dromara.business.domain.Material;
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
 * 内容素材业务对象 t_material
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Material.class, reverseConvertGenerate = false)
public class MaterialBo extends BaseEntity {

    /**
     * 素材ID
     */
    @NotNull(message = "素材ID不能为空", groups = { EditGroup.class })
    private Long materialId;

    /**
     * 提交人
     */
    private Long ownerId;

    /**
     * 类型
     */
    @NotBlank(message = "类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String type;

    /**
     * 素材正文
     */
    @NotBlank(message = "素材正文不能为空", groups = { AddGroup.class, EditGroup.class })
    private String content;

    /**
     * SimHash指纹
     */
    private Long simhash;

    /**
     * 审核状态
     */
    @NotBlank(message = "审核状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String reviewStatus;

    /**
     * 合规自检结果
     */
    private String selfCheckResult;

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

package org.dromara.business.domain.bo;

import org.dromara.business.domain.VariantMap;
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
 * 变体映射业务对象 t_variant_map
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = VariantMap.class, reverseConvertGenerate = false)
public class VariantMapBo extends BaseEntity {

    /**
     * 映射ID
     */
    @NotNull(message = "映射ID不能为空", groups = { EditGroup.class })
    private Long mapId;

    /**
     * 变体形式
     */
    @NotBlank(message = "变体形式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String variantForm;

    /**
     * 还原标准形式
     */
    @NotBlank(message = "还原标准形式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String standardForm;

    /**
     * 种类
     */
    @NotBlank(message = "种类不能为空", groups = { AddGroup.class, EditGroup.class })
    private String kind;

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

package org.dromara.business.domain.bo;

import org.dromara.business.domain.RulePack;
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
 * 规则包业务对象 t_rule_pack
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = RulePack.class, reverseConvertGenerate = false)
public class RulePackBo extends BaseEntity {

    /**
     * 规则包ID
     */
    @NotNull(message = "规则包ID不能为空", groups = { EditGroup.class })
    private Long packId;

    /**
     * 规则包名称
     */
    @NotBlank(message = "规则包名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String packName;

    /**
     * 适用内容类型
     */
    private String contentType;

    /**
     * 启用
     */
    @NotNull(message = "启用不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long enabled;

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

package org.dromara.business.domain.bo;

import org.dromara.business.domain.Rule;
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
 * 规则业务对象 t_rule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Rule.class, reverseConvertGenerate = false)
public class RuleBo extends BaseEntity {

    /**
     * 规则ID
     */
    @NotNull(message = "规则ID不能为空", groups = { EditGroup.class })
    private Long ruleId;

    /**
     * 规则包ID
     */
    @NotNull(message = "规则包ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long packId;

    /**
     * 匹配模式/关键词
     */
    @NotBlank(message = "匹配模式/关键词不能为空", groups = { AddGroup.class, EditGroup.class })
    private String pattern;

    /**
     * 违规类型
     */
    @NotBlank(message = "违规类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String type;

    /**
     * 严重度
     */
    @NotBlank(message = "严重度不能为空", groups = { AddGroup.class, EditGroup.class })
    private String severity;

    /**
     * 加权权重
     */
    @NotNull(message = "加权权重不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long weight;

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

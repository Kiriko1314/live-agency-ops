package org.dromara.business.domain.bo;

import org.dromara.business.domain.Violation;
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
 * 违规项业务对象 t_violation
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Violation.class, reverseConvertGenerate = false)
public class ViolationBo extends BaseEntity {

    /**
     * 违规项ID
     */
    @NotNull(message = "违规项ID不能为空", groups = { EditGroup.class })
    private Long violationId;

    /**
     * 审查任务ID
     */
    @NotNull(message = "审查任务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long taskId;

    /**
     * 违规片段
     */
    @NotBlank(message = "违规片段不能为空", groups = { AddGroup.class, EditGroup.class })
    private String snippet;

    /**
     * 违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)
     */
    @NotBlank(message = "违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)不能为空", groups = { AddGroup.class, EditGroup.class })
    private String type;

    /**
     * 严重度
     */
    @NotBlank(message = "严重度不能为空", groups = { AddGroup.class, EditGroup.class })
    private String severity;

    /**
     * 人工判定
     */
    private String humanResult;

    /**
     * 人工判定备注
     */
    private String humanNote;

    /**
     * 人工判定时间
     */
    private Date reviewedAt;

    /**
     * 依据法条ID
     */
    private Long clauseId;

    /**
     * 片段SimHash
     */
    private Long simhash;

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

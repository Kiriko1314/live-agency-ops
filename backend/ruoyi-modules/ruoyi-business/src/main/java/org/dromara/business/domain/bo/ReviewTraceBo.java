package org.dromara.business.domain.bo;

import org.dromara.business.domain.ReviewTrace;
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
 * 审查留痕(追加型)业务对象 t_review_trace
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ReviewTrace.class, reverseConvertGenerate = false)
public class ReviewTraceBo extends BaseEntity {

    /**
     * 留痕ID
     */
    @NotNull(message = "留痕ID不能为空", groups = { EditGroup.class })
    private Long traceId;

    /**
     * 审查任务ID
     */
    @NotNull(message = "审查任务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long taskId;

    /**
     * 链路步骤
     */
    @NotBlank(message = "链路步骤不能为空", groups = { AddGroup.class, EditGroup.class })
    private String step;

    /**
     * 输入摘要
     */
    private String inputDigest;

    /**
     * 输出摘要
     */
    private String outputDigest;

    /**
     * 耗时(毫秒)
     */
    private Long elapsedMs;

    /**
     * 执行时间
     */
    @NotNull(message = "执行时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date createdAt;


}

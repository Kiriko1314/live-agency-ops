package org.dromara.business.domain.bo;

import org.dromara.business.domain.RecheckMark;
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
 * 复核标注业务对象 t_recheck_mark
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = RecheckMark.class, reverseConvertGenerate = false)
public class RecheckMarkBo extends BaseEntity {

    /**
     * 标注ID
     */
    @NotNull(message = "标注ID不能为空", groups = { EditGroup.class })
    private Long markId;

    /**
     * 审查任务ID
     */
    @NotNull(message = "审查任务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long taskId;

    /**
     * 违规项ID
     */
    private Long violationId;

    /**
     * 裁定
     */
    @NotBlank(message = "裁定不能为空", groups = { AddGroup.class, EditGroup.class })
    private String verdict;

    /**
     * 复核员
     */
    private Long markerId;

    /**
     * 入评测集
     */
    @NotNull(message = "入评测集不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long inEvalSet;

    /**
     * 标注时间
     */
    @NotNull(message = "标注时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date createdAt;


}

package org.dromara.business.domain.bo;

import org.dromara.business.domain.ReviewTask;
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
 * 审查任务业务对象 t_review_task
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ReviewTask.class, reverseConvertGenerate = false)
public class ReviewTaskBo extends BaseEntity {

    /**
     * 审查任务ID
     */
    @NotNull(message = "审查任务ID不能为空", groups = { EditGroup.class })
    private Long taskId;

    /**
     * 素材ID
     */
    @NotNull(message = "素材ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long materialId;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String status;

    /**
     * 接单复核员ID
     */
    private Long assigneeId;

    /**
     * 接单复核员
     */
    private String assigneeName;

    /**
     * 接单时间
     */
    private Date claimedAt;

    /**
     * 复核结论
     */
    private String conclusion;

    /**
     * 当前审查轮次ID
     */
    private Long currentRoundId;

    /**
     * 复核意见/驳回原因
     */
    private String reviewComment;

    /**
     * 复核完成时间
     */
    private Date reviewedAt;

    /**
     * 整改稿
     */
    private String revisedContent;

    /**
     * 整改附件JSON
     */
    private String attachments;

    /**
     * 人工判定快照JSON
     */
    private String humanChecks;

    /**
     * 综合风险分
     */
    private Long riskScore;

    /**
     * AI辅助状态
     */
    @NotBlank(message = "AI辅助状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String aiAssistStatus;

    /**
     * AI改写建议
     */
    private String aiSuggestion;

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

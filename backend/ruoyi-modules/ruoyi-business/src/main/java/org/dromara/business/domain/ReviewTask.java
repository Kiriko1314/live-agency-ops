package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 审查任务对象 t_review_task
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_review_task")
public class ReviewTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 审查任务ID
     */
    @TableId(value = "task_id")
    private Long taskId;

    /**
     * 素材ID(→t_material)
     */
    private Long materialId;

    /**
     * 状态(待初审/待复核/待审批/已归档/已驳回)
     */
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
     * 复核结论(通过/驳回)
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
     * 复核整改稿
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
     * AI辅助状态(未启用/已生成)
     */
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
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}

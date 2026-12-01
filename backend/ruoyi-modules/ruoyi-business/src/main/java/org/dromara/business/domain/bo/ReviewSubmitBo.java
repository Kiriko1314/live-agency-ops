package org.dromara.business.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 复核提交/暂存参数
 *
 * @author zhaohaibo
 * @date 2026-11-17
 */
@Data
public class ReviewSubmitBo {

    @NotNull(message = "审查任务ID不能为空")
    private Long taskId;

    /**
     * 通过 / 驳回；暂存时为空
     */
    private String conclusion;

    /**
     * 复核意见 / 驳回原因
     */
    private String comment;

    /**
     * 整改稿
     */
    private String revisedContent;

    /**
     * 附件JSON：[{name,url,size}]
     */
    private String attachments;

    /**
     * 人工判定JSON：[{violationId,decision,note}]
     */
    private String decisions;

    private Long riskScore;

    /**
     * 静默加载当前轮：只重跑证据，不写“提交整改稿复审”动作
     */
    private Boolean silent;
}
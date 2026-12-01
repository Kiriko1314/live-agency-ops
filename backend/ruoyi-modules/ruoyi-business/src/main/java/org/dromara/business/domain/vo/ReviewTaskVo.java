package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.ReviewTask;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 审查任务视图对象 t_review_task
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ReviewTask.class)
public class ReviewTaskVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 审查任务ID
     */
    @ExcelProperty(value = "审查任务ID")
    private Long taskId;

    /**
     * 素材ID(→t_material)
     */
    @ExcelProperty(value = "素材ID(→t_material)")
    private Long materialId;

    /**
     * 状态(待初审/待复核/待审批/已归档/已驳回)
     */
    @ExcelProperty(value = "状态(待初审/待复核/待审批/已归档/已驳回)")
    private String status;

    /**
     * 接单复核员ID
     */
    @ExcelProperty(value = "接单复核员ID")
    private Long assigneeId;

    /**
     * 接单复核员
     */
    @ExcelProperty(value = "接单复核员")
    private String assigneeName;

    /**
     * 接单时间
     */
    @ExcelProperty(value = "接单时间")
    private Date claimedAt;

    /**
     * 复核结论(通过/驳回)
     */
    @ExcelProperty(value = "复核结论")
    private String conclusion;

    /**
     * 当前审查轮次ID
     */
    @ExcelProperty(value = "当前审查轮次ID")
    private Long currentRoundId;

    /**
     * 复核意见/驳回原因
     */
    @ExcelProperty(value = "复核意见")
    private String reviewComment;

    /**
     * 复核完成时间
     */
    @ExcelProperty(value = "复核完成时间")
    private Date reviewedAt;

    /**
     * 整改稿
     */
    @ExcelProperty(value = "整改稿")
    private String revisedContent;

    /**
     * 整改附件JSON
     */
    @ExcelProperty(value = "整改附件")
    private String attachments;

    /**
     * 人工判定快照JSON
     */
    @ExcelProperty(value = "人工判定")
    private String humanChecks;

    /**
     * 综合风险分
     */
    @ExcelProperty(value = "综合风险分")
    private Long riskScore;

    /**
     * AI辅助状态(未启用/已生成)
     */
    @ExcelProperty(value = "AI辅助状态(未启用/已生成)")
    private String aiAssistStatus;

    /**
     * AI改写建议
     */
    @ExcelProperty(value = "AI改写建议")
    private String aiSuggestion;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updatedAt;

    /**
     * 逻辑删除 0否 1是
     */
    @ExcelProperty(value = "逻辑删除 0否 1是")
    private Long deleted;


}

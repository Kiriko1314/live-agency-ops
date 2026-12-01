package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 违规项对象 t_violation
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_violation")
public class Violation extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 违规项ID
     */
    @TableId(value = "violation_id")
    private Long violationId;

    /**
     * 审查任务ID(→t_review_task)
     */
    private Long taskId;

    /**
     * 违规片段
     */
    private String snippet;

    /**
     * 违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)
     */
    private String type;

    /**
     * 严重度(高/中/低)
     */
    private String severity;

    /**
     * 人工判定(待确认/确认/误报)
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
     * 依据法条ID(→t_law_clause)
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
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}

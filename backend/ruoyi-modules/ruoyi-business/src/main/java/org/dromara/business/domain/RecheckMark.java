package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 复核标注对象 t_recheck_mark
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_recheck_mark")
public class RecheckMark extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标注ID
     */
    @TableId(value = "mark_id")
    private Long markId;

    /**
     * 审查任务ID(→t_review_task)
     */
    private Long taskId;

    /**
     * 违规项ID(→t_violation)
     */
    private Long violationId;

    /**
     * 裁定(确认/推翻/改判)
     */
    private String verdict;

    /**
     * 复核员(→t_user)
     */
    private Long markerId;

    /**
     * 是否入评测集 0否 1是
     */
    private Long inEvalSet;

    /**
     * 标注时间
     */
    private Date createdAt;


}

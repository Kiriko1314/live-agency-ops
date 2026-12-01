package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 审查留痕(追加型)对象 t_review_trace
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_review_trace")
public class ReviewTrace extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 留痕ID
     */
    @TableId(value = "trace_id")
    private Long traceId;

    /**
     * 审查任务ID(→t_review_task)
     */
    private Long taskId;

    /**
     * 链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)
     */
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
    private Date createdAt;


}

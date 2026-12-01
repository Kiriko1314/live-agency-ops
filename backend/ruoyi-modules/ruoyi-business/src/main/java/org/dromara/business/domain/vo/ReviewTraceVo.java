package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.ReviewTrace;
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
 * 审查留痕(追加型)视图对象 t_review_trace
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ReviewTrace.class)
public class ReviewTraceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 留痕ID
     */
    @ExcelProperty(value = "留痕ID")
    private Long traceId;

    /**
     * 审查任务ID(→t_review_task)
     */
    @ExcelProperty(value = "审查任务ID(→t_review_task)")
    private Long taskId;

    /**
     * 链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)
     */
    @ExcelProperty(value = "链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)")
    private String step;

    /**
     * 输入摘要
     */
    @ExcelProperty(value = "输入摘要")
    private String inputDigest;

    /**
     * 输出摘要
     */
    @ExcelProperty(value = "输出摘要")
    private String outputDigest;

    /**
     * 耗时(毫秒)
     */
    @ExcelProperty(value = "耗时(毫秒)")
    private Long elapsedMs;

    /**
     * 执行时间
     */
    @ExcelProperty(value = "执行时间")
    private Date createdAt;


}

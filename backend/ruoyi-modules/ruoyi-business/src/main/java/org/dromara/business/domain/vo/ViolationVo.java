package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Violation;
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
 * 违规项视图对象 t_violation
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Violation.class)
public class ViolationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 违规项ID
     */
    @ExcelProperty(value = "违规项ID")
    private Long violationId;

    /**
     * 审查任务ID(→t_review_task)
     */
    @ExcelProperty(value = "审查任务ID(→t_review_task)")
    private Long taskId;

    /**
     * 违规片段
     */
    @ExcelProperty(value = "违规片段")
    private String snippet;

    /**
     * 违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)
     */
    @ExcelProperty(value = "违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)")
    private String type;

    /**
     * 严重度(高/中/低)
     */
    @ExcelProperty(value = "严重度(高/中/低)")
    private String severity;

    /**
     * 人工判定(待确认/确认/误报)
     */
    @ExcelProperty(value = "人工判定")
    private String humanResult;

    /**
     * 人工判定备注
     */
    @ExcelProperty(value = "人工判定备注")
    private String humanNote;

    /**
     * 人工判定时间
     */
    @ExcelProperty(value = "人工判定时间")
    private Date reviewedAt;

    /**
     * 依据法条ID(→t_law_clause)
     */
    @ExcelProperty(value = "依据法条ID(→t_law_clause)")
    private Long clauseId;

    /**
     * 片段SimHash
     */
    @ExcelProperty(value = "片段SimHash")
    private Long simhash;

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

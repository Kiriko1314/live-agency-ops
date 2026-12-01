package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.LawCase;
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
 * 处罚案例库视图对象 t_law_case
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = LawCase.class)
public class LawCaseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 案例ID
     */
    @ExcelProperty(value = "案例ID")
    private Long caseId;

    /**
     * 依据法条ID(→t_law_clause)
     */
    @ExcelProperty(value = "依据法条ID(→t_law_clause)")
    private Long clauseId;

    /**
     * 处罚机关
     */
    @ExcelProperty(value = "处罚机关")
    private String authority;

    /**
     * 处罚文书编号
     */
    @ExcelProperty(value = "处罚文书编号")
    private String penaltyDocNo;

    /**
     * 案例摘要
     */
    @ExcelProperty(value = "案例摘要")
    private String summary;

    /**
     * 公布日期
     */
    @ExcelProperty(value = "公布日期")
    private Date publishDate;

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

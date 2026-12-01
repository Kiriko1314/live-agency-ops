package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.LawClause;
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
 * 法规条款库视图对象 t_law_clause
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = LawClause.class)
public class LawClauseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 法条ID
     */
    @ExcelProperty(value = "法条ID")
    private Long clauseId;

    /**
     * 法规名称
     */
    @ExcelProperty(value = "法规名称")
    private String lawName;

    /**
     * 条款号
     */
    @ExcelProperty(value = "条款号")
    private String articleNo;

    /**
     * 条款全文
     */
    @ExcelProperty(value = "条款全文")
    private String fullText;

    /**
     * 适用违规类别
     */
    @ExcelProperty(value = "适用违规类别")
    private String category;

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

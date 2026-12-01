package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.RecheckMark;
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
 * 复核标注视图对象 t_recheck_mark
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = RecheckMark.class)
public class RecheckMarkVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标注ID
     */
    @ExcelProperty(value = "标注ID")
    private Long markId;

    /**
     * 审查任务ID(→t_review_task)
     */
    @ExcelProperty(value = "审查任务ID(→t_review_task)")
    private Long taskId;

    /**
     * 违规项ID(→t_violation)
     */
    @ExcelProperty(value = "违规项ID(→t_violation)")
    private Long violationId;

    /**
     * 裁定(确认/推翻/改判)
     */
    @ExcelProperty(value = "裁定(确认/推翻/改判)")
    private String verdict;

    /**
     * 复核员(→t_user)
     */
    @ExcelProperty(value = "复核员(→t_user)")
    private Long markerId;

    /**
     * 是否入评测集 0否 1是
     */
    @ExcelProperty(value = "是否入评测集 0否 1是")
    private Long inEvalSet;

    /**
     * 标注时间
     */
    @ExcelProperty(value = "标注时间")
    private Date createdAt;


}

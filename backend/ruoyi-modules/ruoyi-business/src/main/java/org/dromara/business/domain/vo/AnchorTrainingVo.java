package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.AnchorTraining;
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
 * 主播培训考核记录视图对象 t_anchor_training
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AnchorTraining.class)
public class AnchorTrainingVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 培训记录ID
     */
    @ExcelProperty(value = "培训记录ID")
    private Long trainingId;

    /**
     * 主播ID(→t_anchor)
     */
    @ExcelProperty(value = "主播ID(→t_anchor)")
    private Long anchorId;

    /**
     * 培训主题
     */
    @ExcelProperty(value = "培训主题")
    private String theme;

    /**
     * 培训日期
     */
    @ExcelProperty(value = "培训日期")
    private Date trainDate;

    /**
     * 讲师/组织人
     */
    @ExcelProperty(value = "讲师/组织人")
    private String trainer;

    /**
     * 考核结果(合格/不合格/补考)
     */
    @ExcelProperty(value = "考核结果(合格/不合格/补考)")
    private String result;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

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

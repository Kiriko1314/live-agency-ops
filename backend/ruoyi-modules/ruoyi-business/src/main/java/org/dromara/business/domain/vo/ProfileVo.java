package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Profile;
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
 * 主播合规画像(派生,由t_score_detail汇总)视图对象 t_profile
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Profile.class)
public class ProfileVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主播ID(主键兼外键,1:1)
     */
    @ExcelProperty(value = "主播ID(主键兼外键,1:1)")
    private Long anchorId;

    /**
     * 综合合规分
     */
    @ExcelProperty(value = "综合合规分")
    private Long totalScore;

    /**
     * 内容违规维度分
     */
    @ExcelProperty(value = "内容违规维度分")
    private Long dimViolation;

    /**
     * 整改时效维度分
     */
    @ExcelProperty(value = "整改时效维度分")
    private Long dimRectify;

    /**
     * 复核推翻维度分
     */
    @ExcelProperty(value = "复核推翻维度分")
    private Long dimOverturn;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updatedAt;


}

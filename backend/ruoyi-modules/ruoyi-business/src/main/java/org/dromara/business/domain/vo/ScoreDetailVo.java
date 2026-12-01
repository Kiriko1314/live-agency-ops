package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.ScoreDetail;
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
 * 画像评分明细(追加型)视图对象 t_score_detail
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ScoreDetail.class)
public class ScoreDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @ExcelProperty(value = "明细ID")
    private Long detailId;

    /**
     * 主播ID(→t_anchor)
     */
    @ExcelProperty(value = "主播ID(→t_anchor)")
    private Long anchorId;

    /**
     * 事件类型(违规/整改/复核推翻)
     */
    @ExcelProperty(value = "事件类型(违规/整改/复核推翻)")
    private String eventType;

    /**
     * 分值变化(正加负减)
     */
    @ExcelProperty(value = "分值变化(正加负减)")
    private Long delta;

    /**
     * 来源ID(违规项/整改/标注ID)
     */
    @ExcelProperty(value = "来源ID(违规项/整改/标注ID)")
    private Long sourceId;

    /**
     * 发生时间
     */
    @ExcelProperty(value = "发生时间")
    private Date createdAt;


}

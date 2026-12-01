package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Anchor;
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
 * 主播档案视图对象 t_anchor
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Anchor.class)
public class AnchorVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主播ID
     */
    @ExcelProperty(value = "主播ID")
    private Long anchorId;

    /**
     * 主播姓名/艺名
     */
    @ExcelProperty(value = "主播姓名/艺名")
    private String name;

    /**
     * 性别 0未知 1男 2女
     */
    @ExcelProperty(value = "性别 0未知 1男 2女")
    private Long gender;

    /**
     * 联系电话
     */
    @ExcelProperty(value = "联系电话")
    private String phone;

    /**
     * 主要直播平台
     */
    @ExcelProperty(value = "主要直播平台")
    private String platform;

    /**
     * 主类目
     */
    @ExcelProperty(value = "主类目")
    private String category;

    /**
     * 等级(普通/金牌/头部)
     */
    @ExcelProperty(value = "等级(普通/金牌/头部)")
    private String level;

    /**
     * 签约状态(未签约/在约/解约)
     */
    @ExcelProperty(value = "签约状态(未签约/在约/解约)")
    private String signStatus;

    /**
     * 合规风险分缓存(与t_profile.total_score同步)
     */
    @ExcelProperty(value = "合规风险分缓存(与t_profile.total_score同步)")
    private Long riskScore;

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

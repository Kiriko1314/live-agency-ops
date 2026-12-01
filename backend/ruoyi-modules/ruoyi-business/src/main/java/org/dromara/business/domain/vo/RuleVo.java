package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Rule;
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
 * 规则视图对象 t_rule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Rule.class)
public class RuleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @ExcelProperty(value = "规则ID")
    private Long ruleId;

    /**
     * 规则包ID(→t_rule_pack)
     */
    @ExcelProperty(value = "规则包ID(→t_rule_pack)")
    private Long packId;

    /**
     * 匹配模式/关键词
     */
    @ExcelProperty(value = "匹配模式/关键词")
    private String pattern;

    /**
     * 违规类型(四类)
     */
    @ExcelProperty(value = "违规类型(四类)")
    private String type;

    /**
     * 默认严重度(高/中/低)
     */
    @ExcelProperty(value = "默认严重度(高/中/低)")
    private String severity;

    /**
     * 加权权重
     */
    @ExcelProperty(value = "加权权重")
    private Long weight;

    /**
     * 启用 0停用 1启用
     */
    @ExcelProperty(value = "启用 0停用 1启用")
    private Long enabled;

    /**
     * 发布状态 draft/published/retired
     */
    private String pubStatus;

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

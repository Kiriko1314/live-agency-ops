package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.RulePack;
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
 * 规则包视图对象 t_rule_pack
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = RulePack.class)
public class RulePackVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则包ID
     */
    @ExcelProperty(value = "规则包ID")
    private Long packId;

    /**
     * 规则包名称
     */
    @ExcelProperty(value = "规则包名称")
    private String packName;

    /**
     * 适用内容类型(文案/话术/通用)
     */
    @ExcelProperty(value = "适用内容类型(文案/话术/通用)")
    private String contentType;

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

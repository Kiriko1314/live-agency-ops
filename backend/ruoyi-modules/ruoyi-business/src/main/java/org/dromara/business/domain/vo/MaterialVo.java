package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Material;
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
 * 内容素材视图对象 t_material
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Material.class)
public class MaterialVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 素材ID
     */
    @ExcelProperty(value = "素材ID")
    private Long materialId;

    /**
     * 提交人(→t_user)
     */
    @ExcelProperty(value = "提交人(→t_user)")
    private Long ownerId;

    /**
     * 类型(文案/话术)
     */
    @ExcelProperty(value = "类型(文案/话术)")
    private String type;

    /**
     * 素材正文
     */
    @ExcelProperty(value = "素材正文")
    private String content;

    /**
     * SimHash指纹(64位)
     */
    @ExcelProperty(value = "SimHash指纹(64位)")
    private Long simhash;

    /**
     * 审核状态(未提交/待初审/待复核/待审批/已归档/已驳回)
     */
    @ExcelProperty(value = "审核状态(未提交/待初审/待复核/待审批/已归档/已驳回)")
    private String reviewStatus;

    /**
     * 合规自检结果
     */
    @ExcelProperty(value = "合规自检结果")
    private String selfCheckResult;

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

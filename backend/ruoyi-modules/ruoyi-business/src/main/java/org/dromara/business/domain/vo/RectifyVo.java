package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Rectify;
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
 * 整改任务视图对象 t_rectify
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Rectify.class)
public class RectifyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 整改任务ID
     */
    @ExcelProperty(value = "整改任务ID")
    private Long rectifyId;

    /**
     * 违规项ID(→t_violation)
     */
    @ExcelProperty(value = "违规项ID(→t_violation)")
    private Long violationId;

    /**
     * 责任人(→t_user)
     */
    @ExcelProperty(value = "责任人(→t_user)")
    private Long ownerId;

    /**
     * 整改期限
     */
    @ExcelProperty(value = "整改期限")
    private Date deadline;

    /**
     * 状态(整改中/待复审/已销项/已超期)
     */
    @ExcelProperty(value = "状态(整改中/待复审/已销项/已超期)")
    private String status;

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

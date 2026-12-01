package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Schedule;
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
 * 直播排期视图对象 t_schedule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Schedule.class)
public class ScheduleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 排期ID
     */
    @ExcelProperty(value = "排期ID")
    private Long scheduleId;

    /**
     * 主播ID(→t_anchor)
     */
    @ExcelProperty(value = "主播ID(→t_anchor)")
    private Long anchorId;

    /**
     * 场地ID(→t_studio)
     */
    @ExcelProperty(value = "场地ID(→t_studio)")
    private Long studioId;

    /**
     * 关联商单ID(→t_order)
     */
    @ExcelProperty(value = "关联商单ID(→t_order)")
    private Long orderId;

    /**
     * 档期开始
     */
    @ExcelProperty(value = "档期开始")
    private Date slotStart;

    /**
     * 档期结束
     */
    @ExcelProperty(value = "档期结束")
    private Date slotEnd;

    /**
     * 冲突标记 0无 1有
     */
    @ExcelProperty(value = "冲突标记 0无 1有")
    private Long conflictFlag;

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

    /**
     * 主播名称（非 t_schedule 字段，列表与「选择档期」下拉展示用，由 ScheduleController 现查现填）
     */
    private String anchorName;


}

package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Session;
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
 * 直播场次档案视图对象 t_session
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Session.class)
public class SessionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 场次ID
     */
    @ExcelProperty(value = "场次ID")
    private Long sessionId;

    /**
     * 主播ID(→t_anchor)
     */
    @ExcelProperty(value = "主播ID(→t_anchor)")
    private Long anchorId;

    /**
     * 关联商单ID(→t_order)
     */
    @ExcelProperty(value = "关联商单ID(→t_order)")
    private Long orderId;

    /**
     * 关联排期ID(→t_schedule)
     */
    @ExcelProperty(value = "关联排期ID(→t_schedule)")
    private Long scheduleId;

    /**
     * 开播时间
     */
    @ExcelProperty(value = "开播时间")
    private Date startTime;

    /**
     * 下播时间
     */
    @ExcelProperty(value = "下播时间")
    private Date endTime;

    /**
     * 归档状态(未归档/已归档)
     */
    @ExcelProperty(value = "归档状态(未归档/已归档)")
    private String archiveStatus;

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

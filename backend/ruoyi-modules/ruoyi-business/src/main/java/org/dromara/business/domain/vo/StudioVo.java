package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Studio;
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
 * 直播场地视图对象 t_studio
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Studio.class)
public class StudioVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 场地ID
     */
    @ExcelProperty(value = "场地ID")
    private Long studioId;

    /**
     * 场地名称
     */
    @ExcelProperty(value = "场地名称")
    private String studioName;

    /**
     * 场地类型(直播间/演播厅/外景)
     */
    @ExcelProperty(value = "场地类型(直播间/演播厅/外景)")
    private String type;

    /**
     * 状态(可用/停用/维修)
     */
    @ExcelProperty(value = "状态(可用/停用/维修)")
    private String status;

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

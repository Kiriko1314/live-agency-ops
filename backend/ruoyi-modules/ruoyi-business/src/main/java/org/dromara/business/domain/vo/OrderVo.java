package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.Order;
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
 * 商单视图对象 t_order
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Order.class)
public class OrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商单ID
     */
    @ExcelProperty(value = "商单ID")
    private Long orderId;

    /**
     * 商单编号
     */
    @ExcelProperty(value = "商单编号")
    private String orderNo;

    /**
     * 客户ID(→t_client)
     */
    @ExcelProperty(value = "客户ID(→t_client)")
    private Long clientId;

    /**
     * 商单品类
     */
    @ExcelProperty(value = "商单品类")
    private String category;

    /**
     * 商单金额
     */
    @ExcelProperty(value = "商单金额")
    private Long amount;

    /**
     * 成本(毛利=金额-成本)
     */
    @ExcelProperty(value = "成本")
    private Long cost;

    /**
     * 期望档期起
     */
    @ExcelProperty(value = "期望档期起")
    private Date expectStart;

    /**
     * 评审状态(待评审/预检中/待排期/已驳回/已排期)
     */
    @ExcelProperty(value = "评审状态(待评审/预检中/待排期/已驳回/已排期)")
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

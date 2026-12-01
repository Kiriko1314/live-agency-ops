package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.OrderGoods;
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
 * 商单商品视图对象 t_order_goods
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = OrderGoods.class)
public class OrderGoodsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商单商品ID
     */
    @ExcelProperty(value = "商单商品ID")
    private Long goodsId;

    /**
     * 商单ID(→t_order)
     */
    @ExcelProperty(value = "商单ID(→t_order)")
    private Long orderId;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String goodsName;

    /**
     * 商品类目
     */
    @ExcelProperty(value = "商品类目")
    private String category;

    /**
     * 预检状态(待预检/通过/不通过)
     */
    @ExcelProperty(value = "预检状态(待预检/通过/不通过)")
    private String precheckStatus;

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

package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.GoodsPrecheck;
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
 * 商品合规预检记录视图对象 t_goods_precheck
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GoodsPrecheck.class)
public class GoodsPrecheckVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预检记录ID
     */
    @ExcelProperty(value = "预检记录ID")
    private Long precheckId;

    /**
     * 商单商品ID(→t_order_goods)
     */
    @ExcelProperty(value = "商单商品ID(→t_order_goods)")
    private Long goodsId;

    /**
     * 预检结果(通过/不通过)
     */
    @ExcelProperty(value = "预检结果(通过/不通过)")
    private String result;

    /**
     * 不通过原因/禁排理由
     */
    @ExcelProperty(value = "不通过原因/禁排理由")
    private String blocker;

    /**
     * 预检人(→t_user)
     */
    @ExcelProperty(value = "预检人(→t_user)")
    private Long checkerId;

    /**
     * 预检时间
     */
    @ExcelProperty(value = "预检时间")
    private Date checkedAt;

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

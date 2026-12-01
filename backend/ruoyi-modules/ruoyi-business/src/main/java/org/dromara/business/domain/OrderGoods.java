package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 商单商品对象 t_order_goods
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_goods")
public class OrderGoods extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商单商品ID
     */
    @TableId(value = "goods_id")
    private Long goodsId;

    /**
     * 商单ID(→t_order)
     */
    private Long orderId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品类目
     */
    private String category;

    /**
     * 预检状态(待预检/通过/不通过)
     */
    private String precheckStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}

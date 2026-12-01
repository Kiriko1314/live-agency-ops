package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 选品商品库对象 t_product
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@Data
@TableName("t_product")
public class Product {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String productName;

    private String category;

    private BigDecimal price;

    private BigDecimal cost;

    /** 佣金率% */
    private BigDecimal commissionRate;

    private Integer stock;

    private String supplier;

    /** 低/中/高 */
    private String riskLevel;

    private String cover;

    /** 在库/已下架/待预检 */
    private String status;

    private Date createdAt;
}
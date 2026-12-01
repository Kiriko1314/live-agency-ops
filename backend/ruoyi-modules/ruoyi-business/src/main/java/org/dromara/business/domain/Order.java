package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 商单对象 t_order
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order")
public class Order extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商单ID
     */
    @TableId(value = "order_id")
    private Long orderId;

    /**
     * 商单编号
     */
    private String orderNo;

    /**
     * 客户ID(→t_client)
     */
    private Long clientId;

    /**
     * 商单品类
     */
    private String category;

    /**
     * 商单金额
     */
    private Long amount;

    /**
     * 成本(毛利=金额-成本)
     */
    private Long cost;

    /**
     * 期望档期起
     */
    private Date expectStart;

    /**
     * 评审状态(待评审/预检中/待排期/已驳回/已排期)
     */
    private String status;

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

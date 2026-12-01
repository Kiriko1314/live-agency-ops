package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 商品合规预检记录对象 t_goods_precheck
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_goods_precheck")
public class GoodsPrecheck extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预检记录ID
     */
    @TableId(value = "precheck_id")
    private Long precheckId;

    /**
     * 商单商品ID(→t_order_goods)
     */
    private Long goodsId;

    /**
     * 预检结果(通过/不通过)
     */
    private String result;

    /**
     * 不通过原因/禁排理由
     */
    private String blocker;

    /**
     * 预检人(→t_user)
     */
    private Long checkerId;

    /**
     * 预检时间
     */
    private Date checkedAt;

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

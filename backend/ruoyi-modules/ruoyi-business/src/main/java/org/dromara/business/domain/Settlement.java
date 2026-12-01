package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商单分账结算对象 t_settlement
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@Data
@TableName("t_settlement")
public class Settlement {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long anchorId;

    /** 应结金额 */
    private BigDecimal settleAmount;

    /** 平台费 */
    private BigDecimal platformFee;

    /** 主播分成 */
    private BigDecimal anchorShare;

    /** 执行成本 */
    private BigDecimal cost;

    /** 毛利 */
    private BigDecimal grossProfit;

    /** 待结算/已结算/逾期 */
    private String status;

    private Date dueDate;

    private Date settledAt;

    private Date createdAt;
}
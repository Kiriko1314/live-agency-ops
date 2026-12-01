package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 主播合同对象 t_contract
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_contract")
public class Contract extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 合同ID
     */
    @TableId(value = "contract_id")
    private Long contractId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 合同开始日期
     */
    private Date startDate;

    /**
     * 合同结束日期
     */
    private Date endDate;

    /**
     * 佣金比例(%)
     */
    private Long commissionRate;

    /**
     * 状态(生效中/已到期/已终止)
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

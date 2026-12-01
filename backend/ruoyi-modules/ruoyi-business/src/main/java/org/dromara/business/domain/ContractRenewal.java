package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 合同变更/续约记录对象 t_contract_renewal
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_contract_renewal")
public class ContractRenewal extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 变更记录ID
     */
    @TableId(value = "renewal_id")
    private Long renewalId;

    /**
     * 合同ID(→t_contract)
     */
    private Long contractId;

    /**
     * 变更类型(续约/变更/终止)
     */
    private String changeType;

    /**
     * 变更前佣金比例(%)
     */
    private Long beforeRate;

    /**
     * 变更后佣金比例(%)
     */
    private Long afterRate;

    /**
     * 生效日期
     */
    private Date effectiveDate;

    /**
     * 续约/变更后新到期日（change_type=续约 时必填，回写 t_contract.end_date 用；
     * 没有这一列，「登记续约」就没有任何东西可以写回合同，这条链就是断头路）
     */
    private Date newEndDate;

    /**
     * 操作人(→sys_user)
     */
    private Long operatorId;

    /**
     * 备注
     */
    private String remark;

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

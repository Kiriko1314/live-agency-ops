package org.dromara.business.domain.bo;

import org.dromara.business.domain.ContractRenewal;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 合同变更/续约记录业务对象 t_contract_renewal
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ContractRenewal.class, reverseConvertGenerate = false)
public class ContractRenewalBo extends BaseEntity {

    /**
     * 变更记录ID
     */
    @NotNull(message = "变更记录ID不能为空", groups = { EditGroup.class })
    private Long renewalId;

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long contractId;

    /**
     * 变更类型
     */
    @NotBlank(message = "变更类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String changeType;

    /**
     * 变更前比例(%)
     */
    private Long beforeRate;

    /**
     * 变更后比例(%)
     */
    private Long afterRate;

    /**
     * 生效日期
     */
    @NotNull(message = "生效日期不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date effectiveDate;

    /**
     * 续约/变更后新到期日（续约必填，用于回写合同到期日）
     */
    private Date newEndDate;

    /**
     * 操作人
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
     * 逻辑删除
     */
    private Long deleted;


}

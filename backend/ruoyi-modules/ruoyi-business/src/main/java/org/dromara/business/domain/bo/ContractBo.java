package org.dromara.business.domain.bo;

import org.dromara.business.domain.Contract;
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
 * 主播合同业务对象 t_contract
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Contract.class, reverseConvertGenerate = false)
public class ContractBo extends BaseEntity {

    /**
     * 合同ID
     */
    @NotNull(message = "合同ID不能为空", groups = { EditGroup.class })
    private Long contractId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 合同开始日期
     */
    @NotNull(message = "合同开始日期不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date startDate;

    /**
     * 合同结束日期
     */
    @NotNull(message = "合同结束日期不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date endDate;

    /**
     * 佣金比例(%)
     */
    @NotNull(message = "佣金比例(%)不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long commissionRate;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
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
     * 逻辑删除
     */
    private Long deleted;


}

package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.ContractRenewal;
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
 * 合同变更/续约记录视图对象 t_contract_renewal
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ContractRenewal.class)
public class ContractRenewalVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 变更记录ID
     */
    @ExcelProperty(value = "变更记录ID")
    private Long renewalId;

    /**
     * 合同ID(→t_contract)
     */
    @ExcelProperty(value = "合同ID(→t_contract)")
    private Long contractId;

    /**
     * 变更类型(续约/变更/终止)
     */
    @ExcelProperty(value = "变更类型(续约/变更/终止)")
    private String changeType;

    /**
     * 变更前佣金比例(%)
     */
    @ExcelProperty(value = "变更前佣金比例(%)")
    private Long beforeRate;

    /**
     * 变更后佣金比例(%)
     */
    @ExcelProperty(value = "变更后佣金比例(%)")
    private Long afterRate;

    /**
     * 生效日期
     */
    @ExcelProperty(value = "生效日期")
    private Date effectiveDate;

    /**
     * 续约/变更后新到期日（续约必填，用于回写合同到期日）
     */
    private Date newEndDate;

    /**
     * 操作人(→sys_user)
     */
    @ExcelProperty(value = "操作人(→sys_user)")
    private Long operatorId;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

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

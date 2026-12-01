package org.dromara.business.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.business.domain.vo.ContractRenewalVo;
import org.dromara.business.domain.bo.ContractRenewalBo;
import org.dromara.business.service.IContractRenewalService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 合同变更/续约记录
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/contractRenewal")
public class ContractRenewalController extends BaseController {

    private final IContractRenewalService contractRenewalService;

    /**
     * 查询合同变更/续约记录列表
     */
    @SaCheckPermission("business:contractRenewal:list")
    @GetMapping("/list")
    public TableDataInfo<ContractRenewalVo> list(ContractRenewalBo bo, PageQuery pageQuery) {
        return contractRenewalService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出合同变更/续约记录列表
     */
    @SaCheckPermission("business:contractRenewal:export")
    @Log(title = "合同变更/续约记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ContractRenewalBo bo, HttpServletResponse response) {
        List<ContractRenewalVo> list = contractRenewalService.queryList(bo);
        ExcelUtil.exportExcel(list, "合同变更/续约记录", ContractRenewalVo.class, response);
    }

    /**
     * 获取合同变更/续约记录详细信息
     *
     * @param renewalId 主键
     */
    @SaCheckPermission("business:contractRenewal:query")
    @GetMapping("/{renewalId}")
    public R<ContractRenewalVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long renewalId) {
        return R.ok(contractRenewalService.queryById(renewalId));
    }

    /**
     * 新增合同变更/续约记录
     */
    @SaCheckPermission("business:contractRenewal:add")
    @Log(title = "合同变更/续约记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ContractRenewalBo bo) {
        return toAjax(contractRenewalService.insertByBo(bo));
    }

    /**
     * 修改合同变更/续约记录
     */
    @SaCheckPermission("business:contractRenewal:edit")
    @Log(title = "合同变更/续约记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ContractRenewalBo bo) {
        return toAjax(contractRenewalService.updateByBo(bo));
    }

    /**
     * 删除合同变更/续约记录
     *
     * @param renewalIds 主键串
     */
    @SaCheckPermission("business:contractRenewal:remove")
    @Log(title = "合同变更/续约记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{renewalIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] renewalIds) {
        return toAjax(contractRenewalService.deleteWithValidByIds(List.of(renewalIds), true));
    }
}

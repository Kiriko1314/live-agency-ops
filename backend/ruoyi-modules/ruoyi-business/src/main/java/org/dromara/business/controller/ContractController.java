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
import org.dromara.business.domain.vo.ContractVo;
import org.dromara.business.domain.bo.ContractBo;
import org.dromara.business.service.IContractService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 主播合同
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/contract")
public class ContractController extends BaseController {

    private final IContractService contractService;

    /**
     * 查询主播合同列表
     */
    @SaCheckPermission("business:contract:list")
    @GetMapping("/list")
    public TableDataInfo<ContractVo> list(ContractBo bo, PageQuery pageQuery) {
        return contractService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出主播合同列表
     */
    @SaCheckPermission("business:contract:export")
    @Log(title = "主播合同", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ContractBo bo, HttpServletResponse response) {
        List<ContractVo> list = contractService.queryList(bo);
        ExcelUtil.exportExcel(list, "主播合同", ContractVo.class, response);
    }

    /**
     * 获取主播合同详细信息
     *
     * @param contractId 主键
     */
    @SaCheckPermission("business:contract:query")
    @GetMapping("/{contractId}")
    public R<ContractVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long contractId) {
        return R.ok(contractService.queryById(contractId));
    }

    /**
     * 新增主播合同
     */
    @SaCheckPermission("business:contract:add")
    @Log(title = "主播合同", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ContractBo bo) {
        return toAjax(contractService.insertByBo(bo));
    }

    /**
     * 修改主播合同
     */
    @SaCheckPermission("business:contract:edit")
    @Log(title = "主播合同", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ContractBo bo) {
        return toAjax(contractService.updateByBo(bo));
    }

    /**
     * 删除主播合同
     *
     * @param contractIds 主键串
     */
    @SaCheckPermission("business:contract:remove")
    @Log(title = "主播合同", businessType = BusinessType.DELETE)
    @DeleteMapping("/{contractIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] contractIds) {
        return toAjax(contractService.deleteWithValidByIds(List.of(contractIds), true));
    }
}

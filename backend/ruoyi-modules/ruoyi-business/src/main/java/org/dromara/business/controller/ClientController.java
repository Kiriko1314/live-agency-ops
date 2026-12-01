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
import org.dromara.business.domain.vo.ClientVo;
import org.dromara.business.domain.bo.ClientBo;
import org.dromara.business.service.IClientService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 客户/品牌方主数据
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/client")
public class ClientController extends BaseController {

    private final IClientService clientService;

    /**
     * 查询客户/品牌方主数据列表
     */
    @SaCheckPermission("business:client:list")
    @GetMapping("/list")
    public TableDataInfo<ClientVo> list(ClientBo bo, PageQuery pageQuery) {
        return clientService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出客户/品牌方主数据列表
     */
    @SaCheckPermission("business:client:export")
    @Log(title = "客户/品牌方主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ClientBo bo, HttpServletResponse response) {
        List<ClientVo> list = clientService.queryList(bo);
        ExcelUtil.exportExcel(list, "客户/品牌方主数据", ClientVo.class, response);
    }

    /**
     * 获取客户/品牌方主数据详细信息
     *
     * @param clientId 主键
     */
    @SaCheckPermission("business:client:query")
    @GetMapping("/{clientId}")
    public R<ClientVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long clientId) {
        return R.ok(clientService.queryById(clientId));
    }

    /**
     * 新增客户/品牌方主数据
     */
    @SaCheckPermission("business:client:add")
    @Log(title = "客户/品牌方主数据", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ClientBo bo) {
        return toAjax(clientService.insertByBo(bo));
    }

    /**
     * 修改客户/品牌方主数据
     */
    @SaCheckPermission("business:client:edit")
    @Log(title = "客户/品牌方主数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ClientBo bo) {
        return toAjax(clientService.updateByBo(bo));
    }

    /**
     * 删除客户/品牌方主数据
     *
     * @param clientIds 主键串
     */
    @SaCheckPermission("business:client:remove")
    @Log(title = "客户/品牌方主数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{clientIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] clientIds) {
        return toAjax(clientService.deleteWithValidByIds(List.of(clientIds), true));
    }
}

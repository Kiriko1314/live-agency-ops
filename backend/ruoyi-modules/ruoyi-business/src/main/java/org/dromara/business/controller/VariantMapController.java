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
import org.dromara.business.domain.vo.VariantMapVo;
import org.dromara.business.domain.bo.VariantMapBo;
import org.dromara.business.service.IVariantMapService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 变体映射
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/variantMap")
public class VariantMapController extends BaseController {

    private final IVariantMapService variantMapService;

    /**
     * 查询变体映射列表
     */
    @SaCheckPermission("business:variantMap:list")
    @GetMapping("/list")
    public TableDataInfo<VariantMapVo> list(VariantMapBo bo, PageQuery pageQuery) {
        return variantMapService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出变体映射列表
     */
    @SaCheckPermission("business:variantMap:export")
    @Log(title = "变体映射", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(VariantMapBo bo, HttpServletResponse response) {
        List<VariantMapVo> list = variantMapService.queryList(bo);
        ExcelUtil.exportExcel(list, "变体映射", VariantMapVo.class, response);
    }

    /**
     * 获取变体映射详细信息
     *
     * @param mapId 主键
     */
    @SaCheckPermission("business:variantMap:query")
    @GetMapping("/{mapId}")
    public R<VariantMapVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long mapId) {
        return R.ok(variantMapService.queryById(mapId));
    }

    /**
     * 新增变体映射
     */
    @SaCheckPermission("business:variantMap:add")
    @Log(title = "变体映射", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody VariantMapBo bo) {
        return toAjax(variantMapService.insertByBo(bo));
    }

    /**
     * 修改变体映射
     */
    @SaCheckPermission("business:variantMap:edit")
    @Log(title = "变体映射", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody VariantMapBo bo) {
        return toAjax(variantMapService.updateByBo(bo));
    }

    /**
     * 删除变体映射
     *
     * @param mapIds 主键串
     */
    @SaCheckPermission("business:variantMap:remove")
    @Log(title = "变体映射", businessType = BusinessType.DELETE)
    @DeleteMapping("/{mapIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] mapIds) {
        return toAjax(variantMapService.deleteWithValidByIds(List.of(mapIds), true));
    }
}

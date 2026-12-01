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
import org.dromara.business.domain.vo.RecheckMarkVo;
import org.dromara.business.domain.bo.RecheckMarkBo;
import org.dromara.business.service.IRecheckMarkService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 复核标注
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/recheckMark")
public class RecheckMarkController extends BaseController {

    private final IRecheckMarkService recheckMarkService;

    /**
     * 查询复核标注列表
     */
    @SaCheckPermission("business:recheckMark:list")
    @GetMapping("/list")
    public TableDataInfo<RecheckMarkVo> list(RecheckMarkBo bo, PageQuery pageQuery) {
        return recheckMarkService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出复核标注列表
     */
    @SaCheckPermission("business:recheckMark:export")
    @Log(title = "复核标注", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RecheckMarkBo bo, HttpServletResponse response) {
        List<RecheckMarkVo> list = recheckMarkService.queryList(bo);
        ExcelUtil.exportExcel(list, "复核标注", RecheckMarkVo.class, response);
    }

    /**
     * 获取复核标注详细信息
     *
     * @param markId 主键
     */
    @SaCheckPermission("business:recheckMark:query")
    @GetMapping("/{markId}")
    public R<RecheckMarkVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long markId) {
        return R.ok(recheckMarkService.queryById(markId));
    }

    /**
     * 新增复核标注
     */
    @SaCheckPermission("business:recheckMark:add")
    @Log(title = "复核标注", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RecheckMarkBo bo) {
        return toAjax(recheckMarkService.insertByBo(bo));
    }

    /**
     * 修改复核标注
     */
    @SaCheckPermission("business:recheckMark:edit")
    @Log(title = "复核标注", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RecheckMarkBo bo) {
        return toAjax(recheckMarkService.updateByBo(bo));
    }

    /**
     * 删除复核标注
     *
     * @param markIds 主键串
     */
    @SaCheckPermission("business:recheckMark:remove")
    @Log(title = "复核标注", businessType = BusinessType.DELETE)
    @DeleteMapping("/{markIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] markIds) {
        return toAjax(recheckMarkService.deleteWithValidByIds(List.of(markIds), true));
    }
}

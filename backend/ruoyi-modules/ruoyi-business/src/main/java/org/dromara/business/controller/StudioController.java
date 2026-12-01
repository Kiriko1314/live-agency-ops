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
import org.dromara.business.domain.vo.StudioVo;
import org.dromara.business.domain.bo.StudioBo;
import org.dromara.business.service.IStudioService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 直播场地
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/studio")
public class StudioController extends BaseController {

    private final IStudioService studioService;

    /**
     * 查询直播场地列表
     */
    @SaCheckPermission("business:studio:list")
    @GetMapping("/list")
    public TableDataInfo<StudioVo> list(StudioBo bo, PageQuery pageQuery) {
        return studioService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出直播场地列表
     */
    @SaCheckPermission("business:studio:export")
    @Log(title = "直播场地", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StudioBo bo, HttpServletResponse response) {
        List<StudioVo> list = studioService.queryList(bo);
        ExcelUtil.exportExcel(list, "直播场地", StudioVo.class, response);
    }

    /**
     * 获取直播场地详细信息
     *
     * @param studioId 主键
     */
    @SaCheckPermission("business:studio:query")
    @GetMapping("/{studioId}")
    public R<StudioVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long studioId) {
        return R.ok(studioService.queryById(studioId));
    }

    /**
     * 新增直播场地
     */
    @SaCheckPermission("business:studio:add")
    @Log(title = "直播场地", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StudioBo bo) {
        return toAjax(studioService.insertByBo(bo));
    }

    /**
     * 修改直播场地
     */
    @SaCheckPermission("business:studio:edit")
    @Log(title = "直播场地", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StudioBo bo) {
        return toAjax(studioService.updateByBo(bo));
    }

    /**
     * 删除直播场地
     *
     * @param studioIds 主键串
     */
    @SaCheckPermission("business:studio:remove")
    @Log(title = "直播场地", businessType = BusinessType.DELETE)
    @DeleteMapping("/{studioIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] studioIds) {
        return toAjax(studioService.deleteWithValidByIds(List.of(studioIds), true));
    }
}

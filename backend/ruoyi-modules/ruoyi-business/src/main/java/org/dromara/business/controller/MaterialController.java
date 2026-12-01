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
import org.dromara.business.domain.vo.MaterialVo;
import org.dromara.business.domain.bo.MaterialBo;
import org.dromara.business.service.IMaterialService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 内容素材
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/material")
public class MaterialController extends BaseController {

    private final IMaterialService materialService;

    /**
     * 查询内容素材列表
     */
    @SaCheckPermission("business:material:list")
    @GetMapping("/list")
    public TableDataInfo<MaterialVo> list(MaterialBo bo, PageQuery pageQuery) {
        return materialService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出内容素材列表
     */
    @SaCheckPermission("business:material:export")
    @Log(title = "内容素材", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(MaterialBo bo, HttpServletResponse response) {
        List<MaterialVo> list = materialService.queryList(bo);
        ExcelUtil.exportExcel(list, "内容素材", MaterialVo.class, response);
    }

    /**
     * 获取内容素材详细信息
     *
     * @param materialId 主键
     */
    @SaCheckPermission("business:material:query")
    @GetMapping("/{materialId}")
    public R<MaterialVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long materialId) {
        return R.ok(materialService.queryById(materialId));
    }

    /**
     * 新增内容素材
     */
    @SaCheckPermission("business:material:add")
    @Log(title = "内容素材", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody MaterialBo bo) {
        return toAjax(materialService.insertByBo(bo));
    }

    /**
     * 修改内容素材
     */
    @SaCheckPermission("business:material:edit")
    @Log(title = "内容素材", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody MaterialBo bo) {
        return toAjax(materialService.updateByBo(bo));
    }

    /**
     * 删除内容素材
     *
     * @param materialIds 主键串
     */
    @SaCheckPermission("business:material:remove")
    @Log(title = "内容素材", businessType = BusinessType.DELETE)
    @DeleteMapping("/{materialIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] materialIds) {
        return toAjax(materialService.deleteWithValidByIds(List.of(materialIds), true));
    }

    /**
     * 合规自检（operator 送审前）：扫描违禁/绝对化用语，返回自检结果
     */
    @SaCheckPermission("business:material:edit")
    @Log(title = "内容素材", businessType = BusinessType.UPDATE)
    @PostMapping("/selfCheck/{materialId}")
    public R<String> selfCheck(@NotNull(message = "主键不能为空")
                               @PathVariable Long materialId) {
        return R.ok("自检完成", materialService.selfCheck(materialId));
    }

    /**
     * 送审：置待复核并生成审查任务，流转至合规复核员
     */
    @SaCheckPermission("business:material:edit")
    @Log(title = "内容素材", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/submit/{materialId}")
    public R<Void> submit(@NotNull(message = "主键不能为空")
                          @PathVariable Long materialId) {
        return toAjax(materialService.submit(materialId));
    }

    /**
     * 最近一次驳回意见（素材归属人视角，运营作业台用，不跨复核任务域）
     */
    @SaCheckPermission("business:material:list")
    @GetMapping("/lastReject/{materialId}")
    public R<java.util.Map<String, Object>> lastReject(@NotNull(message = "主键不能为空")
                          @PathVariable Long materialId) {
        return R.ok(materialService.lastReject(materialId));
    }
}

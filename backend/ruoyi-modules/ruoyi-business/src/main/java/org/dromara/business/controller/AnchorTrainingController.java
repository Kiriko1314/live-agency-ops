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
import org.dromara.business.domain.vo.AnchorTrainingVo;
import org.dromara.business.domain.bo.AnchorTrainingBo;
import org.dromara.business.service.IAnchorTrainingService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 主播培训考核记录
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/anchorTraining")
public class AnchorTrainingController extends BaseController {

    private final IAnchorTrainingService anchorTrainingService;

    /**
     * 查询主播培训考核记录列表
     */
    @SaCheckPermission("business:anchorTraining:list")
    @GetMapping("/list")
    public TableDataInfo<AnchorTrainingVo> list(AnchorTrainingBo bo, PageQuery pageQuery) {
        return anchorTrainingService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出主播培训考核记录列表
     */
    @SaCheckPermission("business:anchorTraining:export")
    @Log(title = "主播培训考核记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AnchorTrainingBo bo, HttpServletResponse response) {
        List<AnchorTrainingVo> list = anchorTrainingService.queryList(bo);
        ExcelUtil.exportExcel(list, "主播培训考核记录", AnchorTrainingVo.class, response);
    }

    /**
     * 获取主播培训考核记录详细信息
     *
     * @param trainingId 主键
     */
    @SaCheckPermission("business:anchorTraining:query")
    @GetMapping("/{trainingId}")
    public R<AnchorTrainingVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long trainingId) {
        return R.ok(anchorTrainingService.queryById(trainingId));
    }

    /**
     * 新增主播培训考核记录
     */
    @SaCheckPermission("business:anchorTraining:add")
    @Log(title = "主播培训考核记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AnchorTrainingBo bo) {
        return toAjax(anchorTrainingService.insertByBo(bo));
    }

    /**
     * 修改主播培训考核记录
     */
    @SaCheckPermission("business:anchorTraining:edit")
    @Log(title = "主播培训考核记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AnchorTrainingBo bo) {
        return toAjax(anchorTrainingService.updateByBo(bo));
    }

    /**
     * 删除主播培训考核记录
     *
     * @param trainingIds 主键串
     */
    @SaCheckPermission("business:anchorTraining:remove")
    @Log(title = "主播培训考核记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{trainingIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] trainingIds) {
        return toAjax(anchorTrainingService.deleteWithValidByIds(List.of(trainingIds), true));
    }
}

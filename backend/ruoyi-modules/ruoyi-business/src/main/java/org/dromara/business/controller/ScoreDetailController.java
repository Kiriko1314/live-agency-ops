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
import org.dromara.business.domain.vo.ScoreDetailVo;
import org.dromara.business.domain.bo.ScoreDetailBo;
import org.dromara.business.service.IScoreDetailService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 画像评分明细(追加型)
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/scoreDetail")
public class ScoreDetailController extends BaseController {

    private final IScoreDetailService scoreDetailService;

    /**
     * 查询画像评分明细(追加型)列表
     */
    @SaCheckPermission("business:scoreDetail:list")
    @GetMapping("/list")
    public TableDataInfo<ScoreDetailVo> list(ScoreDetailBo bo, PageQuery pageQuery) {
        return scoreDetailService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出画像评分明细(追加型)列表
     */
    @SaCheckPermission("business:scoreDetail:export")
    @Log(title = "画像评分明细(追加型)", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ScoreDetailBo bo, HttpServletResponse response) {
        List<ScoreDetailVo> list = scoreDetailService.queryList(bo);
        ExcelUtil.exportExcel(list, "画像评分明细(追加型)", ScoreDetailVo.class, response);
    }

    /**
     * 获取画像评分明细(追加型)详细信息
     *
     * @param detailId 主键
     */
    @SaCheckPermission("business:scoreDetail:query")
    @GetMapping("/{detailId}")
    public R<ScoreDetailVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long detailId) {
        return R.ok(scoreDetailService.queryById(detailId));
    }

    /**
     * 新增画像评分明细(追加型)
     */
    @SaCheckPermission("business:scoreDetail:add")
    @Log(title = "画像评分明细(追加型)", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ScoreDetailBo bo) {
        return toAjax(scoreDetailService.insertByBo(bo));
    }

    /**
     * 修改画像评分明细(追加型)
     */
    @SaCheckPermission("business:scoreDetail:edit")
    @Log(title = "画像评分明细(追加型)", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ScoreDetailBo bo) {
        return toAjax(scoreDetailService.updateByBo(bo));
    }

    /**
     * 删除画像评分明细(追加型)
     *
     * @param detailIds 主键串
     */
    @SaCheckPermission("business:scoreDetail:remove")
    @Log(title = "画像评分明细(追加型)", businessType = BusinessType.DELETE)
    @DeleteMapping("/{detailIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] detailIds) {
        return toAjax(scoreDetailService.deleteWithValidByIds(List.of(detailIds), true));
    }
}

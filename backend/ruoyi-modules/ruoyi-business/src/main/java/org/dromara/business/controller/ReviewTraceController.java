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
import org.dromara.business.domain.vo.ReviewTraceVo;
import org.dromara.business.domain.bo.ReviewTraceBo;
import org.dromara.business.service.IReviewTraceService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 审查留痕(追加型)
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/reviewTrace")
public class ReviewTraceController extends BaseController {

    private final IReviewTraceService reviewTraceService;

    /**
     * 查询审查留痕(追加型)列表
     */
    @SaCheckPermission("business:reviewTrace:list")
    @GetMapping("/list")
    public TableDataInfo<ReviewTraceVo> list(ReviewTraceBo bo, PageQuery pageQuery) {
        return reviewTraceService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出审查留痕(追加型)列表
     */
    @SaCheckPermission("business:reviewTrace:export")
    @Log(title = "审查留痕(追加型)", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ReviewTraceBo bo, HttpServletResponse response) {
        List<ReviewTraceVo> list = reviewTraceService.queryList(bo);
        ExcelUtil.exportExcel(list, "审查留痕(追加型)", ReviewTraceVo.class, response);
    }

    /**
     * 获取审查留痕(追加型)详细信息
     *
     * @param traceId 主键
     */
    @SaCheckPermission("business:reviewTrace:query")
    @GetMapping("/{traceId}")
    public R<ReviewTraceVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long traceId) {
        return R.ok(reviewTraceService.queryById(traceId));
    }

    /**
     * 新增审查留痕(追加型)
     */
    @SaCheckPermission("business:reviewTrace:add")
    @Log(title = "审查留痕(追加型)", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ReviewTraceBo bo) {
        return toAjax(reviewTraceService.insertByBo(bo));
    }

    /**
     * 修改审查留痕(追加型)
     */
    @SaCheckPermission("business:reviewTrace:edit")
    @Log(title = "审查留痕(追加型)", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ReviewTraceBo bo) {
        return toAjax(reviewTraceService.updateByBo(bo));
    }

    /**
     * 删除审查留痕(追加型)
     *
     * @param traceIds 主键串
     */
    @SaCheckPermission("business:reviewTrace:remove")
    @Log(title = "审查留痕(追加型)", businessType = BusinessType.DELETE)
    @DeleteMapping("/{traceIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] traceIds) {
        return toAjax(reviewTraceService.deleteWithValidByIds(List.of(traceIds), true));
    }
}

package org.dromara.business.controller;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.business.domain.ReviewAction;
import org.dromara.business.domain.ReviewRound;
import org.dromara.business.domain.vo.ReviewTaskVo;
import org.dromara.business.domain.bo.ReviewSubmitBo;
import org.dromara.business.domain.bo.ReviewTaskBo;
import org.dromara.business.service.IReviewTaskService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 审查任务
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/reviewTask")
public class ReviewTaskController extends BaseController {

    private final IReviewTaskService reviewTaskService;

    /**
     * 查询审查任务列表
     */
    @SaCheckPermission("business:reviewTask:list")
    @GetMapping("/list")
    public TableDataInfo<ReviewTaskVo> list(ReviewTaskBo bo, PageQuery pageQuery) {
        return reviewTaskService.queryPageList(bo, pageQuery);
    }

    /**
     * 接单：锁定任务到当前复核员
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.UPDATE)
    @PostMapping("/claim/{taskId}")
    public R<ReviewTaskVo> claim(@NotNull(message = "主键不能为空") @PathVariable Long taskId) {
        return R.ok(reviewTaskService.claim(taskId));
    }

    /**
     * 暂存整改稿/附件/人工判定，不改变任务状态
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/draft")
    public R<Map<String, Object>> draft(@RequestBody ReviewSubmitBo bo) {
        return R.ok(reviewTaskService.saveDraft(bo));
    }

    /**
     * 提交复核结论：通过归档 / 驳回整改
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/submit")
    public R<Map<String, Object>> submit(@RequestBody ReviewSubmitBo bo) {
        return R.ok(reviewTaskService.submitReview(bo));
    }

    /**
     * 提交整改稿复审：整稿重跑完整五路，形成新一轮
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/revise")
    public R<Map<String, Object>> revise(@RequestBody ReviewSubmitBo bo) {
        return R.ok(reviewTaskService.revise(bo));
    }

    /**
     * 审查轮次列表：R1 原稿 / R2 整改稿 ...
     */
    @SaCheckPermission("business:reviewTask:query")
    @GetMapping("/rounds/{taskId}")
    public R<List<ReviewRound>> rounds(@NotNull(message = "主键不能为空") @PathVariable Long taskId) {
        return R.ok(reviewTaskService.rounds(taskId));
    }

    /**
     * 复核动作时间线
     */
    @SaCheckPermission("business:reviewTask:query")
    @GetMapping("/actions/{taskId}")
    public R<List<ReviewAction>> actions(@NotNull(message = "主键不能为空") @PathVariable Long taskId) {
        return R.ok(reviewTaskService.actions(taskId));
    }

    /**
     * 上传整改附件（本地存储，断网可用）
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.INSERT)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Map<String, Object>> upload(@RequestPart("file") MultipartFile file) {
        return R.ok(reviewTaskService.upload(file));
    }

    /**
     * 导出审查任务列表
     */
    @SaCheckPermission("business:reviewTask:export")
    @Log(title = "审查任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ReviewTaskBo bo, HttpServletResponse response) {
        List<ReviewTaskVo> list = reviewTaskService.queryList(bo);
        ExcelUtil.exportExcel(list, "审查任务", ReviewTaskVo.class, response);
    }

    /**
     * 获取审查任务详细信息
     *
     * @param taskId 主键
     */
    @SaCheckPermission("business:reviewTask:query")
    @GetMapping("/{taskId}")
    public R<ReviewTaskVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long taskId) {
        return R.ok(reviewTaskService.queryById(taskId));
    }

    /**
     * 新增审查任务
     */
    @SaCheckPermission("business:reviewTask:add")
    @Log(title = "审查任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ReviewTaskBo bo) {
        return toAjax(reviewTaskService.insertByBo(bo));
    }

    /**
     * 修改审查任务
     */
    @SaCheckPermission("business:reviewTask:edit")
    @Log(title = "审查任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ReviewTaskBo bo) {
        return toAjax(reviewTaskService.updateByBo(bo));
    }

    /**
     * 删除审查任务
     *
     * @param taskIds 主键串
     */
    @SaCheckPermission("business:reviewTask:remove")
    @Log(title = "审查任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] taskIds) {
        return toAjax(reviewTaskService.deleteWithValidByIds(List.of(taskIds), true));
    }
}

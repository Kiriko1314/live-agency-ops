package org.dromara.business.review.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.business.review.engine.ReviewEngine;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 审查引擎接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/engine")
public class ReviewEngineController extends BaseController {

    private final ReviewEngine reviewEngine;

    /**
     * 对指定审查任务执行五路算法审查
     */
    @SaCheckPermission("business:reviewTask:edit")
    @PostMapping("/review/{taskId}")
    public R<ReviewEngine.EngineResult> review(@PathVariable Long taskId) {
        return R.ok(reviewEngine.execute(taskId));
    }

    /**
     * 按素材直接审查：无任务时自动建任务
     */
    @SaCheckPermission("business:reviewTask:edit")
    @PostMapping("/reviewMaterial/{materialId}")
    public R<ReviewEngine.EngineResult> reviewMaterial(@PathVariable Long materialId) {
        return R.ok(reviewEngine.executeMaterial(materialId));
    }

    /**
     * 直审文本：粘贴文案一键审查（内部建素材+任务）
     */
    @SaCheckPermission("business:reviewTask:edit")
    @PostMapping("/reviewText")
    public R<ReviewEngine.EngineResult> reviewText(@RequestBody Map<String, Object> body) {
        String content = String.valueOf(body.get("content"));
        Long ownerId = body.get("ownerId") != null ? Long.valueOf(String.valueOf(body.get("ownerId"))) : LoginHelper.getUserId();
        return R.ok(reviewEngine.executeText(content, ownerId));
    }

    /**
     * 整改建议复审预览：跑同一套引擎，但不写素材/任务/违规/留痕
     */
    @PostMapping("/preview")
    public R<ReviewEngine.EngineResult> preview(@RequestBody Map<String, Object> body) {
        String content = String.valueOf(body.get("content"));
        Long ownerId = body.get("ownerId") != null ? Long.valueOf(String.valueOf(body.get("ownerId"))) : LoginHelper.getUserId();
        Long materialId = body.get("materialId") != null ? Long.valueOf(String.valueOf(body.get("materialId"))) : null;
        return R.ok(reviewEngine.previewText(content, ownerId, materialId));
    }

    /**
     * 变体试炼：输入任意写法，返回归一化结果与命中的变体映射
     */
    @SaCheckPermission("business:reviewTask:edit")
    @PostMapping("/restore")
    public R<Map<String, Object>> restore(@RequestBody Map<String, Object> body) {
        return R.ok(reviewEngine.restore(String.valueOf(body.getOrDefault("content", ""))));
    }
}

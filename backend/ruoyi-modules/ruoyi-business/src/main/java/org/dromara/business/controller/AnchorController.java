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
import org.dromara.business.domain.vo.AnchorVo;
import org.dromara.business.domain.bo.AnchorBo;
import org.dromara.business.service.IAnchorService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 主播档案
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/anchor")
public class AnchorController extends BaseController {

    private final IAnchorService anchorService;

    /**
     * 查询主播档案列表
     */
    @SaCheckPermission("business:anchor:list")
    @GetMapping("/list")
    public TableDataInfo<AnchorVo> list(AnchorBo bo, PageQuery pageQuery) {
        return anchorService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出主播档案列表
     */
    @SaCheckPermission("business:anchor:export")
    @Log(title = "主播档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AnchorBo bo, HttpServletResponse response) {
        List<AnchorVo> list = anchorService.queryList(bo);
        ExcelUtil.exportExcel(list, "主播档案", AnchorVo.class, response);
    }

    /**
     * 获取主播档案详细信息
     *
     * @param anchorId 主键
     */
    @SaCheckPermission("business:anchor:query")
    @GetMapping("/{anchorId}")
    public R<AnchorVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long anchorId) {
        return R.ok(anchorService.queryById(anchorId));
    }

    /**
     * 新增主播档案
     */
    @SaCheckPermission("business:anchor:add")
    @Log(title = "主播档案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AnchorBo bo) {
        return toAjax(anchorService.insertByBo(bo));
    }

    /**
     * 修改主播档案
     */
    @SaCheckPermission("business:anchor:edit")
    @Log(title = "主播档案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AnchorBo bo) {
        return toAjax(anchorService.updateByBo(bo));
    }

    /**
     * 删除主播档案
     *
     * @param anchorIds 主键串
     */
    @SaCheckPermission("business:anchor:remove")
    @Log(title = "主播档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{anchorIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] anchorIds) {
        return toAjax(anchorService.deleteWithValidByIds(List.of(anchorIds), true));
    }

    /**
     * 人工调整主播合规分（写入评分明细留痕）
     *
     * @param anchorId 主播ID
     * @param body     delta 调整分差、reason 调整原因
     */
    @SaCheckPermission("business:anchor:edit")
    @Log(title = "主播合规分调整", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/{anchorId}/adjustScore")
    public R<Long> adjustScore(@NotNull(message = "主播ID不能为空") @PathVariable Long anchorId,
                               @RequestBody java.util.Map<String, Object> body) {
        long delta = body.get("delta") == null ? 0 : Long.parseLong(String.valueOf(body.get("delta")));
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        return R.ok(anchorService.adjustScore(anchorId, delta, reason));
    }
}

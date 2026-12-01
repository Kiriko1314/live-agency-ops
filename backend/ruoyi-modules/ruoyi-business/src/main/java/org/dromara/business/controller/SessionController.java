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
import org.dromara.business.domain.vo.SessionVo;
import org.dromara.business.domain.bo.SessionBo;
import org.dromara.business.service.ISessionService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 直播场次档案
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/session")
public class SessionController extends BaseController {

    private final ISessionService sessionService;

    /**
     * 查询直播场次档案列表
     */
    @SaCheckPermission("business:session:list")
    @GetMapping("/list")
    public TableDataInfo<SessionVo> list(SessionBo bo, PageQuery pageQuery) {
        return sessionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出直播场次档案列表
     */
    @SaCheckPermission("business:session:export")
    @Log(title = "直播场次档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(SessionBo bo, HttpServletResponse response) {
        List<SessionVo> list = sessionService.queryList(bo);
        ExcelUtil.exportExcel(list, "直播场次档案", SessionVo.class, response);
    }

    /**
     * 获取直播场次档案详细信息
     *
     * @param sessionId 主键
     */
    @SaCheckPermission("business:session:query")
    @GetMapping("/{sessionId}")
    public R<SessionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long sessionId) {
        return R.ok(sessionService.queryById(sessionId));
    }

    /**
     * 新增直播场次档案
     */
    @SaCheckPermission("business:session:add")
    @Log(title = "直播场次档案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody SessionBo bo) {
        return toAjax(sessionService.insertByBo(bo));
    }

    /**
     * 修改直播场次档案
     */
    @SaCheckPermission("business:session:edit")
    @Log(title = "直播场次档案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody SessionBo bo) {
        return toAjax(sessionService.updateByBo(bo));
    }

    /**
     * 删除直播场次档案
     *
     * @param sessionIds 主键串
     */
    @SaCheckPermission("business:session:remove")
    @Log(title = "直播场次档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{sessionIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] sessionIds) {
        return toAjax(sessionService.deleteWithValidByIds(List.of(sessionIds), true));
    }
}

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
import org.dromara.business.domain.vo.LawClauseVo;
import org.dromara.business.domain.bo.LawClauseBo;
import org.dromara.business.service.ILawClauseService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 法规条款库
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/lawClause")
public class LawClauseController extends BaseController {

    private final ILawClauseService lawClauseService;

    /**
     * 查询法规条款库列表
     */
    @SaCheckPermission("business:lawClause:list")
    @GetMapping("/list")
    public TableDataInfo<LawClauseVo> list(LawClauseBo bo, PageQuery pageQuery) {
        return lawClauseService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出法规条款库列表
     */
    @SaCheckPermission("business:lawClause:export")
    @Log(title = "法规条款库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(LawClauseBo bo, HttpServletResponse response) {
        List<LawClauseVo> list = lawClauseService.queryList(bo);
        ExcelUtil.exportExcel(list, "法规条款库", LawClauseVo.class, response);
    }

    /**
     * 获取法规条款库详细信息
     *
     * @param clauseId 主键
     */
    @SaCheckPermission("business:lawClause:query")
    @GetMapping("/{clauseId}")
    public R<LawClauseVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long clauseId) {
        return R.ok(lawClauseService.queryById(clauseId));
    }

    /**
     * 新增法规条款库
     */
    @SaCheckPermission("business:lawClause:add")
    @Log(title = "法规条款库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody LawClauseBo bo) {
        return toAjax(lawClauseService.insertByBo(bo));
    }

    /**
     * 修改法规条款库
     */
    @SaCheckPermission("business:lawClause:edit")
    @Log(title = "法规条款库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody LawClauseBo bo) {
        return toAjax(lawClauseService.updateByBo(bo));
    }

    /**
     * 删除法规条款库
     *
     * @param clauseIds 主键串
     */
    @SaCheckPermission("business:lawClause:remove")
    @Log(title = "法规条款库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{clauseIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] clauseIds) {
        return toAjax(lawClauseService.deleteWithValidByIds(List.of(clauseIds), true));
    }
}

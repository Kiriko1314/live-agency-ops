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
import org.dromara.business.domain.vo.LawCaseVo;
import org.dromara.business.domain.bo.LawCaseBo;
import org.dromara.business.service.ILawCaseService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 处罚案例库
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/lawCase")
public class LawCaseController extends BaseController {

    private final ILawCaseService lawCaseService;

    /**
     * 查询处罚案例库列表
     */
    @SaCheckPermission("business:lawCase:list")
    @GetMapping("/list")
    public TableDataInfo<LawCaseVo> list(LawCaseBo bo, PageQuery pageQuery) {
        return lawCaseService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出处罚案例库列表
     */
    @SaCheckPermission("business:lawCase:export")
    @Log(title = "处罚案例库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(LawCaseBo bo, HttpServletResponse response) {
        List<LawCaseVo> list = lawCaseService.queryList(bo);
        ExcelUtil.exportExcel(list, "处罚案例库", LawCaseVo.class, response);
    }

    /**
     * 获取处罚案例库详细信息
     *
     * @param caseId 主键
     */
    @SaCheckPermission("business:lawCase:query")
    @GetMapping("/{caseId}")
    public R<LawCaseVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long caseId) {
        return R.ok(lawCaseService.queryById(caseId));
    }

    /**
     * 新增处罚案例库
     */
    @SaCheckPermission("business:lawCase:add")
    @Log(title = "处罚案例库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody LawCaseBo bo) {
        return toAjax(lawCaseService.insertByBo(bo));
    }

    /**
     * 修改处罚案例库
     */
    @SaCheckPermission("business:lawCase:edit")
    @Log(title = "处罚案例库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody LawCaseBo bo) {
        return toAjax(lawCaseService.updateByBo(bo));
    }

    /**
     * 删除处罚案例库
     *
     * @param caseIds 主键串
     */
    @SaCheckPermission("business:lawCase:remove")
    @Log(title = "处罚案例库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{caseIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] caseIds) {
        return toAjax(lawCaseService.deleteWithValidByIds(List.of(caseIds), true));
    }
}

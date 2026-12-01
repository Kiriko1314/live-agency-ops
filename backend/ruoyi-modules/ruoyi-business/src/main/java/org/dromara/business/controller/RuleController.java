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
import org.dromara.business.domain.vo.RuleVo;
import org.dromara.business.domain.bo.RuleBo;
import org.dromara.business.domain.Rule;
import org.dromara.business.domain.ReviewTrace;
import org.dromara.business.mapper.RuleMapper;
import org.dromara.business.mapper.ReviewTraceMapper;
import org.dromara.business.service.IRuleService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

import java.util.Date;

/**
 * 规则
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/rule")
public class RuleController extends BaseController {

    private final IRuleService ruleService;
    private final RuleMapper ruleMapper;
    private final ReviewTraceMapper reviewTraceMapper;

    /**
     * 查询规则列表
     */
    @SaCheckPermission("business:rule:list")
    @GetMapping("/list")
    public TableDataInfo<RuleVo> list(RuleBo bo, PageQuery pageQuery) {
        return ruleService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出规则列表
     */
    @SaCheckPermission("business:rule:export")
    @Log(title = "规则", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RuleBo bo, HttpServletResponse response) {
        List<RuleVo> list = ruleService.queryList(bo);
        ExcelUtil.exportExcel(list, "规则", RuleVo.class, response);
    }

    /**
     * 获取规则详细信息
     *
     * @param ruleId 主键
     */
    @SaCheckPermission("business:rule:query")
    @GetMapping("/{ruleId}")
    public R<RuleVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long ruleId) {
        return R.ok(ruleService.queryById(ruleId));
    }

    /**
     * 新增规则
     */
    @SaCheckPermission("business:rule:add")
    @Log(title = "规则", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RuleBo bo) {
        return toAjax(ruleService.insertByBo(bo));
    }

    /**
     * 修改规则
     */
    @SaCheckPermission("business:rule:edit")
    @Log(title = "规则", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RuleBo bo) {
        return toAjax(ruleService.updateByBo(bo));
    }

    /**
     * 删除规则
     *
     * @param ruleIds 主键串
     */
    @SaCheckPermission("business:rule:remove")
    @Log(title = "规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ruleIds) {
        return toAjax(ruleService.deleteWithValidByIds(List.of(ruleIds), true));
    }

    /**
     * 发布规则（版本治理）：pub_status=published + 启用，留痕
     */
    @SaCheckPermission("business:rule:edit")
    @Log(title = "规则", businessType = BusinessType.UPDATE)
    @PostMapping("/publish/{ruleId}")
    public R<Void> publish(@NotNull(message = "主键不能为空") @PathVariable Long ruleId) {
        Rule r = new Rule();
        r.setRuleId(ruleId);
        r.setPubStatus("published");
        r.setEnabled(1L);
        boolean ok = ruleMapper.updateById(r) > 0;
        trace("规则发布", "ruleId=" + ruleId, "pub_status=published");
        return toAjax(ok);
    }

    /**
     * 停用规则（版本治理）：pub_status=retired + 停用，留痕
     */
    @SaCheckPermission("business:rule:edit")
    @Log(title = "规则", businessType = BusinessType.UPDATE)
    @PostMapping("/retire/{ruleId}")
    public R<Void> retire(@NotNull(message = "主键不能为空") @PathVariable Long ruleId) {
        Rule r = new Rule();
        r.setRuleId(ruleId);
        r.setPubStatus("retired");
        r.setEnabled(0L);
        boolean ok = ruleMapper.updateById(r) > 0;
        trace("规则停用", "ruleId=" + ruleId, "pub_status=retired");
        return toAjax(ok);
    }

    private void trace(String step, String in, String out) {
        ReviewTrace t = new ReviewTrace();
        t.setStep(step);
        t.setInputDigest(in);
        t.setOutputDigest(out);
        t.setElapsedMs(0L);
        t.setCreatedAt(new Date());
        reviewTraceMapper.insert(t);
    }
}

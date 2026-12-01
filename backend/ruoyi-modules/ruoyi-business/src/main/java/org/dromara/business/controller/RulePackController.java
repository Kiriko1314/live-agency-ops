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
import org.dromara.business.domain.vo.RulePackVo;
import org.dromara.business.domain.bo.RulePackBo;
import org.dromara.business.domain.RulePack;
import org.dromara.business.domain.ReviewTrace;
import org.dromara.business.mapper.RulePackMapper;
import org.dromara.business.mapper.ReviewTraceMapper;
import org.dromara.business.service.IRulePackService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

import java.util.Date;

/**
 * 规则包
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/rulePack")
public class RulePackController extends BaseController {

    private final IRulePackService rulePackService;
    private final RulePackMapper rulePackMapper;
    private final ReviewTraceMapper reviewTraceMapper;

    /**
     * 发布规则包（版本治理）：pub_status=published + 启用，留痕
     */
    @SaCheckPermission("business:rulePack:edit")
    @Log(title = "规则包", businessType = BusinessType.UPDATE)
    @PostMapping("/publish/{packId}")
    public R<Void> publish(@NotNull(message = "主键不能为空") @PathVariable Long packId) {
        RulePack p = new RulePack();
        p.setPackId(packId);
        p.setPubStatus("published");
        p.setEnabled(1L);
        boolean ok = rulePackMapper.updateById(p) > 0;
        trace("规则包发布", "packId=" + packId, "pub_status=published");
        return toAjax(ok);
    }

    /**
     * 停用规则包（版本治理）：pub_status=retired + 停用，留痕
     */
    @SaCheckPermission("business:rulePack:edit")
    @Log(title = "规则包", businessType = BusinessType.UPDATE)
    @PostMapping("/retire/{packId}")
    public R<Void> retire(@NotNull(message = "主键不能为空") @PathVariable Long packId) {
        RulePack p = new RulePack();
        p.setPackId(packId);
        p.setPubStatus("retired");
        p.setEnabled(0L);
        boolean ok = rulePackMapper.updateById(p) > 0;
        trace("规则包停用", "packId=" + packId, "pub_status=retired");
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

    /**
     * 查询规则包列表
     */
    @SaCheckPermission("business:rulePack:list")
    @GetMapping("/list")
    public TableDataInfo<RulePackVo> list(RulePackBo bo, PageQuery pageQuery) {
        return rulePackService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出规则包列表
     */
    @SaCheckPermission("business:rulePack:export")
    @Log(title = "规则包", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RulePackBo bo, HttpServletResponse response) {
        List<RulePackVo> list = rulePackService.queryList(bo);
        ExcelUtil.exportExcel(list, "规则包", RulePackVo.class, response);
    }

    /**
     * 获取规则包详细信息
     *
     * @param packId 主键
     */
    @SaCheckPermission("business:rulePack:query")
    @GetMapping("/{packId}")
    public R<RulePackVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long packId) {
        return R.ok(rulePackService.queryById(packId));
    }

    /**
     * 新增规则包
     */
    @SaCheckPermission("business:rulePack:add")
    @Log(title = "规则包", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RulePackBo bo) {
        return toAjax(rulePackService.insertByBo(bo));
    }

    /**
     * 修改规则包
     */
    @SaCheckPermission("business:rulePack:edit")
    @Log(title = "规则包", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RulePackBo bo) {
        return toAjax(rulePackService.updateByBo(bo));
    }

    /**
     * 删除规则包
     *
     * @param packIds 主键串
     */
    @SaCheckPermission("business:rulePack:remove")
    @Log(title = "规则包", businessType = BusinessType.DELETE)
    @DeleteMapping("/{packIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] packIds) {
        return toAjax(rulePackService.deleteWithValidByIds(List.of(packIds), true));
    }
}

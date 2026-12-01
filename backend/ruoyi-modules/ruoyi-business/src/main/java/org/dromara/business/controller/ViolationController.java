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
import org.dromara.business.domain.vo.ViolationVo;
import org.dromara.business.domain.bo.ViolationBo;
import org.dromara.business.service.IViolationService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 违规项
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/violation")
public class ViolationController extends BaseController {

    private final IViolationService violationService;

    /**
     * 查询违规项列表
     */
    @SaCheckPermission("business:violation:list")
    @GetMapping("/list")
    public TableDataInfo<ViolationVo> list(ViolationBo bo, PageQuery pageQuery) {
        return violationService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出违规项列表
     */
    @SaCheckPermission("business:violation:export")
    @Log(title = "违规项", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ViolationBo bo, HttpServletResponse response) {
        List<ViolationVo> list = violationService.queryList(bo);
        ExcelUtil.exportExcel(list, "违规项", ViolationVo.class, response);
    }

    /**
     * 获取违规项详细信息
     *
     * @param violationId 主键
     */
    @SaCheckPermission("business:violation:query")
    @GetMapping("/{violationId}")
    public R<ViolationVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long violationId) {
        return R.ok(violationService.queryById(violationId));
    }

    /**
     * 新增违规项
     * <p>
     * 刻意不开放手工写：违规项是引擎命中 + 复核裁决的产物（ReviewTaskServiceImpl 落库），
     * 前端三处调用全部只用 /list，没有任何页面调用增删改。
     * 留着裸写口子会让合规画像的「复核推翻维度」（按 human_result='确认' 计数）可被手填压低，
     * 且一键自检的画像口径不变量抓不到这种污染。2026-11-26 自检结论。
     */
    @SaCheckPermission("business:violation:add")
    @Log(title = "违规项", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ViolationBo bo) {
        return R.fail("违规项由审查引擎命中与复核裁决自动生成，不支持手工新增");
    }

    /**
     * 修改违规项（人工判定请走审查工作台的复核处置台，那里会同时留 t_review_action 痕迹）
     */
    @SaCheckPermission("business:violation:edit")
    @Log(title = "违规项", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ViolationBo bo) {
        return R.fail("违规项的人工判定请在审查工作台复核，直接改库不会留下复核痕迹");
    }

    /**
     * 删除违规项
     *
     * @param violationIds 主键串
     */
    @SaCheckPermission("business:violation:remove")
    @Log(title = "违规项", businessType = BusinessType.DELETE)
    @DeleteMapping("/{violationIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] violationIds) {
        return R.fail("违规记录是审查证据链的一环，不允许手工删除");
    }
}

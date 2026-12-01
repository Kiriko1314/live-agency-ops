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
import org.dromara.business.domain.vo.AnchorCertVo;
import org.dromara.business.domain.bo.AnchorCertBo;
import org.dromara.business.service.IAnchorCertService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 主播资质证照
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/anchorCert")
public class AnchorCertController extends BaseController {

    private final IAnchorCertService anchorCertService;

    /**
     * 查询主播资质证照列表
     */
    @SaCheckPermission("business:anchorCert:list")
    @GetMapping("/list")
    public TableDataInfo<AnchorCertVo> list(AnchorCertBo bo, PageQuery pageQuery) {
        return anchorCertService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出主播资质证照列表
     */
    @SaCheckPermission("business:anchorCert:export")
    @Log(title = "主播资质证照", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AnchorCertBo bo, HttpServletResponse response) {
        List<AnchorCertVo> list = anchorCertService.queryList(bo);
        ExcelUtil.exportExcel(list, "主播资质证照", AnchorCertVo.class, response);
    }

    /**
     * 获取主播资质证照详细信息
     *
     * @param certId 主键
     */
    @SaCheckPermission("business:anchorCert:query")
    @GetMapping("/{certId}")
    public R<AnchorCertVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long certId) {
        return R.ok(anchorCertService.queryById(certId));
    }

    /**
     * 新增主播资质证照
     */
    @SaCheckPermission("business:anchorCert:add")
    @Log(title = "主播资质证照", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AnchorCertBo bo) {
        return toAjax(anchorCertService.insertByBo(bo));
    }

    /**
     * 修改主播资质证照
     */
    @SaCheckPermission("business:anchorCert:edit")
    @Log(title = "主播资质证照", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AnchorCertBo bo) {
        return toAjax(anchorCertService.updateByBo(bo));
    }

    /**
     * 删除主播资质证照
     *
     * @param certIds 主键串
     */
    @SaCheckPermission("business:anchorCert:remove")
    @Log(title = "主播资质证照", businessType = BusinessType.DELETE)
    @DeleteMapping("/{certIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] certIds) {
        return toAjax(anchorCertService.deleteWithValidByIds(List.of(certIds), true));
    }
}

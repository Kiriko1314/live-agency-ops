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
import org.dromara.business.domain.vo.ProfileVo;
import org.dromara.business.domain.bo.ProfileBo;
import org.dromara.business.service.IProfileService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 主播合规画像(派生,由t_score_detail汇总)
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/profile")
public class ProfileController extends BaseController {

    private final IProfileService profileService;

    /**
     * 查询主播合规画像(派生,由t_score_detail汇总)列表
     */
    @SaCheckPermission("business:profile:list")
    @GetMapping("/list")
    public TableDataInfo<ProfileVo> list(ProfileBo bo, PageQuery pageQuery) {
        return profileService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出主播合规画像(派生,由t_score_detail汇总)列表
     */
    @SaCheckPermission("business:profile:export")
    @Log(title = "主播合规画像(派生,由t_score_detail汇总)", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ProfileBo bo, HttpServletResponse response) {
        List<ProfileVo> list = profileService.queryList(bo);
        ExcelUtil.exportExcel(list, "主播合规画像(派生,由t_score_detail汇总)", ProfileVo.class, response);
    }

    /**
     * 获取主播合规画像(派生,由t_score_detail汇总)详细信息
     *
     * @param anchorId 主键
     */
    @SaCheckPermission("business:profile:query")
    @GetMapping("/{anchorId}")
    public R<ProfileVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long anchorId) {
        return R.ok(profileService.queryById(anchorId));
    }

    /**
     * 新增主播合规画像(派生,由t_score_detail汇总)
     */
    @SaCheckPermission("business:profile:add")
    @Log(title = "主播合规画像(派生,由t_score_detail汇总)", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ProfileBo bo) {
        return toAjax(profileService.insertByBo(bo));
    }

    /**
     * 修改主播合规画像(派生,由t_score_detail汇总)
     */
    @SaCheckPermission("business:profile:edit")
    @Log(title = "主播合规画像(派生,由t_score_detail汇总)", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ProfileBo bo) {
        return toAjax(profileService.updateByBo(bo));
    }

    /**
     * 删除主播合规画像(派生,由t_score_detail汇总)
     *
     * @param anchorIds 主键串
     */
    @SaCheckPermission("business:profile:remove")
    @Log(title = "主播合规画像(派生,由t_score_detail汇总)", businessType = BusinessType.DELETE)
    @DeleteMapping("/{anchorIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] anchorIds) {
        return toAjax(profileService.deleteWithValidByIds(List.of(anchorIds), true));
    }
}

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
import org.dromara.business.domain.vo.GoodsPrecheckVo;
import org.dromara.business.domain.bo.GoodsPrecheckBo;
import org.dromara.business.service.IGoodsPrecheckService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 商品合规预检记录
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/goodsPrecheck")
public class GoodsPrecheckController extends BaseController {

    private final IGoodsPrecheckService goodsPrecheckService;

    /**
     * 查询商品合规预检记录列表
     */
    @SaCheckPermission("business:goodsPrecheck:list")
    @GetMapping("/list")
    public TableDataInfo<GoodsPrecheckVo> list(GoodsPrecheckBo bo, PageQuery pageQuery) {
        return goodsPrecheckService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出商品合规预检记录列表
     */
    @SaCheckPermission("business:goodsPrecheck:export")
    @Log(title = "商品合规预检记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(GoodsPrecheckBo bo, HttpServletResponse response) {
        List<GoodsPrecheckVo> list = goodsPrecheckService.queryList(bo);
        ExcelUtil.exportExcel(list, "商品合规预检记录", GoodsPrecheckVo.class, response);
    }

    /**
     * 获取商品合规预检记录详细信息
     *
     * @param precheckId 主键
     */
    @SaCheckPermission("business:goodsPrecheck:query")
    @GetMapping("/{precheckId}")
    public R<GoodsPrecheckVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long precheckId) {
        return R.ok(goodsPrecheckService.queryById(precheckId));
    }

    /**
     * 新增商品合规预检记录
     */
    @SaCheckPermission("business:goodsPrecheck:add")
    @Log(title = "商品合规预检记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GoodsPrecheckBo bo) {
        return toAjax(goodsPrecheckService.insertByBo(bo));
    }

    /**
     * 修改商品合规预检记录
     */
    @SaCheckPermission("business:goodsPrecheck:edit")
    @Log(title = "商品合规预检记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GoodsPrecheckBo bo) {
        return toAjax(goodsPrecheckService.updateByBo(bo));
    }

    /**
     * 删除商品合规预检记录
     *
     * @param precheckIds 主键串
     */
    @SaCheckPermission("business:goodsPrecheck:remove")
    @Log(title = "商品合规预检记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{precheckIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] precheckIds) {
        return toAjax(goodsPrecheckService.deleteWithValidByIds(List.of(precheckIds), true));
    }
}

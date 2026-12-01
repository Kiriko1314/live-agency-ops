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
import org.dromara.business.domain.vo.OrderGoodsVo;
import org.dromara.business.domain.bo.OrderGoodsBo;
import org.dromara.business.service.IOrderGoodsService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 商单商品
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/orderGoods")
public class OrderGoodsController extends BaseController {

    private final IOrderGoodsService orderGoodsService;

    /**
     * 查询商单商品列表
     */
    @SaCheckPermission("business:orderGoods:list")
    @GetMapping("/list")
    public TableDataInfo<OrderGoodsVo> list(OrderGoodsBo bo, PageQuery pageQuery) {
        return orderGoodsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出商单商品列表
     */
    @SaCheckPermission("business:orderGoods:export")
    @Log(title = "商单商品", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(OrderGoodsBo bo, HttpServletResponse response) {
        List<OrderGoodsVo> list = orderGoodsService.queryList(bo);
        ExcelUtil.exportExcel(list, "商单商品", OrderGoodsVo.class, response);
    }

    /**
     * 获取商单商品详细信息
     *
     * @param goodsId 主键
     */
    @SaCheckPermission("business:orderGoods:query")
    @GetMapping("/{goodsId}")
    public R<OrderGoodsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long goodsId) {
        return R.ok(orderGoodsService.queryById(goodsId));
    }

    /**
     * 新增商单商品
     */
    @SaCheckPermission("business:orderGoods:add")
    @Log(title = "商单商品", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody OrderGoodsBo bo) {
        return toAjax(orderGoodsService.insertByBo(bo));
    }

    /**
     * 修改商单商品
     */
    @SaCheckPermission("business:orderGoods:edit")
    @Log(title = "商单商品", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody OrderGoodsBo bo) {
        return toAjax(orderGoodsService.updateByBo(bo));
    }

    /**
     * 删除商单商品
     *
     * @param goodsIds 主键串
     */
    @SaCheckPermission("business:orderGoods:remove")
    @Log(title = "商单商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{goodsIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] goodsIds) {
        return toAjax(orderGoodsService.deleteWithValidByIds(List.of(goodsIds), true));
    }
}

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
import org.dromara.business.domain.vo.OrderVo;
import org.dromara.business.domain.bo.OrderBo;
import org.dromara.business.service.IOrderService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 商单
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/order")
public class OrderController extends BaseController {

    private final IOrderService orderService;

    /**
     * 查询商单列表
     */
    @SaCheckPermission("business:order:list")
    @GetMapping("/list")
    public TableDataInfo<OrderVo> list(OrderBo bo, PageQuery pageQuery) {
        return orderService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出商单列表
     */
    @SaCheckPermission("business:order:export")
    @Log(title = "商单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(OrderBo bo, HttpServletResponse response) {
        List<OrderVo> list = orderService.queryList(bo);
        ExcelUtil.exportExcel(list, "商单", OrderVo.class, response);
    }

    /**
     * 获取商单详细信息
     *
     * @param orderId 主键
     */
    @SaCheckPermission("business:order:query")
    @GetMapping("/{orderId}")
    public R<OrderVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long orderId) {
        return R.ok(orderService.queryById(orderId));
    }

    /**
     * 新增商单
     */
    @SaCheckPermission("business:order:add")
    @Log(title = "商单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody OrderBo bo) {
        return toAjax(orderService.insertByBo(bo));
    }

    /**
     * 修改商单
     */
    @SaCheckPermission("business:order:edit")
    @Log(title = "商单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody OrderBo bo) {
        return toAjax(orderService.updateByBo(bo));
    }

    /**
     * 删除商单
     *
     * @param orderIds 主键串
     */
    @SaCheckPermission("business:order:remove")
    @Log(title = "商单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{orderIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] orderIds) {
        return toAjax(orderService.deleteWithValidByIds(List.of(orderIds), true));
    }
}

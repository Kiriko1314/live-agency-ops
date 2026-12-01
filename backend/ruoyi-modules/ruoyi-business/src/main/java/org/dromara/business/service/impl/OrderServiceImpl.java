package org.dromara.business.service.impl;

import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.dromara.business.domain.bo.OrderBo;
import org.dromara.business.domain.vo.OrderVo;
import org.dromara.business.domain.Order;
import org.dromara.business.mapper.OrderMapper;
import org.dromara.business.service.IOrderService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 商单Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderServiceImpl implements IOrderService {

    private final OrderMapper baseMapper;

    /**
     * 查询商单
     *
     * @param orderId 主键
     * @return 商单
     */
    @Override
    public OrderVo queryById(Long orderId){
        return baseMapper.selectVoById(orderId);
    }

    /**
     * 分页查询商单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商单分页列表
     */
    @Override
    public TableDataInfo<OrderVo> queryPageList(OrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Order> lqw = buildQueryWrapper(bo);
        Page<OrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的商单列表
     *
     * @param bo 查询条件
     * @return 商单列表
     */
    @Override
    public List<OrderVo> queryList(OrderBo bo) {
        LambdaQueryWrapper<Order> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Order> buildQueryWrapper(OrderBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Order> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Order::getOrderId);
        lqw.eq(StringUtils.isNotBlank(bo.getOrderNo()), Order::getOrderNo, bo.getOrderNo());
        lqw.eq(bo.getClientId() != null, Order::getClientId, bo.getClientId());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), Order::getCategory, bo.getCategory());
        lqw.eq(bo.getAmount() != null, Order::getAmount, bo.getAmount());
        lqw.eq(bo.getExpectStart() != null, Order::getExpectStart, bo.getExpectStart());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Order::getStatus, bo.getStatus());
        lqw.eq(bo.getCreatedAt() != null, Order::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Order::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Order::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增商单
     *
     * @param bo 商单
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(OrderBo bo) {
        Order add = MapstructUtils.convert(bo, Order.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setOrderId(add.getOrderId());
        }
        return flag;
    }

    /**
     * 修改商单
     *
     * @param bo 商单
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(OrderBo bo) {
        Order update = MapstructUtils.convert(bo, Order.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Order entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除商单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}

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
import org.dromara.business.domain.bo.OrderGoodsBo;
import org.dromara.business.domain.vo.OrderGoodsVo;
import org.dromara.business.domain.OrderGoods;
import org.dromara.business.mapper.OrderGoodsMapper;
import org.dromara.business.service.IOrderGoodsService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 商单商品Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderGoodsServiceImpl implements IOrderGoodsService {

    private final OrderGoodsMapper baseMapper;

    /**
     * 查询商单商品
     *
     * @param goodsId 主键
     * @return 商单商品
     */
    @Override
    public OrderGoodsVo queryById(Long goodsId){
        return baseMapper.selectVoById(goodsId);
    }

    /**
     * 分页查询商单商品列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商单商品分页列表
     */
    @Override
    public TableDataInfo<OrderGoodsVo> queryPageList(OrderGoodsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<OrderGoods> lqw = buildQueryWrapper(bo);
        Page<OrderGoodsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的商单商品列表
     *
     * @param bo 查询条件
     * @return 商单商品列表
     */
    @Override
    public List<OrderGoodsVo> queryList(OrderGoodsBo bo) {
        LambdaQueryWrapper<OrderGoods> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<OrderGoods> buildQueryWrapper(OrderGoodsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<OrderGoods> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(OrderGoods::getGoodsId);
        lqw.eq(bo.getOrderId() != null, OrderGoods::getOrderId, bo.getOrderId());
        lqw.like(StringUtils.isNotBlank(bo.getGoodsName()), OrderGoods::getGoodsName, bo.getGoodsName());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), OrderGoods::getCategory, bo.getCategory());
        lqw.eq(StringUtils.isNotBlank(bo.getPrecheckStatus()), OrderGoods::getPrecheckStatus, bo.getPrecheckStatus());
        lqw.eq(bo.getCreatedAt() != null, OrderGoods::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, OrderGoods::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, OrderGoods::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增商单商品
     *
     * @param bo 商单商品
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(OrderGoodsBo bo) {
        OrderGoods add = MapstructUtils.convert(bo, OrderGoods.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setGoodsId(add.getGoodsId());
        }
        return flag;
    }

    /**
     * 修改商单商品
     *
     * @param bo 商单商品
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(OrderGoodsBo bo) {
        OrderGoods update = MapstructUtils.convert(bo, OrderGoods.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(OrderGoods entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除商单商品信息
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

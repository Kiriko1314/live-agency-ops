package org.dromara.business.service;

import org.dromara.business.domain.vo.OrderGoodsVo;
import org.dromara.business.domain.bo.OrderGoodsBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商单商品Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IOrderGoodsService {

    /**
     * 查询商单商品
     *
     * @param goodsId 主键
     * @return 商单商品
     */
    OrderGoodsVo queryById(Long goodsId);

    /**
     * 分页查询商单商品列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商单商品分页列表
     */
    TableDataInfo<OrderGoodsVo> queryPageList(OrderGoodsBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的商单商品列表
     *
     * @param bo 查询条件
     * @return 商单商品列表
     */
    List<OrderGoodsVo> queryList(OrderGoodsBo bo);

    /**
     * 新增商单商品
     *
     * @param bo 商单商品
     * @return 是否新增成功
     */
    Boolean insertByBo(OrderGoodsBo bo);

    /**
     * 修改商单商品
     *
     * @param bo 商单商品
     * @return 是否修改成功
     */
    Boolean updateByBo(OrderGoodsBo bo);

    /**
     * 校验并批量删除商单商品信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

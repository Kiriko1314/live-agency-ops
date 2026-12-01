package org.dromara.business.service;

import org.dromara.business.domain.vo.OrderVo;
import org.dromara.business.domain.bo.OrderBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商单Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IOrderService {

    /**
     * 查询商单
     *
     * @param orderId 主键
     * @return 商单
     */
    OrderVo queryById(Long orderId);

    /**
     * 分页查询商单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商单分页列表
     */
    TableDataInfo<OrderVo> queryPageList(OrderBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的商单列表
     *
     * @param bo 查询条件
     * @return 商单列表
     */
    List<OrderVo> queryList(OrderBo bo);

    /**
     * 新增商单
     *
     * @param bo 商单
     * @return 是否新增成功
     */
    Boolean insertByBo(OrderBo bo);

    /**
     * 修改商单
     *
     * @param bo 商单
     * @return 是否修改成功
     */
    Boolean updateByBo(OrderBo bo);

    /**
     * 校验并批量删除商单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

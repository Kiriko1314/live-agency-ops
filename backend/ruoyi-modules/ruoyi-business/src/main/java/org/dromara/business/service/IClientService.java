package org.dromara.business.service;

import org.dromara.business.domain.vo.ClientVo;
import org.dromara.business.domain.bo.ClientBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 客户/品牌方主数据Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IClientService {

    /**
     * 查询客户/品牌方主数据
     *
     * @param clientId 主键
     * @return 客户/品牌方主数据
     */
    ClientVo queryById(Long clientId);

    /**
     * 分页查询客户/品牌方主数据列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 客户/品牌方主数据分页列表
     */
    TableDataInfo<ClientVo> queryPageList(ClientBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的客户/品牌方主数据列表
     *
     * @param bo 查询条件
     * @return 客户/品牌方主数据列表
     */
    List<ClientVo> queryList(ClientBo bo);

    /**
     * 新增客户/品牌方主数据
     *
     * @param bo 客户/品牌方主数据
     * @return 是否新增成功
     */
    Boolean insertByBo(ClientBo bo);

    /**
     * 修改客户/品牌方主数据
     *
     * @param bo 客户/品牌方主数据
     * @return 是否修改成功
     */
    Boolean updateByBo(ClientBo bo);

    /**
     * 校验并批量删除客户/品牌方主数据信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

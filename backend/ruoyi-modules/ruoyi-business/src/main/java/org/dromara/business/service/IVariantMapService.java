package org.dromara.business.service;

import org.dromara.business.domain.vo.VariantMapVo;
import org.dromara.business.domain.bo.VariantMapBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 变体映射Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IVariantMapService {

    /**
     * 查询变体映射
     *
     * @param mapId 主键
     * @return 变体映射
     */
    VariantMapVo queryById(Long mapId);

    /**
     * 分页查询变体映射列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 变体映射分页列表
     */
    TableDataInfo<VariantMapVo> queryPageList(VariantMapBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的变体映射列表
     *
     * @param bo 查询条件
     * @return 变体映射列表
     */
    List<VariantMapVo> queryList(VariantMapBo bo);

    /**
     * 新增变体映射
     *
     * @param bo 变体映射
     * @return 是否新增成功
     */
    Boolean insertByBo(VariantMapBo bo);

    /**
     * 修改变体映射
     *
     * @param bo 变体映射
     * @return 是否修改成功
     */
    Boolean updateByBo(VariantMapBo bo);

    /**
     * 校验并批量删除变体映射信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

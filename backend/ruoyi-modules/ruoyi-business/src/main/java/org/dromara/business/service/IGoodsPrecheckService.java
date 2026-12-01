package org.dromara.business.service;

import org.dromara.business.domain.vo.GoodsPrecheckVo;
import org.dromara.business.domain.bo.GoodsPrecheckBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商品合规预检记录Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IGoodsPrecheckService {

    /**
     * 查询商品合规预检记录
     *
     * @param precheckId 主键
     * @return 商品合规预检记录
     */
    GoodsPrecheckVo queryById(Long precheckId);

    /**
     * 分页查询商品合规预检记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商品合规预检记录分页列表
     */
    TableDataInfo<GoodsPrecheckVo> queryPageList(GoodsPrecheckBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的商品合规预检记录列表
     *
     * @param bo 查询条件
     * @return 商品合规预检记录列表
     */
    List<GoodsPrecheckVo> queryList(GoodsPrecheckBo bo);

    /**
     * 新增商品合规预检记录
     *
     * @param bo 商品合规预检记录
     * @return 是否新增成功
     */
    Boolean insertByBo(GoodsPrecheckBo bo);

    /**
     * 修改商品合规预检记录
     *
     * @param bo 商品合规预检记录
     * @return 是否修改成功
     */
    Boolean updateByBo(GoodsPrecheckBo bo);

    /**
     * 校验并批量删除商品合规预检记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

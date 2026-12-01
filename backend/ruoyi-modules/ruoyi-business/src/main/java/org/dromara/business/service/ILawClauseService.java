package org.dromara.business.service;

import org.dromara.business.domain.vo.LawClauseVo;
import org.dromara.business.domain.bo.LawClauseBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 法规条款库Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface ILawClauseService {

    /**
     * 查询法规条款库
     *
     * @param clauseId 主键
     * @return 法规条款库
     */
    LawClauseVo queryById(Long clauseId);

    /**
     * 分页查询法规条款库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 法规条款库分页列表
     */
    TableDataInfo<LawClauseVo> queryPageList(LawClauseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的法规条款库列表
     *
     * @param bo 查询条件
     * @return 法规条款库列表
     */
    List<LawClauseVo> queryList(LawClauseBo bo);

    /**
     * 新增法规条款库
     *
     * @param bo 法规条款库
     * @return 是否新增成功
     */
    Boolean insertByBo(LawClauseBo bo);

    /**
     * 修改法规条款库
     *
     * @param bo 法规条款库
     * @return 是否修改成功
     */
    Boolean updateByBo(LawClauseBo bo);

    /**
     * 校验并批量删除法规条款库信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

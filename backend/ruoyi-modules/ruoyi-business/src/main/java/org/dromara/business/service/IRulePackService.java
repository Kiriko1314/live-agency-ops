package org.dromara.business.service;

import org.dromara.business.domain.vo.RulePackVo;
import org.dromara.business.domain.bo.RulePackBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 规则包Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IRulePackService {

    /**
     * 查询规则包
     *
     * @param packId 主键
     * @return 规则包
     */
    RulePackVo queryById(Long packId);

    /**
     * 分页查询规则包列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 规则包分页列表
     */
    TableDataInfo<RulePackVo> queryPageList(RulePackBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的规则包列表
     *
     * @param bo 查询条件
     * @return 规则包列表
     */
    List<RulePackVo> queryList(RulePackBo bo);

    /**
     * 新增规则包
     *
     * @param bo 规则包
     * @return 是否新增成功
     */
    Boolean insertByBo(RulePackBo bo);

    /**
     * 修改规则包
     *
     * @param bo 规则包
     * @return 是否修改成功
     */
    Boolean updateByBo(RulePackBo bo);

    /**
     * 校验并批量删除规则包信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

package org.dromara.business.service;

import org.dromara.business.domain.vo.RuleVo;
import org.dromara.business.domain.bo.RuleBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 规则Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IRuleService {

    /**
     * 查询规则
     *
     * @param ruleId 主键
     * @return 规则
     */
    RuleVo queryById(Long ruleId);

    /**
     * 分页查询规则列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 规则分页列表
     */
    TableDataInfo<RuleVo> queryPageList(RuleBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的规则列表
     *
     * @param bo 查询条件
     * @return 规则列表
     */
    List<RuleVo> queryList(RuleBo bo);

    /**
     * 新增规则
     *
     * @param bo 规则
     * @return 是否新增成功
     */
    Boolean insertByBo(RuleBo bo);

    /**
     * 修改规则
     *
     * @param bo 规则
     * @return 是否修改成功
     */
    Boolean updateByBo(RuleBo bo);

    /**
     * 校验并批量删除规则信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

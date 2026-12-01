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
import org.dromara.business.domain.bo.RuleBo;
import org.dromara.business.domain.vo.RuleVo;
import org.dromara.business.domain.Rule;
import org.dromara.business.mapper.RuleMapper;
import org.dromara.business.service.IRuleService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 规则Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RuleServiceImpl implements IRuleService {

    private final RuleMapper baseMapper;

    /**
     * 查询规则
     *
     * @param ruleId 主键
     * @return 规则
     */
    @Override
    public RuleVo queryById(Long ruleId){
        return baseMapper.selectVoById(ruleId);
    }

    /**
     * 分页查询规则列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 规则分页列表
     */
    @Override
    public TableDataInfo<RuleVo> queryPageList(RuleBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Rule> lqw = buildQueryWrapper(bo);
        Page<RuleVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的规则列表
     *
     * @param bo 查询条件
     * @return 规则列表
     */
    @Override
    public List<RuleVo> queryList(RuleBo bo) {
        LambdaQueryWrapper<Rule> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Rule> buildQueryWrapper(RuleBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Rule> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Rule::getRuleId);
        lqw.eq(bo.getPackId() != null, Rule::getPackId, bo.getPackId());
        lqw.eq(StringUtils.isNotBlank(bo.getPattern()), Rule::getPattern, bo.getPattern());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Rule::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getSeverity()), Rule::getSeverity, bo.getSeverity());
        lqw.eq(bo.getWeight() != null, Rule::getWeight, bo.getWeight());
        lqw.eq(bo.getEnabled() != null, Rule::getEnabled, bo.getEnabled());
        lqw.eq(bo.getCreatedAt() != null, Rule::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Rule::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Rule::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增规则
     *
     * @param bo 规则
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(RuleBo bo) {
        Rule add = MapstructUtils.convert(bo, Rule.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setRuleId(add.getRuleId());
        }
        return flag;
    }

    /**
     * 修改规则
     *
     * @param bo 规则
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(RuleBo bo) {
        Rule update = MapstructUtils.convert(bo, Rule.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Rule entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除规则信息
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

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
import org.dromara.business.domain.bo.RulePackBo;
import org.dromara.business.domain.vo.RulePackVo;
import org.dromara.business.domain.RulePack;
import org.dromara.business.mapper.RulePackMapper;
import org.dromara.business.service.IRulePackService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 规则包Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RulePackServiceImpl implements IRulePackService {

    private final RulePackMapper baseMapper;

    /**
     * 查询规则包
     *
     * @param packId 主键
     * @return 规则包
     */
    @Override
    public RulePackVo queryById(Long packId){
        return baseMapper.selectVoById(packId);
    }

    /**
     * 分页查询规则包列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 规则包分页列表
     */
    @Override
    public TableDataInfo<RulePackVo> queryPageList(RulePackBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RulePack> lqw = buildQueryWrapper(bo);
        Page<RulePackVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的规则包列表
     *
     * @param bo 查询条件
     * @return 规则包列表
     */
    @Override
    public List<RulePackVo> queryList(RulePackBo bo) {
        LambdaQueryWrapper<RulePack> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<RulePack> buildQueryWrapper(RulePackBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<RulePack> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(RulePack::getPackId);
        lqw.like(StringUtils.isNotBlank(bo.getPackName()), RulePack::getPackName, bo.getPackName());
        lqw.eq(StringUtils.isNotBlank(bo.getContentType()), RulePack::getContentType, bo.getContentType());
        lqw.eq(bo.getEnabled() != null, RulePack::getEnabled, bo.getEnabled());
        lqw.eq(bo.getCreatedAt() != null, RulePack::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, RulePack::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, RulePack::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增规则包
     *
     * @param bo 规则包
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(RulePackBo bo) {
        RulePack add = MapstructUtils.convert(bo, RulePack.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setPackId(add.getPackId());
        }
        return flag;
    }

    /**
     * 修改规则包
     *
     * @param bo 规则包
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(RulePackBo bo) {
        RulePack update = MapstructUtils.convert(bo, RulePack.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(RulePack entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除规则包信息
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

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
import org.dromara.business.domain.bo.LawClauseBo;
import org.dromara.business.domain.vo.LawClauseVo;
import org.dromara.business.domain.LawClause;
import org.dromara.business.mapper.LawClauseMapper;
import org.dromara.business.service.ILawClauseService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 法规条款库Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LawClauseServiceImpl implements ILawClauseService {

    private final LawClauseMapper baseMapper;

    /**
     * 查询法规条款库
     *
     * @param clauseId 主键
     * @return 法规条款库
     */
    @Override
    public LawClauseVo queryById(Long clauseId){
        return baseMapper.selectVoById(clauseId);
    }

    /**
     * 分页查询法规条款库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 法规条款库分页列表
     */
    @Override
    public TableDataInfo<LawClauseVo> queryPageList(LawClauseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<LawClause> lqw = buildQueryWrapper(bo);
        Page<LawClauseVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的法规条款库列表
     *
     * @param bo 查询条件
     * @return 法规条款库列表
     */
    @Override
    public List<LawClauseVo> queryList(LawClauseBo bo) {
        LambdaQueryWrapper<LawClause> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<LawClause> buildQueryWrapper(LawClauseBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<LawClause> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(LawClause::getClauseId);
        lqw.like(StringUtils.isNotBlank(bo.getLawName()), LawClause::getLawName, bo.getLawName());
        lqw.eq(StringUtils.isNotBlank(bo.getArticleNo()), LawClause::getArticleNo, bo.getArticleNo());
        lqw.eq(StringUtils.isNotBlank(bo.getFullText()), LawClause::getFullText, bo.getFullText());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), LawClause::getCategory, bo.getCategory());
        lqw.eq(bo.getCreatedAt() != null, LawClause::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, LawClause::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, LawClause::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增法规条款库
     *
     * @param bo 法规条款库
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(LawClauseBo bo) {
        LawClause add = MapstructUtils.convert(bo, LawClause.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setClauseId(add.getClauseId());
        }
        return flag;
    }

    /**
     * 修改法规条款库
     *
     * @param bo 法规条款库
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(LawClauseBo bo) {
        LawClause update = MapstructUtils.convert(bo, LawClause.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(LawClause entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除法规条款库信息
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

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
import org.dromara.business.domain.bo.LawCaseBo;
import org.dromara.business.domain.vo.LawCaseVo;
import org.dromara.business.domain.LawCase;
import org.dromara.business.mapper.LawCaseMapper;
import org.dromara.business.service.ILawCaseService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 处罚案例库Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LawCaseServiceImpl implements ILawCaseService {

    private final LawCaseMapper baseMapper;

    /**
     * 查询处罚案例库
     *
     * @param caseId 主键
     * @return 处罚案例库
     */
    @Override
    public LawCaseVo queryById(Long caseId){
        return baseMapper.selectVoById(caseId);
    }

    /**
     * 分页查询处罚案例库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 处罚案例库分页列表
     */
    @Override
    public TableDataInfo<LawCaseVo> queryPageList(LawCaseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<LawCase> lqw = buildQueryWrapper(bo);
        Page<LawCaseVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的处罚案例库列表
     *
     * @param bo 查询条件
     * @return 处罚案例库列表
     */
    @Override
    public List<LawCaseVo> queryList(LawCaseBo bo) {
        LambdaQueryWrapper<LawCase> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<LawCase> buildQueryWrapper(LawCaseBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<LawCase> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(LawCase::getCaseId);
        lqw.eq(bo.getClauseId() != null, LawCase::getClauseId, bo.getClauseId());
        lqw.eq(StringUtils.isNotBlank(bo.getAuthority()), LawCase::getAuthority, bo.getAuthority());
        lqw.eq(StringUtils.isNotBlank(bo.getPenaltyDocNo()), LawCase::getPenaltyDocNo, bo.getPenaltyDocNo());
        lqw.eq(StringUtils.isNotBlank(bo.getSummary()), LawCase::getSummary, bo.getSummary());
        lqw.eq(bo.getPublishDate() != null, LawCase::getPublishDate, bo.getPublishDate());
        lqw.eq(bo.getCreatedAt() != null, LawCase::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, LawCase::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, LawCase::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增处罚案例库
     *
     * @param bo 处罚案例库
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(LawCaseBo bo) {
        LawCase add = MapstructUtils.convert(bo, LawCase.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCaseId(add.getCaseId());
        }
        return flag;
    }

    /**
     * 修改处罚案例库
     *
     * @param bo 处罚案例库
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(LawCaseBo bo) {
        LawCase update = MapstructUtils.convert(bo, LawCase.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(LawCase entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除处罚案例库信息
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

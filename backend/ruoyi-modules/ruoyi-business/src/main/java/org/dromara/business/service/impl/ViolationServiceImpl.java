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
import org.dromara.business.domain.bo.ViolationBo;
import org.dromara.business.domain.vo.ViolationVo;
import org.dromara.business.domain.Violation;
import org.dromara.business.mapper.ViolationMapper;
import org.dromara.business.service.IViolationService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 违规项Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ViolationServiceImpl implements IViolationService {

    private final ViolationMapper baseMapper;

    /**
     * 查询违规项
     *
     * @param violationId 主键
     * @return 违规项
     */
    @Override
    public ViolationVo queryById(Long violationId){
        return baseMapper.selectVoById(violationId);
    }

    /**
     * 分页查询违规项列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 违规项分页列表
     */
    @Override
    public TableDataInfo<ViolationVo> queryPageList(ViolationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Violation> lqw = buildQueryWrapper(bo);
        Page<ViolationVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的违规项列表
     *
     * @param bo 查询条件
     * @return 违规项列表
     */
    @Override
    public List<ViolationVo> queryList(ViolationBo bo) {
        LambdaQueryWrapper<Violation> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Violation> buildQueryWrapper(ViolationBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Violation> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Violation::getViolationId);
        lqw.eq(bo.getTaskId() != null, Violation::getTaskId, bo.getTaskId());
        lqw.eq(StringUtils.isNotBlank(bo.getSnippet()), Violation::getSnippet, bo.getSnippet());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Violation::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getSeverity()), Violation::getSeverity, bo.getSeverity());
        lqw.eq(bo.getClauseId() != null, Violation::getClauseId, bo.getClauseId());
        lqw.eq(bo.getSimhash() != null, Violation::getSimhash, bo.getSimhash());
        lqw.eq(bo.getCreatedAt() != null, Violation::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Violation::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Violation::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增违规项
     *
     * @param bo 违规项
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ViolationBo bo) {
        Violation add = MapstructUtils.convert(bo, Violation.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setViolationId(add.getViolationId());
        }
        return flag;
    }

    /**
     * 修改违规项
     *
     * @param bo 违规项
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ViolationBo bo) {
        Violation update = MapstructUtils.convert(bo, Violation.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Violation entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除违规项信息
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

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
import org.dromara.business.domain.bo.RecheckMarkBo;
import org.dromara.business.domain.vo.RecheckMarkVo;
import org.dromara.business.domain.RecheckMark;
import org.dromara.business.mapper.RecheckMarkMapper;
import org.dromara.business.service.IRecheckMarkService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 复核标注Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RecheckMarkServiceImpl implements IRecheckMarkService {

    private final RecheckMarkMapper baseMapper;

    /**
     * 查询复核标注
     *
     * @param markId 主键
     * @return 复核标注
     */
    @Override
    public RecheckMarkVo queryById(Long markId){
        return baseMapper.selectVoById(markId);
    }

    /**
     * 分页查询复核标注列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 复核标注分页列表
     */
    @Override
    public TableDataInfo<RecheckMarkVo> queryPageList(RecheckMarkBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RecheckMark> lqw = buildQueryWrapper(bo);
        Page<RecheckMarkVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的复核标注列表
     *
     * @param bo 查询条件
     * @return 复核标注列表
     */
    @Override
    public List<RecheckMarkVo> queryList(RecheckMarkBo bo) {
        LambdaQueryWrapper<RecheckMark> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<RecheckMark> buildQueryWrapper(RecheckMarkBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<RecheckMark> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(RecheckMark::getMarkId);
        lqw.eq(bo.getTaskId() != null, RecheckMark::getTaskId, bo.getTaskId());
        lqw.eq(bo.getViolationId() != null, RecheckMark::getViolationId, bo.getViolationId());
        lqw.eq(StringUtils.isNotBlank(bo.getVerdict()), RecheckMark::getVerdict, bo.getVerdict());
        lqw.eq(bo.getMarkerId() != null, RecheckMark::getMarkerId, bo.getMarkerId());
        lqw.eq(bo.getInEvalSet() != null, RecheckMark::getInEvalSet, bo.getInEvalSet());
        lqw.eq(bo.getCreatedAt() != null, RecheckMark::getCreatedAt, bo.getCreatedAt());
        return lqw;
    }

    /**
     * 新增复核标注
     *
     * @param bo 复核标注
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(RecheckMarkBo bo) {
        RecheckMark add = MapstructUtils.convert(bo, RecheckMark.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setMarkId(add.getMarkId());
        }
        return flag;
    }

    /**
     * 修改复核标注
     *
     * @param bo 复核标注
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(RecheckMarkBo bo) {
        RecheckMark update = MapstructUtils.convert(bo, RecheckMark.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(RecheckMark entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除复核标注信息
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

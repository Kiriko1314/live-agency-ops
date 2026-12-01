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
import org.dromara.business.domain.bo.ReviewTraceBo;
import org.dromara.business.domain.vo.ReviewTraceVo;
import org.dromara.business.domain.ReviewTrace;
import org.dromara.business.mapper.ReviewTraceMapper;
import org.dromara.business.service.IReviewTraceService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 审查留痕(追加型)Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewTraceServiceImpl implements IReviewTraceService {

    private final ReviewTraceMapper baseMapper;

    /**
     * 查询审查留痕(追加型)
     *
     * @param traceId 主键
     * @return 审查留痕(追加型)
     */
    @Override
    public ReviewTraceVo queryById(Long traceId){
        return baseMapper.selectVoById(traceId);
    }

    /**
     * 分页查询审查留痕(追加型)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 审查留痕(追加型)分页列表
     */
    @Override
    public TableDataInfo<ReviewTraceVo> queryPageList(ReviewTraceBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ReviewTrace> lqw = buildQueryWrapper(bo);
        Page<ReviewTraceVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的审查留痕(追加型)列表
     *
     * @param bo 查询条件
     * @return 审查留痕(追加型)列表
     */
    @Override
    public List<ReviewTraceVo> queryList(ReviewTraceBo bo) {
        LambdaQueryWrapper<ReviewTrace> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ReviewTrace> buildQueryWrapper(ReviewTraceBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ReviewTrace> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(ReviewTrace::getTraceId);
        lqw.eq(bo.getTaskId() != null, ReviewTrace::getTaskId, bo.getTaskId());
        lqw.eq(StringUtils.isNotBlank(bo.getStep()), ReviewTrace::getStep, bo.getStep());
        lqw.eq(StringUtils.isNotBlank(bo.getInputDigest()), ReviewTrace::getInputDigest, bo.getInputDigest());
        lqw.eq(StringUtils.isNotBlank(bo.getOutputDigest()), ReviewTrace::getOutputDigest, bo.getOutputDigest());
        lqw.eq(bo.getElapsedMs() != null, ReviewTrace::getElapsedMs, bo.getElapsedMs());
        lqw.eq(bo.getCreatedAt() != null, ReviewTrace::getCreatedAt, bo.getCreatedAt());
        return lqw;
    }

    /**
     * 新增审查留痕(追加型)
     *
     * @param bo 审查留痕(追加型)
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ReviewTraceBo bo) {
        ReviewTrace add = MapstructUtils.convert(bo, ReviewTrace.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setTraceId(add.getTraceId());
        }
        return flag;
    }

    /**
     * 修改审查留痕(追加型)
     *
     * @param bo 审查留痕(追加型)
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ReviewTraceBo bo) {
        ReviewTrace update = MapstructUtils.convert(bo, ReviewTrace.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ReviewTrace entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除审查留痕(追加型)信息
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

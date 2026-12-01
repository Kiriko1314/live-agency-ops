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
import org.dromara.business.domain.bo.ScoreDetailBo;
import org.dromara.business.domain.vo.ScoreDetailVo;
import org.dromara.business.domain.ScoreDetail;
import org.dromara.business.mapper.ScoreDetailMapper;
import org.dromara.business.service.IScoreDetailService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 画像评分明细(追加型)Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ScoreDetailServiceImpl implements IScoreDetailService {

    private final ScoreDetailMapper baseMapper;

    /**
     * 查询画像评分明细(追加型)
     *
     * @param detailId 主键
     * @return 画像评分明细(追加型)
     */
    @Override
    public ScoreDetailVo queryById(Long detailId){
        return baseMapper.selectVoById(detailId);
    }

    /**
     * 分页查询画像评分明细(追加型)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 画像评分明细(追加型)分页列表
     */
    @Override
    public TableDataInfo<ScoreDetailVo> queryPageList(ScoreDetailBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ScoreDetail> lqw = buildQueryWrapper(bo);
        Page<ScoreDetailVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的画像评分明细(追加型)列表
     *
     * @param bo 查询条件
     * @return 画像评分明细(追加型)列表
     */
    @Override
    public List<ScoreDetailVo> queryList(ScoreDetailBo bo) {
        LambdaQueryWrapper<ScoreDetail> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ScoreDetail> buildQueryWrapper(ScoreDetailBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ScoreDetail> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(ScoreDetail::getDetailId);
        lqw.eq(bo.getAnchorId() != null, ScoreDetail::getAnchorId, bo.getAnchorId());
        lqw.eq(StringUtils.isNotBlank(bo.getEventType()), ScoreDetail::getEventType, bo.getEventType());
        lqw.eq(bo.getDelta() != null, ScoreDetail::getDelta, bo.getDelta());
        lqw.eq(bo.getSourceId() != null, ScoreDetail::getSourceId, bo.getSourceId());
        lqw.eq(bo.getCreatedAt() != null, ScoreDetail::getCreatedAt, bo.getCreatedAt());
        return lqw;
    }

    /**
     * 新增画像评分明细(追加型)
     *
     * @param bo 画像评分明细(追加型)
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ScoreDetailBo bo) {
        ScoreDetail add = MapstructUtils.convert(bo, ScoreDetail.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setDetailId(add.getDetailId());
        }
        return flag;
    }

    /**
     * 修改画像评分明细(追加型)
     *
     * @param bo 画像评分明细(追加型)
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ScoreDetailBo bo) {
        ScoreDetail update = MapstructUtils.convert(bo, ScoreDetail.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ScoreDetail entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除画像评分明细(追加型)信息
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

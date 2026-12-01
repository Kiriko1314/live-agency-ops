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
import org.dromara.business.domain.bo.AnchorTrainingBo;
import org.dromara.business.domain.vo.AnchorTrainingVo;
import org.dromara.business.domain.AnchorTraining;
import org.dromara.business.mapper.AnchorTrainingMapper;
import org.dromara.business.service.IAnchorTrainingService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 主播培训考核记录Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AnchorTrainingServiceImpl implements IAnchorTrainingService {

    private final AnchorTrainingMapper baseMapper;

    /**
     * 查询主播培训考核记录
     *
     * @param trainingId 主键
     * @return 主播培训考核记录
     */
    @Override
    public AnchorTrainingVo queryById(Long trainingId){
        return baseMapper.selectVoById(trainingId);
    }

    /**
     * 分页查询主播培训考核记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播培训考核记录分页列表
     */
    @Override
    public TableDataInfo<AnchorTrainingVo> queryPageList(AnchorTrainingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AnchorTraining> lqw = buildQueryWrapper(bo);
        Page<AnchorTrainingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的主播培训考核记录列表
     *
     * @param bo 查询条件
     * @return 主播培训考核记录列表
     */
    @Override
    public List<AnchorTrainingVo> queryList(AnchorTrainingBo bo) {
        LambdaQueryWrapper<AnchorTraining> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AnchorTraining> buildQueryWrapper(AnchorTrainingBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<AnchorTraining> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(AnchorTraining::getTrainingId);
        lqw.eq(bo.getAnchorId() != null, AnchorTraining::getAnchorId, bo.getAnchorId());
        lqw.eq(StringUtils.isNotBlank(bo.getTheme()), AnchorTraining::getTheme, bo.getTheme());
        lqw.eq(bo.getTrainDate() != null, AnchorTraining::getTrainDate, bo.getTrainDate());
        lqw.eq(StringUtils.isNotBlank(bo.getTrainer()), AnchorTraining::getTrainer, bo.getTrainer());
        lqw.eq(StringUtils.isNotBlank(bo.getResult()), AnchorTraining::getResult, bo.getResult());
        lqw.eq(bo.getCreatedAt() != null, AnchorTraining::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, AnchorTraining::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, AnchorTraining::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增主播培训考核记录
     *
     * @param bo 主播培训考核记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(AnchorTrainingBo bo) {
        AnchorTraining add = MapstructUtils.convert(bo, AnchorTraining.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setTrainingId(add.getTrainingId());
        }
        return flag;
    }

    /**
     * 修改主播培训考核记录
     *
     * @param bo 主播培训考核记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(AnchorTrainingBo bo) {
        AnchorTraining update = MapstructUtils.convert(bo, AnchorTraining.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(AnchorTraining entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除主播培训考核记录信息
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

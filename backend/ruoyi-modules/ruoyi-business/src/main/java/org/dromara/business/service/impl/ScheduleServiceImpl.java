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
import org.dromara.business.domain.bo.ScheduleBo;
import org.dromara.business.domain.vo.ScheduleVo;
import org.dromara.business.domain.Schedule;
import org.dromara.business.mapper.ScheduleMapper;
import org.dromara.business.service.IScheduleService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 直播排期Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ScheduleServiceImpl implements IScheduleService {

    private final ScheduleMapper baseMapper;

    /**
     * 查询直播排期
     *
     * @param scheduleId 主键
     * @return 直播排期
     */
    @Override
    public ScheduleVo queryById(Long scheduleId){
        return baseMapper.selectVoById(scheduleId);
    }

    /**
     * 分页查询直播排期列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播排期分页列表
     */
    @Override
    public TableDataInfo<ScheduleVo> queryPageList(ScheduleBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Schedule> lqw = buildQueryWrapper(bo);
        Page<ScheduleVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的直播排期列表
     *
     * @param bo 查询条件
     * @return 直播排期列表
     */
    @Override
    public List<ScheduleVo> queryList(ScheduleBo bo) {
        LambdaQueryWrapper<Schedule> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Schedule> buildQueryWrapper(ScheduleBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Schedule> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Schedule::getScheduleId);
        lqw.eq(bo.getAnchorId() != null, Schedule::getAnchorId, bo.getAnchorId());
        lqw.eq(bo.getStudioId() != null, Schedule::getStudioId, bo.getStudioId());
        lqw.eq(bo.getOrderId() != null, Schedule::getOrderId, bo.getOrderId());
        lqw.eq(bo.getSlotStart() != null, Schedule::getSlotStart, bo.getSlotStart());
        lqw.eq(bo.getSlotEnd() != null, Schedule::getSlotEnd, bo.getSlotEnd());
        lqw.eq(bo.getConflictFlag() != null, Schedule::getConflictFlag, bo.getConflictFlag());
        lqw.eq(bo.getCreatedAt() != null, Schedule::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Schedule::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Schedule::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增直播排期
     *
     * @param bo 直播排期
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ScheduleBo bo) {
        Schedule add = MapstructUtils.convert(bo, Schedule.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setScheduleId(add.getScheduleId());
        }
        return flag;
    }

    /**
     * 修改直播排期
     *
     * @param bo 直播排期
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ScheduleBo bo) {
        Schedule update = MapstructUtils.convert(bo, Schedule.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Schedule entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除直播排期信息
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

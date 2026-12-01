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
import org.dromara.business.domain.bo.RectifyBo;
import org.dromara.business.domain.vo.RectifyVo;
import org.dromara.business.domain.Rectify;
import org.dromara.business.mapper.RectifyMapper;
import org.dromara.business.service.IRectifyService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 整改任务Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RectifyServiceImpl implements IRectifyService {

    private final RectifyMapper baseMapper;

    /**
     * 查询整改任务
     *
     * @param rectifyId 主键
     * @return 整改任务
     */
    @Override
    public RectifyVo queryById(Long rectifyId){
        return baseMapper.selectVoById(rectifyId);
    }

    /**
     * 分页查询整改任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 整改任务分页列表
     */
    @Override
    public TableDataInfo<RectifyVo> queryPageList(RectifyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Rectify> lqw = buildQueryWrapper(bo);
        Page<RectifyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的整改任务列表
     *
     * @param bo 查询条件
     * @return 整改任务列表
     */
    @Override
    public List<RectifyVo> queryList(RectifyBo bo) {
        LambdaQueryWrapper<Rectify> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Rectify> buildQueryWrapper(RectifyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Rectify> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Rectify::getRectifyId);
        lqw.eq(bo.getViolationId() != null, Rectify::getViolationId, bo.getViolationId());
        lqw.eq(bo.getOwnerId() != null, Rectify::getOwnerId, bo.getOwnerId());
        lqw.eq(bo.getDeadline() != null, Rectify::getDeadline, bo.getDeadline());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Rectify::getStatus, bo.getStatus());
        lqw.eq(bo.getCreatedAt() != null, Rectify::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Rectify::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Rectify::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增整改任务
     *
     * @param bo 整改任务
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(RectifyBo bo) {
        Rectify add = MapstructUtils.convert(bo, Rectify.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setRectifyId(add.getRectifyId());
        }
        return flag;
    }

    /**
     * 修改整改任务
     *
     * @param bo 整改任务
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(RectifyBo bo) {
        Rectify update = MapstructUtils.convert(bo, Rectify.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Rectify entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除整改任务信息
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

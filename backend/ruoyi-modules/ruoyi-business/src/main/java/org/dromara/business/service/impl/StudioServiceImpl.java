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
import org.dromara.business.domain.bo.StudioBo;
import org.dromara.business.domain.vo.StudioVo;
import org.dromara.business.domain.Studio;
import org.dromara.business.mapper.StudioMapper;
import org.dromara.business.service.IStudioService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 直播场地Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class StudioServiceImpl implements IStudioService {

    private final StudioMapper baseMapper;

    /**
     * 查询直播场地
     *
     * @param studioId 主键
     * @return 直播场地
     */
    @Override
    public StudioVo queryById(Long studioId){
        return baseMapper.selectVoById(studioId);
    }

    /**
     * 分页查询直播场地列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播场地分页列表
     */
    @Override
    public TableDataInfo<StudioVo> queryPageList(StudioBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Studio> lqw = buildQueryWrapper(bo);
        Page<StudioVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的直播场地列表
     *
     * @param bo 查询条件
     * @return 直播场地列表
     */
    @Override
    public List<StudioVo> queryList(StudioBo bo) {
        LambdaQueryWrapper<Studio> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Studio> buildQueryWrapper(StudioBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Studio> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Studio::getStudioId);
        lqw.like(StringUtils.isNotBlank(bo.getStudioName()), Studio::getStudioName, bo.getStudioName());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Studio::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Studio::getStatus, bo.getStatus());
        lqw.eq(bo.getCreatedAt() != null, Studio::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Studio::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Studio::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增直播场地
     *
     * @param bo 直播场地
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(StudioBo bo) {
        Studio add = MapstructUtils.convert(bo, Studio.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setStudioId(add.getStudioId());
        }
        return flag;
    }

    /**
     * 修改直播场地
     *
     * @param bo 直播场地
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(StudioBo bo) {
        Studio update = MapstructUtils.convert(bo, Studio.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Studio entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除直播场地信息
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

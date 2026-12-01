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
import org.dromara.business.domain.bo.SessionBo;
import org.dromara.business.domain.vo.SessionVo;
import org.dromara.business.domain.Session;
import org.dromara.business.mapper.SessionMapper;
import org.dromara.business.service.ISessionService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 直播场次档案Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SessionServiceImpl implements ISessionService {

    private final SessionMapper baseMapper;

    /**
     * 查询直播场次档案
     *
     * @param sessionId 主键
     * @return 直播场次档案
     */
    @Override
    public SessionVo queryById(Long sessionId){
        return baseMapper.selectVoById(sessionId);
    }

    /**
     * 分页查询直播场次档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播场次档案分页列表
     */
    @Override
    public TableDataInfo<SessionVo> queryPageList(SessionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Session> lqw = buildQueryWrapper(bo);
        Page<SessionVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的直播场次档案列表
     *
     * @param bo 查询条件
     * @return 直播场次档案列表
     */
    @Override
    public List<SessionVo> queryList(SessionBo bo) {
        LambdaQueryWrapper<Session> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Session> buildQueryWrapper(SessionBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Session> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Session::getSessionId);
        lqw.eq(bo.getAnchorId() != null, Session::getAnchorId, bo.getAnchorId());
        lqw.eq(bo.getOrderId() != null, Session::getOrderId, bo.getOrderId());
        lqw.eq(bo.getScheduleId() != null, Session::getScheduleId, bo.getScheduleId());
        lqw.eq(bo.getStartTime() != null, Session::getStartTime, bo.getStartTime());
        lqw.eq(bo.getEndTime() != null, Session::getEndTime, bo.getEndTime());
        lqw.eq(StringUtils.isNotBlank(bo.getArchiveStatus()), Session::getArchiveStatus, bo.getArchiveStatus());
        lqw.eq(bo.getCreatedAt() != null, Session::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Session::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Session::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增直播场次档案
     *
     * @param bo 直播场次档案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(SessionBo bo) {
        Session add = MapstructUtils.convert(bo, Session.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setSessionId(add.getSessionId());
        }
        return flag;
    }

    /**
     * 修改直播场次档案
     *
     * @param bo 直播场次档案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(SessionBo bo) {
        Session update = MapstructUtils.convert(bo, Session.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Session entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除直播场次档案信息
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

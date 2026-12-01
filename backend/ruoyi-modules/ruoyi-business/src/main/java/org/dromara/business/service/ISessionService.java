package org.dromara.business.service;

import org.dromara.business.domain.vo.SessionVo;
import org.dromara.business.domain.bo.SessionBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 直播场次档案Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface ISessionService {

    /**
     * 查询直播场次档案
     *
     * @param sessionId 主键
     * @return 直播场次档案
     */
    SessionVo queryById(Long sessionId);

    /**
     * 分页查询直播场次档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播场次档案分页列表
     */
    TableDataInfo<SessionVo> queryPageList(SessionBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的直播场次档案列表
     *
     * @param bo 查询条件
     * @return 直播场次档案列表
     */
    List<SessionVo> queryList(SessionBo bo);

    /**
     * 新增直播场次档案
     *
     * @param bo 直播场次档案
     * @return 是否新增成功
     */
    Boolean insertByBo(SessionBo bo);

    /**
     * 修改直播场次档案
     *
     * @param bo 直播场次档案
     * @return 是否修改成功
     */
    Boolean updateByBo(SessionBo bo);

    /**
     * 校验并批量删除直播场次档案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

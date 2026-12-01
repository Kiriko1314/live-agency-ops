package org.dromara.business.service;

import org.dromara.business.domain.vo.StudioVo;
import org.dromara.business.domain.bo.StudioBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 直播场地Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IStudioService {

    /**
     * 查询直播场地
     *
     * @param studioId 主键
     * @return 直播场地
     */
    StudioVo queryById(Long studioId);

    /**
     * 分页查询直播场地列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播场地分页列表
     */
    TableDataInfo<StudioVo> queryPageList(StudioBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的直播场地列表
     *
     * @param bo 查询条件
     * @return 直播场地列表
     */
    List<StudioVo> queryList(StudioBo bo);

    /**
     * 新增直播场地
     *
     * @param bo 直播场地
     * @return 是否新增成功
     */
    Boolean insertByBo(StudioBo bo);

    /**
     * 修改直播场地
     *
     * @param bo 直播场地
     * @return 是否修改成功
     */
    Boolean updateByBo(StudioBo bo);

    /**
     * 校验并批量删除直播场地信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

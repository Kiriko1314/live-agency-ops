package org.dromara.business.service;

import org.dromara.business.domain.vo.ScheduleVo;
import org.dromara.business.domain.bo.ScheduleBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 直播排期Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IScheduleService {

    /**
     * 查询直播排期
     *
     * @param scheduleId 主键
     * @return 直播排期
     */
    ScheduleVo queryById(Long scheduleId);

    /**
     * 分页查询直播排期列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 直播排期分页列表
     */
    TableDataInfo<ScheduleVo> queryPageList(ScheduleBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的直播排期列表
     *
     * @param bo 查询条件
     * @return 直播排期列表
     */
    List<ScheduleVo> queryList(ScheduleBo bo);

    /**
     * 新增直播排期
     *
     * @param bo 直播排期
     * @return 是否新增成功
     */
    Boolean insertByBo(ScheduleBo bo);

    /**
     * 修改直播排期
     *
     * @param bo 直播排期
     * @return 是否修改成功
     */
    Boolean updateByBo(ScheduleBo bo);

    /**
     * 校验并批量删除直播排期信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

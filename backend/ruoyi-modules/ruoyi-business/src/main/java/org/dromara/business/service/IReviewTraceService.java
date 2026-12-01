package org.dromara.business.service;

import org.dromara.business.domain.vo.ReviewTraceVo;
import org.dromara.business.domain.bo.ReviewTraceBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 审查留痕(追加型)Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IReviewTraceService {

    /**
     * 查询审查留痕(追加型)
     *
     * @param traceId 主键
     * @return 审查留痕(追加型)
     */
    ReviewTraceVo queryById(Long traceId);

    /**
     * 分页查询审查留痕(追加型)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 审查留痕(追加型)分页列表
     */
    TableDataInfo<ReviewTraceVo> queryPageList(ReviewTraceBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的审查留痕(追加型)列表
     *
     * @param bo 查询条件
     * @return 审查留痕(追加型)列表
     */
    List<ReviewTraceVo> queryList(ReviewTraceBo bo);

    /**
     * 新增审查留痕(追加型)
     *
     * @param bo 审查留痕(追加型)
     * @return 是否新增成功
     */
    Boolean insertByBo(ReviewTraceBo bo);

    /**
     * 修改审查留痕(追加型)
     *
     * @param bo 审查留痕(追加型)
     * @return 是否修改成功
     */
    Boolean updateByBo(ReviewTraceBo bo);

    /**
     * 校验并批量删除审查留痕(追加型)信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

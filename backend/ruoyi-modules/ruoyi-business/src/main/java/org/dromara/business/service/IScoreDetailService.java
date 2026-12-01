package org.dromara.business.service;

import org.dromara.business.domain.vo.ScoreDetailVo;
import org.dromara.business.domain.bo.ScoreDetailBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 画像评分明细(追加型)Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IScoreDetailService {

    /**
     * 查询画像评分明细(追加型)
     *
     * @param detailId 主键
     * @return 画像评分明细(追加型)
     */
    ScoreDetailVo queryById(Long detailId);

    /**
     * 分页查询画像评分明细(追加型)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 画像评分明细(追加型)分页列表
     */
    TableDataInfo<ScoreDetailVo> queryPageList(ScoreDetailBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的画像评分明细(追加型)列表
     *
     * @param bo 查询条件
     * @return 画像评分明细(追加型)列表
     */
    List<ScoreDetailVo> queryList(ScoreDetailBo bo);

    /**
     * 新增画像评分明细(追加型)
     *
     * @param bo 画像评分明细(追加型)
     * @return 是否新增成功
     */
    Boolean insertByBo(ScoreDetailBo bo);

    /**
     * 修改画像评分明细(追加型)
     *
     * @param bo 画像评分明细(追加型)
     * @return 是否修改成功
     */
    Boolean updateByBo(ScoreDetailBo bo);

    /**
     * 校验并批量删除画像评分明细(追加型)信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

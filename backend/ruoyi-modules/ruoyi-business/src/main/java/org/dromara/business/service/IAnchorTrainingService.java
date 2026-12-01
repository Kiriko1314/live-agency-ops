package org.dromara.business.service;

import org.dromara.business.domain.vo.AnchorTrainingVo;
import org.dromara.business.domain.bo.AnchorTrainingBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 主播培训考核记录Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IAnchorTrainingService {

    /**
     * 查询主播培训考核记录
     *
     * @param trainingId 主键
     * @return 主播培训考核记录
     */
    AnchorTrainingVo queryById(Long trainingId);

    /**
     * 分页查询主播培训考核记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播培训考核记录分页列表
     */
    TableDataInfo<AnchorTrainingVo> queryPageList(AnchorTrainingBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的主播培训考核记录列表
     *
     * @param bo 查询条件
     * @return 主播培训考核记录列表
     */
    List<AnchorTrainingVo> queryList(AnchorTrainingBo bo);

    /**
     * 新增主播培训考核记录
     *
     * @param bo 主播培训考核记录
     * @return 是否新增成功
     */
    Boolean insertByBo(AnchorTrainingBo bo);

    /**
     * 修改主播培训考核记录
     *
     * @param bo 主播培训考核记录
     * @return 是否修改成功
     */
    Boolean updateByBo(AnchorTrainingBo bo);

    /**
     * 校验并批量删除主播培训考核记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

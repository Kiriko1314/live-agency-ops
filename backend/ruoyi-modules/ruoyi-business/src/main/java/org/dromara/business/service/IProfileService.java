package org.dromara.business.service;

import org.dromara.business.domain.vo.ProfileVo;
import org.dromara.business.domain.bo.ProfileBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 主播合规画像(派生,由t_score_detail汇总)Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IProfileService {

    /**
     * 查询主播合规画像(派生,由t_score_detail汇总)
     *
     * @param anchorId 主键
     * @return 主播合规画像(派生,由t_score_detail汇总)
     */
    ProfileVo queryById(Long anchorId);

    /**
     * 分页查询主播合规画像(派生,由t_score_detail汇总)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播合规画像(派生,由t_score_detail汇总)分页列表
     */
    TableDataInfo<ProfileVo> queryPageList(ProfileBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的主播合规画像(派生,由t_score_detail汇总)列表
     *
     * @param bo 查询条件
     * @return 主播合规画像(派生,由t_score_detail汇总)列表
     */
    List<ProfileVo> queryList(ProfileBo bo);

    /**
     * 新增主播合规画像(派生,由t_score_detail汇总)
     *
     * @param bo 主播合规画像(派生,由t_score_detail汇总)
     * @return 是否新增成功
     */
    Boolean insertByBo(ProfileBo bo);

    /**
     * 修改主播合规画像(派生,由t_score_detail汇总)
     *
     * @param bo 主播合规画像(派生,由t_score_detail汇总)
     * @return 是否修改成功
     */
    Boolean updateByBo(ProfileBo bo);

    /**
     * 校验并批量删除主播合规画像(派生,由t_score_detail汇总)信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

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
import org.dromara.business.domain.bo.ProfileBo;
import org.dromara.business.domain.vo.ProfileVo;
import org.dromara.business.domain.Profile;
import org.dromara.business.mapper.ProfileMapper;
import org.dromara.business.service.IProfileService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 主播合规画像(派生,由t_score_detail汇总)Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ProfileServiceImpl implements IProfileService {

    private final ProfileMapper baseMapper;

    /**
     * 查询主播合规画像(派生,由t_score_detail汇总)
     *
     * @param anchorId 主键
     * @return 主播合规画像(派生,由t_score_detail汇总)
     */
    @Override
    public ProfileVo queryById(Long anchorId){
        return baseMapper.selectVoById(anchorId);
    }

    /**
     * 分页查询主播合规画像(派生,由t_score_detail汇总)列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播合规画像(派生,由t_score_detail汇总)分页列表
     */
    @Override
    public TableDataInfo<ProfileVo> queryPageList(ProfileBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Profile> lqw = buildQueryWrapper(bo);
        Page<ProfileVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的主播合规画像(派生,由t_score_detail汇总)列表
     *
     * @param bo 查询条件
     * @return 主播合规画像(派生,由t_score_detail汇总)列表
     */
    @Override
    public List<ProfileVo> queryList(ProfileBo bo) {
        LambdaQueryWrapper<Profile> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Profile> buildQueryWrapper(ProfileBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Profile> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Profile::getAnchorId);
        lqw.eq(bo.getTotalScore() != null, Profile::getTotalScore, bo.getTotalScore());
        lqw.eq(bo.getDimViolation() != null, Profile::getDimViolation, bo.getDimViolation());
        lqw.eq(bo.getDimRectify() != null, Profile::getDimRectify, bo.getDimRectify());
        lqw.eq(bo.getDimOverturn() != null, Profile::getDimOverturn, bo.getDimOverturn());
        lqw.eq(bo.getUpdatedAt() != null, Profile::getUpdatedAt, bo.getUpdatedAt());
        return lqw;
    }

    /**
     * 新增主播合规画像(派生,由t_score_detail汇总)
     *
     * @param bo 主播合规画像(派生,由t_score_detail汇总)
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ProfileBo bo) {
        Profile add = MapstructUtils.convert(bo, Profile.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setAnchorId(add.getAnchorId());
        }
        return flag;
    }

    /**
     * 修改主播合规画像(派生,由t_score_detail汇总)
     *
     * @param bo 主播合规画像(派生,由t_score_detail汇总)
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ProfileBo bo) {
        Profile update = MapstructUtils.convert(bo, Profile.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Profile entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除主播合规画像(派生,由t_score_detail汇总)信息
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

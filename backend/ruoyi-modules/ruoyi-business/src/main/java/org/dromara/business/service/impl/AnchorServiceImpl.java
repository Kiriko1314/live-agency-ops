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
import org.springframework.transaction.annotation.Transactional;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.business.domain.bo.AnchorBo;
import org.dromara.business.domain.vo.AnchorVo;
import org.dromara.business.domain.Anchor;
import org.dromara.business.domain.Profile;
import org.dromara.business.domain.ScoreDetail;
import org.dromara.business.mapper.AnchorMapper;
import org.dromara.business.mapper.ProfileMapper;
import org.dromara.business.mapper.ScoreDetailMapper;
import org.dromara.business.service.IAnchorService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 主播档案Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AnchorServiceImpl implements IAnchorService {

    private final AnchorMapper baseMapper;
    private final ProfileMapper profileMapper;
    private final ScoreDetailMapper scoreDetailMapper;

    /**
     * 人工调整主播合规分（写入评分明细留痕，分差按 0-100 截断）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long adjustScore(Long anchorId, long delta, String reason) {
        if (delta == 0) {
            throw new ServiceException("调整分值不能为 0");
        }
        if (StringUtils.isBlank(reason)) {
            throw new ServiceException("请填写调分原因");
        }
        Anchor anchor = baseMapper.selectById(anchorId);
        if (anchor == null) {
            throw new ServiceException("主播不存在: " + anchorId);
        }
        long old = anchor.getRiskScore() == null ? 100 : anchor.getRiskScore();
        long next = Math.max(0, Math.min(100, old + delta));
        long actual = next - old;

        // 留痕：实际生效的分差
        ScoreDetail detail = new ScoreDetail();
        detail.setAnchorId(anchorId);
        detail.setEventType("人工调整");
        detail.setDelta(actual);
        scoreDetailMapper.insert(detail);

        Profile profile = profileMapper.selectById(anchorId);
        if (profile == null) {
            profile = new Profile();
            profile.setAnchorId(anchorId);
            profile.setTotalScore(next);
            profile.setDimViolation(100L);
            profile.setDimRectify(100L);
            profile.setDimOverturn(100L);
            profileMapper.insert(profile);
        } else {
            profile.setTotalScore(next);
            profileMapper.updateById(profile);
        }

        anchor.setRiskScore(next);
        baseMapper.updateById(anchor);
        return next;
    }

    /**
     * 查询主播档案
     *
     * @param anchorId 主键
     * @return 主播档案
     */
    @Override
    public AnchorVo queryById(Long anchorId){
        return baseMapper.selectVoById(anchorId);
    }

    /**
     * 分页查询主播档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播档案分页列表
     */
    @Override
    public TableDataInfo<AnchorVo> queryPageList(AnchorBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Anchor> lqw = buildQueryWrapper(bo);
        Page<AnchorVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的主播档案列表
     *
     * @param bo 查询条件
     * @return 主播档案列表
     */
    @Override
    public List<AnchorVo> queryList(AnchorBo bo) {
        LambdaQueryWrapper<Anchor> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Anchor> buildQueryWrapper(AnchorBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Anchor> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Anchor::getAnchorId);
        lqw.like(StringUtils.isNotBlank(bo.getName()), Anchor::getName, bo.getName());
        lqw.eq(bo.getGender() != null, Anchor::getGender, bo.getGender());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), Anchor::getPhone, bo.getPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getPlatform()), Anchor::getPlatform, bo.getPlatform());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), Anchor::getCategory, bo.getCategory());
        lqw.eq(StringUtils.isNotBlank(bo.getLevel()), Anchor::getLevel, bo.getLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getSignStatus()), Anchor::getSignStatus, bo.getSignStatus());
        lqw.eq(bo.getRiskScore() != null, Anchor::getRiskScore, bo.getRiskScore());
        lqw.eq(bo.getCreatedAt() != null, Anchor::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Anchor::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Anchor::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增主播档案
     *
     * @param bo 主播档案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(AnchorBo bo) {
        Anchor add = MapstructUtils.convert(bo, Anchor.class);
        // 新主播初始合规分 100，后续由审查违规 / 整改时效等事件通过评分明细自动扣减
        if (add.getRiskScore() == null) {
            add.setRiskScore(100L);
        }
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setAnchorId(add.getAnchorId());
        }
        return flag;
    }

    /**
     * 修改主播档案
     *
     * @param bo 主播档案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(AnchorBo bo) {
        Anchor update = MapstructUtils.convert(bo, Anchor.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Anchor entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除主播档案信息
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

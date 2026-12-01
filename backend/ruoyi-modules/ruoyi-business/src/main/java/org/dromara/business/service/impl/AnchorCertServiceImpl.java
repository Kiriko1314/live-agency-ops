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
import org.dromara.business.domain.bo.AnchorCertBo;
import org.dromara.business.domain.vo.AnchorCertVo;
import org.dromara.business.domain.AnchorCert;
import org.dromara.business.mapper.AnchorCertMapper;
import org.dromara.business.service.IAnchorCertService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 主播资质证照Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AnchorCertServiceImpl implements IAnchorCertService {

    private final AnchorCertMapper baseMapper;

    /**
     * 查询主播资质证照
     *
     * @param certId 主键
     * @return 主播资质证照
     */
    @Override
    public AnchorCertVo queryById(Long certId){
        return baseMapper.selectVoById(certId);
    }

    /**
     * 分页查询主播资质证照列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播资质证照分页列表
     */
    @Override
    public TableDataInfo<AnchorCertVo> queryPageList(AnchorCertBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AnchorCert> lqw = buildQueryWrapper(bo);
        Page<AnchorCertVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的主播资质证照列表
     *
     * @param bo 查询条件
     * @return 主播资质证照列表
     */
    @Override
    public List<AnchorCertVo> queryList(AnchorCertBo bo) {
        LambdaQueryWrapper<AnchorCert> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AnchorCert> buildQueryWrapper(AnchorCertBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<AnchorCert> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(AnchorCert::getCertId);
        lqw.eq(bo.getAnchorId() != null, AnchorCert::getAnchorId, bo.getAnchorId());
        lqw.eq(StringUtils.isNotBlank(bo.getCertType()), AnchorCert::getCertType, bo.getCertType());
        lqw.eq(StringUtils.isNotBlank(bo.getCertNo()), AnchorCert::getCertNo, bo.getCertNo());
        lqw.eq(bo.getIssueDate() != null, AnchorCert::getIssueDate, bo.getIssueDate());
        lqw.eq(bo.getExpireDate() != null, AnchorCert::getExpireDate, bo.getExpireDate());
        lqw.eq(bo.getRemindFlag() != null, AnchorCert::getRemindFlag, bo.getRemindFlag());
        lqw.eq(bo.getCreatedAt() != null, AnchorCert::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, AnchorCert::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, AnchorCert::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增主播资质证照
     *
     * @param bo 主播资质证照
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(AnchorCertBo bo) {
        AnchorCert add = MapstructUtils.convert(bo, AnchorCert.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCertId(add.getCertId());
        }
        return flag;
    }

    /**
     * 修改主播资质证照
     *
     * @param bo 主播资质证照
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(AnchorCertBo bo) {
        AnchorCert update = MapstructUtils.convert(bo, AnchorCert.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(AnchorCert entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除主播资质证照信息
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

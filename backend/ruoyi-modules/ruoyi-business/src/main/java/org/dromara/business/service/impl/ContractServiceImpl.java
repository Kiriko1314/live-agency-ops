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
import org.dromara.business.domain.bo.ContractBo;
import org.dromara.business.domain.vo.ContractVo;
import org.dromara.business.domain.Contract;
import org.dromara.business.mapper.ContractMapper;
import org.dromara.business.service.IContractService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 主播合同Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ContractServiceImpl implements IContractService {

    private final ContractMapper baseMapper;

    /**
     * 查询主播合同
     *
     * @param contractId 主键
     * @return 主播合同
     */
    @Override
    public ContractVo queryById(Long contractId){
        return baseMapper.selectVoById(contractId);
    }

    /**
     * 分页查询主播合同列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播合同分页列表
     */
    @Override
    public TableDataInfo<ContractVo> queryPageList(ContractBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Contract> lqw = buildQueryWrapper(bo);
        Page<ContractVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的主播合同列表
     *
     * @param bo 查询条件
     * @return 主播合同列表
     */
    @Override
    public List<ContractVo> queryList(ContractBo bo) {
        LambdaQueryWrapper<Contract> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Contract> buildQueryWrapper(ContractBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Contract> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Contract::getContractId);
        lqw.eq(bo.getAnchorId() != null, Contract::getAnchorId, bo.getAnchorId());
        lqw.eq(StringUtils.isNotBlank(bo.getContractNo()), Contract::getContractNo, bo.getContractNo());
        lqw.eq(bo.getStartDate() != null, Contract::getStartDate, bo.getStartDate());
        lqw.eq(bo.getEndDate() != null, Contract::getEndDate, bo.getEndDate());
        lqw.eq(bo.getCommissionRate() != null, Contract::getCommissionRate, bo.getCommissionRate());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Contract::getStatus, bo.getStatus());
        lqw.eq(bo.getCreatedAt() != null, Contract::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Contract::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Contract::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增主播合同
     *
     * @param bo 主播合同
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ContractBo bo) {
        Contract add = MapstructUtils.convert(bo, Contract.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setContractId(add.getContractId());
        }
        return flag;
    }

    /**
     * 修改主播合同
     *
     * @param bo 主播合同
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ContractBo bo) {
        Contract update = MapstructUtils.convert(bo, Contract.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Contract entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除主播合同信息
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

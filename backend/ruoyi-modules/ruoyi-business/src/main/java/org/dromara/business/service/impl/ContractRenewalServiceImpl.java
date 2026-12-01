package org.dromara.business.service.impl;

import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.dromara.business.domain.bo.ContractRenewalBo;
import org.dromara.business.domain.vo.ContractRenewalVo;
import org.dromara.business.domain.ContractRenewal;
import org.dromara.business.domain.Contract;
import org.dromara.business.domain.AlertTriage;
import org.dromara.business.mapper.ContractRenewalMapper;
import org.dromara.business.mapper.ContractMapper;
import org.dromara.business.mapper.AlertTriageMapper;
import org.dromara.business.service.IContractRenewalService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 合同变更/续约记录Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ContractRenewalServiceImpl implements IContractRenewalService {

    private final ContractRenewalMapper baseMapper;
    private final ContractMapper contractMapper;
    private final AlertTriageMapper triageMapper;

    /**
     * 查询合同变更/续约记录
     *
     * @param renewalId 主键
     * @return 合同变更/续约记录
     */
    @Override
    public ContractRenewalVo queryById(Long renewalId){
        return baseMapper.selectVoById(renewalId);
    }

    /**
     * 分页查询合同变更/续约记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 合同变更/续约记录分页列表
     */
    @Override
    public TableDataInfo<ContractRenewalVo> queryPageList(ContractRenewalBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ContractRenewal> lqw = buildQueryWrapper(bo);
        Page<ContractRenewalVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的合同变更/续约记录列表
     *
     * @param bo 查询条件
     * @return 合同变更/续约记录列表
     */
    @Override
    public List<ContractRenewalVo> queryList(ContractRenewalBo bo) {
        LambdaQueryWrapper<ContractRenewal> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ContractRenewal> buildQueryWrapper(ContractRenewalBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ContractRenewal> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(ContractRenewal::getRenewalId);
        lqw.eq(bo.getContractId() != null, ContractRenewal::getContractId, bo.getContractId());
        lqw.eq(StringUtils.isNotBlank(bo.getChangeType()), ContractRenewal::getChangeType, bo.getChangeType());
        lqw.eq(bo.getBeforeRate() != null, ContractRenewal::getBeforeRate, bo.getBeforeRate());
        lqw.eq(bo.getAfterRate() != null, ContractRenewal::getAfterRate, bo.getAfterRate());
        lqw.eq(bo.getEffectiveDate() != null, ContractRenewal::getEffectiveDate, bo.getEffectiveDate());
        lqw.eq(bo.getOperatorId() != null, ContractRenewal::getOperatorId, bo.getOperatorId());
        lqw.eq(bo.getCreatedAt() != null, ContractRenewal::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, ContractRenewal::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, ContractRenewal::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增合同变更/续约记录
     *
     * @param bo 合同变更/续约记录
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(ContractRenewalBo bo) {
        ContractRenewal add = MapstructUtils.convert(bo, ContractRenewal.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setRenewalId(add.getRenewalId());
            // 登记完必须把合同本身改掉，否则这张表就是「写了没人读」的断头表：
            // 38 张业务表里它是孤岛，登记了续约合同到期日照旧、预警照旧报（2026-11-26 自检补全）。
            applyToContract(add);
        }
        return flag;
    }

    /**
     * 变更/续约的落点：回写合同本体 + 消解该合同的到期预警。
     * <p>
     * 口径（写死在此，便于评审时讲清楚）：登记即生效，{@code effective_date} 作为台账日期保留，
     * 不做「到日才生效」的延迟生效——那会让合同佣金率与台账长期不一致，结算口径更难自洽。
     * <ul>
     *   <li>续约：必须给 new_end_date，回写 t_contract.end_date，状态回到「履约中」；</li>
     *   <li>变更：必须给 after_rate，回写 t_contract.commission_rate（佣金率直接喂结算毛利）；</li>
     *   <li>终止：状态置「已终止」。</li>
     * </ul>
     * 三种都会把预警中心里这条合同的 triage 记录置为已闭环，避免「已处理却还在报警」。
     */
    private void applyToContract(ContractRenewal rec) {
        Long contractId = rec.getContractId();
        if (contractId == null) {
            throw new ServiceException("合同变更/续约必须关联到具体合同");
        }
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new ServiceException("关联合同不存在，变更未登记");
        }
        String type = rec.getChangeType() == null ? "" : rec.getChangeType().trim();
        LambdaUpdateWrapper<Contract> update = Wrappers.lambdaUpdate(Contract.class)
            .eq(Contract::getContractId, contractId);
        if ("终止".equals(type)) {
            update.set(Contract::getStatus, "已终止");
        } else if ("续约".equals(type)) {
            if (rec.getNewEndDate() == null) {
                throw new ServiceException("续约必须填写续约后新到期日，否则合同到期日无法回写");
            }
            update.set(Contract::getEndDate, rec.getNewEndDate());
            update.set(Contract::getStatus, "履约中");
            if (rec.getAfterRate() != null) {
                update.set(Contract::getCommissionRate, rec.getAfterRate());
            }
        } else {
            if (rec.getAfterRate() == null) {
                throw new ServiceException("合同变更需填写变更后佣金比例");
            }
            update.set(Contract::getCommissionRate, rec.getAfterRate());
        }
        if (contractMapper.update(null, update) <= 0) {
            throw new ServiceException("合同回写失败，本次变更未生效");
        }
        closeContractAlert(contractId, type);
    }

    /**
     * 消解该合同在预警中心的分诊记录。没有记录就不造——预警是否出现在列表由到期日算出，
     * 登记变更后台账已更新，下次刷新自然不再出现。
     */
    private void closeContractAlert(Long contractId, String type) {
        AlertTriage exist = triageMapper.selectOne(Wrappers.<AlertTriage>lambdaQuery()
            .eq(AlertTriage::getKind, "contract")
            .eq(AlertTriage::getSourceId, contractId)
            .eq(AlertTriage::getDeleted, 0));
        if (exist == null) {
            return;
        }
        // triage_id 建表时没有 auto_increment，一律走 Mapper 更新已有行，不裸 SQL 插入（2026-11-25 事故教训）
        exist.setStatus("closed");
        exist.setNote("合同" + type + "已登记，自动消解");
        triageMapper.updateById(exist);
    }

    /**
     * 修改合同变更/续约记录
     *
     * @param bo 合同变更/续约记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ContractRenewalBo bo) {
        ContractRenewal update = MapstructUtils.convert(bo, ContractRenewal.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ContractRenewal entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除合同变更/续约记录信息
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

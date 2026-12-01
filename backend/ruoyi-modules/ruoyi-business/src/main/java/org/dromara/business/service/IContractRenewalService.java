package org.dromara.business.service;

import org.dromara.business.domain.vo.ContractRenewalVo;
import org.dromara.business.domain.bo.ContractRenewalBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 合同变更/续约记录Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IContractRenewalService {

    /**
     * 查询合同变更/续约记录
     *
     * @param renewalId 主键
     * @return 合同变更/续约记录
     */
    ContractRenewalVo queryById(Long renewalId);

    /**
     * 分页查询合同变更/续约记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 合同变更/续约记录分页列表
     */
    TableDataInfo<ContractRenewalVo> queryPageList(ContractRenewalBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的合同变更/续约记录列表
     *
     * @param bo 查询条件
     * @return 合同变更/续约记录列表
     */
    List<ContractRenewalVo> queryList(ContractRenewalBo bo);

    /**
     * 新增合同变更/续约记录
     *
     * @param bo 合同变更/续约记录
     * @return 是否新增成功
     */
    Boolean insertByBo(ContractRenewalBo bo);

    /**
     * 修改合同变更/续约记录
     *
     * @param bo 合同变更/续约记录
     * @return 是否修改成功
     */
    Boolean updateByBo(ContractRenewalBo bo);

    /**
     * 校验并批量删除合同变更/续约记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

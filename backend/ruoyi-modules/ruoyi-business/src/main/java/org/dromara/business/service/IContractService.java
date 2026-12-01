package org.dromara.business.service;

import org.dromara.business.domain.vo.ContractVo;
import org.dromara.business.domain.bo.ContractBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 主播合同Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IContractService {

    /**
     * 查询主播合同
     *
     * @param contractId 主键
     * @return 主播合同
     */
    ContractVo queryById(Long contractId);

    /**
     * 分页查询主播合同列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播合同分页列表
     */
    TableDataInfo<ContractVo> queryPageList(ContractBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的主播合同列表
     *
     * @param bo 查询条件
     * @return 主播合同列表
     */
    List<ContractVo> queryList(ContractBo bo);

    /**
     * 新增主播合同
     *
     * @param bo 主播合同
     * @return 是否新增成功
     */
    Boolean insertByBo(ContractBo bo);

    /**
     * 修改主播合同
     *
     * @param bo 主播合同
     * @return 是否修改成功
     */
    Boolean updateByBo(ContractBo bo);

    /**
     * 校验并批量删除主播合同信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

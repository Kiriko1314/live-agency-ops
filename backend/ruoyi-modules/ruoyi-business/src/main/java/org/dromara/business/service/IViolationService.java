package org.dromara.business.service;

import org.dromara.business.domain.vo.ViolationVo;
import org.dromara.business.domain.bo.ViolationBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 违规项Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IViolationService {

    /**
     * 查询违规项
     *
     * @param violationId 主键
     * @return 违规项
     */
    ViolationVo queryById(Long violationId);

    /**
     * 分页查询违规项列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 违规项分页列表
     */
    TableDataInfo<ViolationVo> queryPageList(ViolationBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的违规项列表
     *
     * @param bo 查询条件
     * @return 违规项列表
     */
    List<ViolationVo> queryList(ViolationBo bo);

    /**
     * 新增违规项
     *
     * @param bo 违规项
     * @return 是否新增成功
     */
    Boolean insertByBo(ViolationBo bo);

    /**
     * 修改违规项
     *
     * @param bo 违规项
     * @return 是否修改成功
     */
    Boolean updateByBo(ViolationBo bo);

    /**
     * 校验并批量删除违规项信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

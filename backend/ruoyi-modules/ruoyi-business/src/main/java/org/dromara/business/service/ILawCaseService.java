package org.dromara.business.service;

import org.dromara.business.domain.vo.LawCaseVo;
import org.dromara.business.domain.bo.LawCaseBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 处罚案例库Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface ILawCaseService {

    /**
     * 查询处罚案例库
     *
     * @param caseId 主键
     * @return 处罚案例库
     */
    LawCaseVo queryById(Long caseId);

    /**
     * 分页查询处罚案例库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 处罚案例库分页列表
     */
    TableDataInfo<LawCaseVo> queryPageList(LawCaseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的处罚案例库列表
     *
     * @param bo 查询条件
     * @return 处罚案例库列表
     */
    List<LawCaseVo> queryList(LawCaseBo bo);

    /**
     * 新增处罚案例库
     *
     * @param bo 处罚案例库
     * @return 是否新增成功
     */
    Boolean insertByBo(LawCaseBo bo);

    /**
     * 修改处罚案例库
     *
     * @param bo 处罚案例库
     * @return 是否修改成功
     */
    Boolean updateByBo(LawCaseBo bo);

    /**
     * 校验并批量删除处罚案例库信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

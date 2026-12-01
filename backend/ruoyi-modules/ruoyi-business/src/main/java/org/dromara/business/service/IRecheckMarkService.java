package org.dromara.business.service;

import org.dromara.business.domain.vo.RecheckMarkVo;
import org.dromara.business.domain.bo.RecheckMarkBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 复核标注Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IRecheckMarkService {

    /**
     * 查询复核标注
     *
     * @param markId 主键
     * @return 复核标注
     */
    RecheckMarkVo queryById(Long markId);

    /**
     * 分页查询复核标注列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 复核标注分页列表
     */
    TableDataInfo<RecheckMarkVo> queryPageList(RecheckMarkBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的复核标注列表
     *
     * @param bo 查询条件
     * @return 复核标注列表
     */
    List<RecheckMarkVo> queryList(RecheckMarkBo bo);

    /**
     * 新增复核标注
     *
     * @param bo 复核标注
     * @return 是否新增成功
     */
    Boolean insertByBo(RecheckMarkBo bo);

    /**
     * 修改复核标注
     *
     * @param bo 复核标注
     * @return 是否修改成功
     */
    Boolean updateByBo(RecheckMarkBo bo);

    /**
     * 校验并批量删除复核标注信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

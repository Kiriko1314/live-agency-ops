package org.dromara.business.service;

import org.dromara.business.domain.vo.AnchorCertVo;
import org.dromara.business.domain.bo.AnchorCertBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 主播资质证照Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IAnchorCertService {

    /**
     * 查询主播资质证照
     *
     * @param certId 主键
     * @return 主播资质证照
     */
    AnchorCertVo queryById(Long certId);

    /**
     * 分页查询主播资质证照列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播资质证照分页列表
     */
    TableDataInfo<AnchorCertVo> queryPageList(AnchorCertBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的主播资质证照列表
     *
     * @param bo 查询条件
     * @return 主播资质证照列表
     */
    List<AnchorCertVo> queryList(AnchorCertBo bo);

    /**
     * 新增主播资质证照
     *
     * @param bo 主播资质证照
     * @return 是否新增成功
     */
    Boolean insertByBo(AnchorCertBo bo);

    /**
     * 修改主播资质证照
     *
     * @param bo 主播资质证照
     * @return 是否修改成功
     */
    Boolean updateByBo(AnchorCertBo bo);

    /**
     * 校验并批量删除主播资质证照信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}

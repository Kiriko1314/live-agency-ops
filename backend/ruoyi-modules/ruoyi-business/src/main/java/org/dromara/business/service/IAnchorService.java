package org.dromara.business.service;

import org.dromara.business.domain.vo.AnchorVo;
import org.dromara.business.domain.bo.AnchorBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 主播档案Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IAnchorService {

    /**
     * 查询主播档案
     *
     * @param anchorId 主键
     * @return 主播档案
     */
    AnchorVo queryById(Long anchorId);

    /**
     * 分页查询主播档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 主播档案分页列表
     */
    TableDataInfo<AnchorVo> queryPageList(AnchorBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的主播档案列表
     *
     * @param bo 查询条件
     * @return 主播档案列表
     */
    List<AnchorVo> queryList(AnchorBo bo);

    /**
     * 新增主播档案
     *
     * @param bo 主播档案
     * @return 是否新增成功
     */
    Boolean insertByBo(AnchorBo bo);

    /**
     * 修改主播档案
     *
     * @param bo 主播档案
     * @return 是否修改成功
     */
    Boolean updateByBo(AnchorBo bo);

    /**
     * 校验并批量删除主播档案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 人工调整主播合规分
     *
     * @param anchorId 主播ID
     * @param delta    调整分差（正加负减）
     * @param reason   调整原因（必填留痕）
     * @return 调整后的合规分
     */
    Long adjustScore(Long anchorId, long delta, String reason);
}

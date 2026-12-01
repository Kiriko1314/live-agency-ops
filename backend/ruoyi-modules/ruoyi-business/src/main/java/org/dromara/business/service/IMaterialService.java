package org.dromara.business.service;

import org.dromara.business.domain.vo.MaterialVo;
import org.dromara.business.domain.bo.MaterialBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 内容素材Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IMaterialService {

    /**
     * 查询内容素材
     *
     * @param materialId 主键
     * @return 内容素材
     */
    MaterialVo queryById(Long materialId);

    /**
     * 分页查询内容素材列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 内容素材分页列表
     */
    TableDataInfo<MaterialVo> queryPageList(MaterialBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的内容素材列表
     *
     * @param bo 查询条件
     * @return 内容素材列表
     */
    List<MaterialVo> queryList(MaterialBo bo);

    /**
     * 新增内容素材
     *
     * @param bo 内容素材
     * @return 是否新增成功
     */
    Boolean insertByBo(MaterialBo bo);

    /**
     * 修改内容素材
     *
     * @param bo 内容素材
     * @return 是否修改成功
     */
    Boolean updateByBo(MaterialBo bo);

    /**
     * 校验并批量删除内容素材信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 合规自检（operator 送审前）：扫描正文违禁/绝对化用语，写入 self_check_result
     *
     * @param materialId 主键
     * @return 自检结果文案
     */
    String selfCheck(Long materialId);

    /**
     * 送审：置 review_status=待复核 并创建审查任务(t_review_task)，流转至合规复核员
     *
     * @param materialId 主键
     * @return 是否送审成功
     */
    Boolean submit(Long materialId);

    /**
     * 素材归属人视角：最近一次驳回意见（不暴露复核任务域）
     */
    Map<String, Object> lastReject(Long materialId);
}

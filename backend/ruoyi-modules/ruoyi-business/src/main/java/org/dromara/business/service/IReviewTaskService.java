package org.dromara.business.service;

import org.dromara.business.domain.ReviewAction;
import org.dromara.business.domain.ReviewRound;
import org.dromara.business.domain.vo.ReviewTaskVo;
import org.dromara.business.domain.bo.ReviewSubmitBo;
import org.dromara.business.domain.bo.ReviewTaskBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 审查任务Service接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface IReviewTaskService {

    /**
     * 查询审查任务
     *
     * @param taskId 主键
     * @return 审查任务
     */
    ReviewTaskVo queryById(Long taskId);

    /**
     * 分页查询审查任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 审查任务分页列表
     */
    TableDataInfo<ReviewTaskVo> queryPageList(ReviewTaskBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的审查任务列表
     *
     * @param bo 查询条件
     * @return 审查任务列表
     */
    List<ReviewTaskVo> queryList(ReviewTaskBo bo);

    /**
     * 新增审查任务
     *
     * @param bo 审查任务
     * @return 是否新增成功
     */
    Boolean insertByBo(ReviewTaskBo bo);

    /**
     * 修改审查任务
     *
     * @param bo 审查任务
     * @return 是否修改成功
     */
    Boolean updateByBo(ReviewTaskBo bo);

    /**
     * 校验并批量删除审查任务信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 复核员接单：锁定任务到当前用户
     */
    ReviewTaskVo claim(Long taskId);

    /**
     * 暂存整改稿/附件/人工判定（不改变任务状态）
     */
    Map<String, Object> saveDraft(ReviewSubmitBo bo);

    /**
     * 提交复核结论：通过归档 / 驳回整改
     */
    Map<String, Object> submitReview(ReviewSubmitBo bo);

    /**
     * 提交整改稿复审：在同一任务下跑完整五路审查，形成新一轮
     */
    Map<String, Object> revise(ReviewSubmitBo bo);

    /**
     * 任务的全部审查轮次
     */
    List<ReviewRound> rounds(Long taskId);

    /**
     * 复核动作时间线
     */
    List<ReviewAction> actions(Long taskId);

    /**
     * 上传整改附件（本地存储，断网可用）
     */
    Map<String, Object> upload(MultipartFile file);
}

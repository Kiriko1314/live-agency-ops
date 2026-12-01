package org.dromara.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.business.domain.Material;
import org.dromara.business.domain.Rectify;
import org.dromara.business.domain.ReviewAction;
import org.dromara.business.domain.ReviewRound;
import org.dromara.business.domain.ReviewTask;
import org.dromara.business.domain.Violation;
import org.dromara.business.domain.bo.ReviewDecision;
import org.dromara.business.domain.bo.ReviewSubmitBo;
import org.dromara.business.domain.bo.ReviewTaskBo;
import org.dromara.business.domain.vo.ReviewTaskVo;
import org.dromara.business.mapper.MaterialMapper;
import org.dromara.business.mapper.RectifyMapper;
import org.dromara.business.mapper.ReviewActionMapper;
import org.dromara.business.mapper.ReviewRoundMapper;
import org.dromara.business.mapper.ReviewTaskMapper;
import org.dromara.business.mapper.ViolationMapper;
import org.dromara.business.review.engine.ReviewEngine;
import org.dromara.business.service.IReviewTaskService;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 审查任务Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewTaskServiceImpl implements IReviewTaskService {

    /** 复核附件本地目录：离线环境也可访问，由 ruoyi-admin 的 /local/review/** 静态映射对外提供 */
    public static final String REVIEW_UPLOAD_DIR =
        (System.getProperty("user.home") + "/live_agency_review").replace('\\', '/');

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT =
        Set.of("doc", "docx", "pdf", "txt", "png", "jpg", "jpeg", "webp");

    private final ReviewTaskMapper baseMapper;
    private final MaterialMapper materialMapper;
    private final ViolationMapper violationMapper;
    private final RectifyMapper rectifyMapper;
    private final ReviewActionMapper reviewActionMapper;
    private final ReviewRoundMapper reviewRoundMapper;
    private final ReviewEngine reviewEngine;
    private final org.dromara.business.service.ProfileDimService profileDimService;

    /**
     * 查询审查任务
     *
     * @param taskId 主键
     * @return 审查任务
     */
    @Override
    public ReviewTaskVo queryById(Long taskId) {
        return baseMapper.selectVoById(taskId);
    }

    /**
     * 分页查询审查任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 审查任务分页列表
     */
    @Override
    public TableDataInfo<ReviewTaskVo> queryPageList(ReviewTaskBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ReviewTask> lqw = buildQueryWrapper(bo);
        Page<ReviewTaskVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的审查任务列表
     *
     * @param bo 查询条件
     * @return 审查任务列表
     */
    @Override
    public List<ReviewTaskVo> queryList(ReviewTaskBo bo) {
        LambdaQueryWrapper<ReviewTask> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ReviewTask> buildQueryWrapper(ReviewTaskBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ReviewTask> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(ReviewTask::getTaskId);
        lqw.eq(bo.getMaterialId() != null, ReviewTask::getMaterialId, bo.getMaterialId());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), ReviewTask::getStatus, bo.getStatus());
        lqw.eq(bo.getAssigneeId() != null, ReviewTask::getAssigneeId, bo.getAssigneeId());
        lqw.eq(bo.getRiskScore() != null, ReviewTask::getRiskScore, bo.getRiskScore());
        lqw.eq(StringUtils.isNotBlank(bo.getAiAssistStatus()), ReviewTask::getAiAssistStatus, bo.getAiAssistStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getAiSuggestion()), ReviewTask::getAiSuggestion, bo.getAiSuggestion());
        lqw.eq(bo.getCreatedAt() != null, ReviewTask::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, ReviewTask::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, ReviewTask::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增审查任务
     *
     * @param bo 审查任务
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ReviewTaskBo bo) {
        ReviewTask add = MapstructUtils.convert(bo, ReviewTask.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setTaskId(add.getTaskId());
        }
        return flag;
    }

    /**
     * 修改审查任务
     *
     * @param bo 审查任务
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ReviewTaskBo bo) {
        ReviewTask update = MapstructUtils.convert(bo, ReviewTask.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ReviewTask entity) {
        // 通用 CRUD 保留，复核状态流转由 claim/submitReview 负责
    }

    /**
     * 校验并批量删除审查任务信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewTaskVo claim(Long taskId) {
        ReviewTask task = requireTask(taskId);
        if (!"待复核".equals(task.getStatus()) && !"待初审".equals(task.getStatus())) {
            throw new ServiceException("当前任务状态为「" + task.getStatus() + "」，不可接单");
        }
        Long uid = currentUserId();
        if (task.getAssigneeId() != null && !task.getAssigneeId().equals(uid)) {
            throw new ServiceException("任务已由「" + task.getAssigneeName() + "」接单");
        }
        boolean alreadyMine = task.getAssigneeId() != null && task.getAssigneeId().equals(uid);
        ReviewTask upd = new ReviewTask();
        upd.setTaskId(taskId);
        upd.setAssigneeId(uid);
        upd.setAssigneeName(currentUserName());
        if (task.getClaimedAt() == null) {
            upd.setClaimedAt(new Date());
        }
        if ("待初审".equals(task.getStatus())) {
            upd.setStatus("待复核");
        }
        baseMapper.updateById(upd);
        if (!alreadyMine) {
            addAction(task, "接单", currentUserName() + " 接单复核");
        }
        return baseMapper.selectVoById(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveDraft(ReviewSubmitBo bo) {
        ReviewTask task = requireTask(bo.getTaskId());
        if (isClosed(task.getStatus())) {
            throw new ServiceException("任务已完成复核，不能再暂存");
        }
        ReviewTask upd = new ReviewTask();
        upd.setTaskId(task.getTaskId());
        if (task.getAssigneeId() == null) {
            upd.setAssigneeId(currentUserId());
            upd.setAssigneeName(currentUserName());
            upd.setClaimedAt(new Date());
        }
        if (bo.getAttachments() != null) {
            upd.setAttachments(bo.getAttachments());
        }
        if (bo.getDecisions() != null) {
            upd.setHumanChecks(bo.getDecisions());
            applyDecisions(task, parseDecisions(bo.getDecisions()));
        }
        baseMapper.updateById(upd);

        List<String> bits = new ArrayList<>();
        bits.add("任务#" + task.getTaskId() + " 已保存附件/人工判定");
        if (StringUtils.isNotBlank(bo.getAttachments())) {
            bits.add("附件已登记");
        }
        if (StringUtils.isNotBlank(bo.getDecisions())) {
            bits.add("人工判定已保存");
        }
        addAction(task, "保存复核草稿", String.join("；", bits));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("taskId", task.getTaskId());
        out.put("revisedContent", task.getRevisedContent());
        out.put("attachments", bo.getAttachments());
        out.put("humanChecks", bo.getDecisions());
        out.put("savedAt", new Date());
        return out;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitReview(ReviewSubmitBo bo) {
        ReviewTask task = requireTask(bo.getTaskId());
        if (isClosed(task.getStatus())) {
            throw new ServiceException("任务已完成复核，不能重复提交");
        }
        String conclusion = normalizeConclusion(bo.getConclusion());
        if (conclusion == null) {
            throw new ServiceException("请选择复核结论：通过归档 / 驳回整改");
        }
        Material material = materialMapper.selectById(task.getMaterialId());
        if (material == null) {
            throw new ServiceException("审查素材不存在");
        }

        List<Violation> violations = violationMapper.selectList(
            Wrappers.lambdaQuery(Violation.class).eq(Violation::getTaskId, task.getTaskId()));
        Map<Long, ReviewDecision> decisionMap = parseDecisions(bo.getDecisions()).stream()
            .filter(d -> d.getViolationId() != null)
            .collect(Collectors.toMap(ReviewDecision::getViolationId, d -> d, (a, b) -> b));

        long confirmed = 0;
        long falsePositive = 0;
        long undecided = 0;
        for (Violation v : violations) {
            ReviewDecision d = decisionMap.get(v.getViolationId());
            String decision = d == null ? "待确认" : normalizeDecision(d.getDecision());
            if ("确认".equals(decision)) {
                confirmed++;
            } else if ("误报".equals(decision)) {
                falsePositive++;
            } else {
                undecided++;
            }
        }

        String activeContent = StringUtils.isNotBlank(bo.getRevisedContent())
            ? bo.getRevisedContent() : material.getContent();
        boolean revised = !activeContent.equals(material.getContent());
        if ("通过".equals(conclusion)) {
            if (undecided > 0) {
                throw new ServiceException("当前轮还有 " + undecided + " 项命中未判定，请逐条选择「确认/误报」后再归档");
            }
            if (confirmed > 0) {
                throw new ServiceException("当前轮仍有 " + confirmed
                    + " 项「确认违规」，请继续改稿提交复审，或驳回整改");
            }
        } else if (StringUtils.isBlank(bo.getComment())) {
            throw new ServiceException("驳回整改请填写驳回原因");
        }

        Date now = new Date();
        // 1) 记录人工判定（当前轮）
        applyDecisions(task, decisionMap.values().stream().toList());

        // 2) 更新素材：通过时把当前轮正文写回素材并升版本；驳回时保留原稿，等运营修改后重提
        long nextVersion = material.getVersion() == null ? 1L : material.getVersion() + 1;
        material.setReviewStatus("通过".equals(conclusion) ? "已归档" : "已驳回");
        material.setUpdatedAt(now);
        if ("通过".equals(conclusion) && revised) {
            // 交给 @Version 插件按当前版本+1，避免手工改版本导致乐观锁条件错位
            material.setContent(activeContent);
        }
        materialMapper.updateById(material);

        // 3) 更新任务结论
        ReviewTask tUpd = new ReviewTask();
        tUpd.setTaskId(task.getTaskId());
        tUpd.setStatus("通过".equals(conclusion) ? "已归档" : "已驳回");
        tUpd.setConclusion(conclusion);
        tUpd.setReviewComment(bo.getComment());
        tUpd.setReviewedAt(now);
        if (bo.getRiskScore() != null) {
            tUpd.setRiskScore(bo.getRiskScore());
        }
        if (bo.getAttachments() != null) {
            tUpd.setAttachments(bo.getAttachments());
        }
        if (bo.getDecisions() != null) {
            tUpd.setHumanChecks(bo.getDecisions());
        }
        if (task.getAssigneeId() == null) {
            tUpd.setAssigneeId(currentUserId());
            tUpd.setAssigneeName(currentUserName());
            tUpd.setClaimedAt(now);
        }
        baseMapper.updateById(tUpd);
        // 归档/驳回后保留“当前轮正文”；原稿轮次清空 revised_content，避免与素材混淆
        baseMapper.update(null, Wrappers.lambdaUpdate(ReviewTask.class)
            .eq(ReviewTask::getTaskId, task.getTaskId())
            .set(ReviewTask::getRevisedContent, revised ? activeContent : null));

        // 当前轮状态
        if (task.getCurrentRoundId() != null) {
            ReviewRound round = new ReviewRound();
            round.setRoundId(task.getCurrentRoundId());
            round.setStatus("通过".equals(conclusion) ? "已归档" : "已驳回");
            reviewRoundMapper.updateById(round);
        }

        // 4) 整改联动
        int rectifyCreated = 0;
        if ("通过".equals(conclusion)) {
            closeRectifies(material.getMaterialId(), violations);
        } else {
            rectifyCreated = openRectifies(violations, material, decisionMap);
        }

        // 5) 画像维度刷新：本轮人工判定（确认/误报）与整改结项状态都会改变「整改时效 / 复核推翻」
        profileDimService.recalc(material.getOwnerId());

        String detail = "通过归档；确认 " + confirmed + " 项 / 误报 " + falsePositive + " 项"
            + (revised ? "；采用整改稿 v" + nextVersion : "")
            + (StringUtils.isNotBlank(bo.getAttachments()) ? "；附件已归档" : "");
        if ("驳回".equals(conclusion)) {
            detail = "驳回整改；确认 " + confirmed + " 项 / 误报 " + falsePositive + " 项 / 待确认 " + undecided + " 项"
                + "；生成整改任务 " + rectifyCreated + " 项；原因：" + bo.getComment();
        }
        addAction(task, "提交复核", detail);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("taskId", task.getTaskId());
        out.put("conclusion", conclusion);
        out.put("taskStatus", "通过".equals(conclusion) ? "已归档" : "已驳回");
        out.put("materialStatus", material.getReviewStatus());
        out.put("confirmed", confirmed);
        out.put("falsePositive", falsePositive);
        out.put("undecided", undecided);
        out.put("revised", revised);
        out.put("rectifyCreated", rectifyCreated);
        out.put("reviewedAt", now);
        out.put("task", baseMapper.selectVoById(task.getTaskId()));
        return out;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> revise(ReviewSubmitBo bo) {
        ReviewTask task = requireTask(bo.getTaskId());
        if (isClosed(task.getStatus())) {
            throw new ServiceException("任务已完成复核，不能提交整改稿复审");
        }
        if (StringUtils.isBlank(bo.getRevisedContent())) {
            throw new ServiceException("整改稿不能为空");
        }
        ReviewEngine.EngineResult result = reviewEngine.executeRevision(task.getTaskId(), bo.getRevisedContent());
        if (bo.getAttachments() != null) {
            ReviewTask upd = new ReviewTask();
            upd.setTaskId(task.getTaskId());
            upd.setAttachments(bo.getAttachments());
            baseMapper.updateById(upd);
        }
        List<ReviewRound> rounds = reviewRoundMapper.selectList(Wrappers.lambdaQuery(ReviewRound.class)
            .eq(ReviewRound::getTaskId, task.getTaskId())
            .orderByAsc(ReviewRound::getRoundNo));
        ReviewRound latest = rounds.isEmpty() ? null : rounds.get(rounds.size() - 1);
        String detail = latest == null ? "整稿复审完成"
            : "R" + latest.getRoundNo() + " " + latest.getSource() + " · " + latest.getRiskScore()
            + " 分 / " + latest.getViolationCount() + " 处";
        if (!Boolean.TRUE.equals(bo.getSilent())) {
            addAction(task, "提交整改稿复审", detail);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("result", result);
        out.put("task", baseMapper.selectVoById(task.getTaskId()));
        out.put("rounds", rounds);
        return out;
    }

    @Override
    public List<ReviewRound> rounds(Long taskId) {
        return reviewRoundMapper.selectList(Wrappers.lambdaQuery(ReviewRound.class)
            .eq(ReviewRound::getTaskId, taskId)
            .orderByAsc(ReviewRound::getRoundNo));
    }

    @Override
    public List<ReviewAction> actions(Long taskId) {
        return reviewActionMapper.selectList(Wrappers.lambdaQuery(ReviewAction.class)
            .eq(ReviewAction::getTaskId, taskId)
            .orderByAsc(ReviewAction::getActionId));
    }

    @Override
    public Map<String, Object> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请选择要上传的附件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ServiceException("附件不能超过 5MB");
        }
        String original = StringUtils.isBlank(file.getOriginalFilename()) ? "附件" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new ServiceException("仅支持 doc/docx/pdf/txt/png/jpg/jpeg/webp 附件");
        }
        String stored = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path dir = Paths.get(REVIEW_UPLOAD_DIR);
            Files.createDirectories(dir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dir.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            log.error("复核附件保存失败", e);
            throw new ServiceException("附件保存失败，请重试");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("name", original);
        out.put("url", "/local/review/" + stored);
        out.put("size", file.getSize());
        return out;
    }

    /* ================= 内部辅助 ================= */

    private ReviewTask requireTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException("审查任务ID不能为空");
        }
        ReviewTask task = baseMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("审查任务不存在");
        }
        return task;
    }

    private boolean isClosed(String status) {
        return "已归档".equals(status) || "已驳回".equals(status);
    }

    private String normalizeConclusion(String v) {
        if (StringUtils.isBlank(v)) {
            return null;
        }
        String s = v.trim();
        if ("通过".equals(s) || "归档".equals(s) || "pass".equalsIgnoreCase(s)) {
            return "通过";
        }
        if ("驳回".equals(s) || "reject".equalsIgnoreCase(s)) {
            return "驳回";
        }
        return null;
    }

    private String normalizeDecision(String v) {
        if (StringUtils.isBlank(v)) {
            return "待确认";
        }
        String s = v.trim();
        if ("确认".equals(s) || "confirm".equalsIgnoreCase(s)) {
            return "确认";
        }
        if ("误报".equals(s) || "false".equalsIgnoreCase(s) || "ignore".equalsIgnoreCase(s)) {
            return "误报";
        }
        return "待确认";
    }

    private List<ReviewDecision> parseDecisions(String json) {
        if (StringUtils.isBlank(json)) {
            return List.of();
        }
        try {
            List<ReviewDecision> list = JsonUtils.parseArray(json, ReviewDecision.class);
            return list == null ? List.of() : list;
        } catch (Exception e) {
            throw new ServiceException("人工判定数据格式不正确");
        }
    }

    private void applyDecisions(ReviewTask task, List<ReviewDecision> decisions) {
        if (decisions == null || decisions.isEmpty()) {
            return;
        }
        Map<Long, Violation> own = violationMapper.selectList(
                Wrappers.lambdaQuery(Violation.class).eq(Violation::getTaskId, task.getTaskId()))
            .stream().collect(Collectors.toMap(Violation::getViolationId, v -> v, (a, b) -> b));
        Date now = new Date();
        for (ReviewDecision d : decisions) {
            if (d.getViolationId() == null || !own.containsKey(d.getViolationId())) {
                continue;
            }
            Violation upd = new Violation();
            upd.setViolationId(d.getViolationId());
            upd.setHumanResult(normalizeDecision(d.getDecision()));
            upd.setHumanNote(d.getNote());
            upd.setReviewedAt(now);
            violationMapper.updateById(upd);
        }
    }

    private void closeRectifies(Long materialId, List<Violation> current) {
        // 归档时把该素材历次审查产生的整改项一起销项，避免旧一轮整改永远挂起
        List<Long> taskIds = baseMapper.selectList(Wrappers.lambdaQuery(ReviewTask.class)
                .eq(ReviewTask::getMaterialId, materialId))
            .stream().map(ReviewTask::getTaskId).toList();
        List<Long> ids = new ArrayList<>();
        if (current != null) {
            current.forEach(v -> ids.add(v.getViolationId()));
        }
        if (!taskIds.isEmpty()) {
            violationMapper.selectList(Wrappers.lambdaQuery(Violation.class)
                    .in(Violation::getTaskId, taskIds))
                .forEach(v -> ids.add(v.getViolationId()));
        }
        List<Long> distinct = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return;
        }
        rectifyMapper.update(null, Wrappers.lambdaUpdate(Rectify.class)
            .in(Rectify::getViolationId, distinct)
            .eq(Rectify::getDeleted, 0)
            .set(Rectify::getStatus, "已销项")
            // 归档即结项：打上结项时间，画像「整改时效」按这一列判按期
            .set(Rectify::getDoneAt, new Date()));
    }

    private int openRectifies(List<Violation> violations, Material material, Map<Long, ReviewDecision> decisionMap) {
        int created = 0;
        Date deadline = Date.from(Instant.now().plus(3, ChronoUnit.DAYS));
        for (Violation v : violations) {
            ReviewDecision d = decisionMap.get(v.getViolationId());
            String decision = d == null ? "待确认" : normalizeDecision(d.getDecision());
            if ("误报".equals(decision)) {
                continue;
            }
            List<Rectify> exists = rectifyMapper.selectList(Wrappers.lambdaQuery(Rectify.class)
                .eq(Rectify::getViolationId, v.getViolationId())
                .eq(Rectify::getDeleted, 0));
            if (!exists.isEmpty()) {
                Rectify r = exists.get(0);
                // 重新进入整改中：结项时间必须清空。这里不能用 updateById——
                // MyBatis-Plus 会忽略 null 字段，旧的 done_at 会留着继续参与「按期」判定。
                rectifyMapper.update(null, Wrappers.lambdaUpdate(Rectify.class)
                    .eq(Rectify::getRectifyId, r.getRectifyId())
                    .set(Rectify::getOwnerId, material.getOwnerId())
                    .set(Rectify::getDeadline, deadline)
                    .set(Rectify::getStatus, "整改中")
                    .set(Rectify::getDoneAt, null));
            } else {
                Rectify r = new Rectify();
                r.setViolationId(v.getViolationId());
                r.setOwnerId(material.getOwnerId());
                r.setDeadline(deadline);
                r.setStatus("整改中");
                rectifyMapper.insert(r);
            }
            created++;
        }
        return created;
    }

    private void addAction(ReviewTask task, String action, String detail) {
        ReviewAction a = new ReviewAction();
        a.setTaskId(task.getTaskId());
        a.setMaterialId(task.getMaterialId());
        a.setAction(action);
        a.setDetail(detail);
        a.setActorId(currentUserId());
        a.setActorName(currentUserName());
        a.setCreatedAt(new Date());
        a.setDeleted(0L);
        reviewActionMapper.insert(a);
    }

    private Long currentUserId() {
        LoginUser user = LoginHelper.getLoginUser();
        return user == null ? null : user.getUserId();
    }

    private String currentUserName() {
        LoginUser user = LoginHelper.getLoginUser();
        if (user == null) {
            return "系统";
        }
        return StringUtils.isNotBlank(user.getNickname()) ? user.getNickname() : user.getUsername();
    }
}
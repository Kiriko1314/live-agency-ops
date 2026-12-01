package org.dromara.business.review.engine;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.business.domain.*;
import org.dromara.business.mapper.*;
import org.dromara.business.mapper.RulePackMapper;
import org.dromara.business.review.core.*;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审查引擎：编排五路算法（AC自动机/变体还原/SimHash/BM25/加权评分）完成素材审查。
 * 落点：t_violation 违规项、t_score_detail 画像评分、t_review_trace 算法留痕、t_review_task 风险分与状态。
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewEngine {

    private final ReviewTaskMapper reviewTaskMapper;
    private final MaterialMapper materialMapper;
    private final RuleMapper ruleMapper;
    private final VariantMapMapper variantMapMapper;
    private final ViolationMapper violationMapper;
    private final ReviewTraceMapper reviewTraceMapper;
    private final ScoreDetailMapper scoreDetailMapper;
    private final ProfileMapper profileMapper;
    private final AnchorMapper anchorMapper;
    private final LawClauseMapper lawClauseMapper;
    private final LawCaseMapper lawCaseMapper;
    private final RulePackMapper rulePackMapper;
    private final ReviewRoundMapper reviewRoundMapper;

    /** 演示级 SimHash 近重复阈值（海明距离 <= 18 判近重复，64 位指纹约 72% 相似） */
    private static final int SIMHASH_DUP_THRESHOLD = 18;

    /** 单条审查的完整输出；explain 为“可解释审查”证据包（命中位置/定级拆解/条款依据/洗稿对照） */
    public record EngineResult(Long taskId, int riskScore, String riskLevel, int violationCount,
                               List<String> traceSteps, Map<String, Object> explain) {
    }

    /**
     * 执行审查任务。
     * @param taskId 审查任务ID
     * @return 审查结果（风险分/等级/违规数）
     */
    @Transactional(rollbackFor = Exception.class)
    public EngineResult execute(Long taskId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("审查任务不存在: " + taskId);
        }
        Material material = materialMapper.selectById(task.getMaterialId());
        if (material == null) {
            throw new ServiceException("审查素材不存在: " + task.getMaterialId());
        }
        EngineResult result = review(material.getContent(), material.getMaterialId(), material.getOwnerId(), taskId, task, true);
        ensureRound(task, material, material.getContent(), result);
        return result;
    }

    /**
     * 整稿复审：不改变素材正文，在同一任务下对给定正文跑完整五路审查，形成新一轮证据。
     * 归档时再由复核提交把当前轮正文写回素材。
     */
    @Transactional(rollbackFor = Exception.class)
    public EngineResult executeRevision(Long taskId, String content) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("审查任务不存在: " + taskId);
        }
        if ("已归档".equals(task.getStatus()) || "已驳回".equals(task.getStatus())) {
            throw new ServiceException("任务已完成复核，不能再提交整改稿复审");
        }
        Material material = materialMapper.selectById(task.getMaterialId());
        if (material == null) {
            throw new ServiceException("审查素材不存在: " + task.getMaterialId());
        }
        if (content == null || content.isBlank()) {
            throw new ServiceException("整改稿不能为空");
        }
        EngineResult result = review(content, material.getMaterialId(), material.getOwnerId(), taskId, task, true);
        boolean original = content.equals(material.getContent());
        task.setRevisedContent(original ? null : content);
        task.setHumanChecks("[]");
        task.setStatus("待复核");
        reviewTaskMapper.update(null, Wrappers.lambdaUpdate(ReviewTask.class)
            .eq(ReviewTask::getTaskId, taskId)
            .set(ReviewTask::getRevisedContent, original ? null : content)
            .set(ReviewTask::getHumanChecks, "[]")
            .set(ReviewTask::getStatus, "待复核")
            .set(ReviewTask::getRiskScore, result.riskScore()));
        ensureRound(task, material, content, result);
        return result;
    }

    /**
     * 无落库预览：同一套五路算法，只返回结果，不写违规/留痕/评分/任务。
     */
    public EngineResult previewText(String content, Long ownerId, Long materialId) {
        return review(content, materialId, ownerId, 0L, null, false);
    }

    private EngineResult review(String content, Long materialId, Long ownerId, Long taskId, ReviewTask task, boolean persist) {

        long totalStart = System.currentTimeMillis();
        if (persist) {
            // 同一任务重审时，先清理上一次的违规项，避免明细重复堆叠
            violationMapper.delete(new LambdaQueryWrapper<Violation>().eq(Violation::getTaskId, taskId));
        }
        String inputDigest = md5(content);
        List<String> traceSteps = new ArrayList<>();

        // ========== 第 1 路：AC 自动机（直接敏感词命中） ==========
        long t1 = System.currentTimeMillis();
        // 先构建变体归一器：规则词与文本必须走同一套基础归一（全半角/大小写）
        VariantNormalizer normalizer = new VariantNormalizer();
        variantMapMapper.selectList(new LambdaQueryWrapper<VariantMap>()
            .eq(VariantMap::getDeleted, 0)).forEach(v ->
            normalizer.addMapping(v.getVariantForm(), v.getStandardForm()));
        List<Rule> rules = ruleMapper.selectList(new LambdaQueryWrapper<Rule>()
            .eq(Rule::getEnabled, 1).orderByDesc(Rule::getWeight));
        AcAutomaton ac = new AcAutomaton();
        Map<String, Rule> ruleByPattern = new HashMap<>();
        for (Rule r : rules) {
            if (r.getPattern() != null && !r.getPattern().isEmpty()) {
                String normalizedPattern = normalizer.normalizeBase(r.getPattern());
                ac.addPattern(normalizedPattern);
                ruleByPattern.put(normalizedPattern, r);
            }
        }
        ac.build();
        String baseContent = normalizer.normalizeBase(content);
        List<AcAutomaton.Hit> acHits = ac.match(baseContent);
        saveTrace(taskId, "AC自动机", inputDigest, "命中" + acHits.size() + "处", t1, persist);
        traceSteps.add("AC自动机: " + acHits.size() + " 命中");

        // ========== 第 2 路：变体还原（谐音/形近/符号规避写法） ==========
        long t2 = System.currentTimeMillis();
        String normalized = normalizer.normalize(content);
        List<AcAutomaton.Hit> variantHits = ac.match(normalized);
        saveTrace(taskId, "变体还原", inputDigest,
            "映射" + normalizer.mappingCount() + "条,还原后命中" + variantHits.size() + "处", t2, persist);
        traceSteps.add("变体还原: " + variantHits.size() + " 命中");

        // ========== 第 3 路：SimHash（近重复/洗稿检测） ==========
        long t3 = System.currentTimeMillis();
        long fp = mask(SimHash64.fingerprint(content));
        double maxSimilar = 0.0;
        int bestDist = 64;
        Material dupMaterial = null;
        LambdaQueryWrapper<Material> historyQuery = new LambdaQueryWrapper<Material>()
            .eq(Material::getDeleted, 0).isNotNull(Material::getContent);
        if (materialId != null) {
            historyQuery.ne(Material::getMaterialId, materialId);
        }
        List<Material> history = materialMapper.selectList(historyQuery);
        for (Material other : history) {
            long otherFp = mask(SimHash64.fingerprint(other.getContent()));
            int dist = SimHash64.hammingDistance(fp, otherFp);
            // 短文本 SimHash 噪声大：叠加字符二元组重合度（Dice），两者取高
            double dice = bigramContainment(content, other.getContent());
            double sim = Math.max(SimHash64.similarity(fp, otherFp), dice);
            boolean dup = dist <= SIMHASH_DUP_THRESHOLD || dice >= 0.55;
            if (dup && sim > maxSimilar) {
                maxSimilar = sim;
                bestDist = dist;
                dupMaterial = other;
            }
        }
        saveTrace(taskId, "SimHash", inputDigest,
            "指纹比对" + history.size() + "篇,最高相似度" + String.format("%.2f", maxSimilar), t3, persist);
        traceSteps.add("SimHash: 最高相似度 " + String.format("%.0f%%", maxSimilar * 100));

        // ========== 第 4 路：BM25（命中词与文本相关性） ==========
        long t4 = System.currentTimeMillis();
        List<String> hitWords = acHits.stream().map(AcAutomaton.Hit::word).distinct().collect(Collectors.toList());
        hitWords.addAll(variantHits.stream().map(AcAutomaton.Hit::word).distinct().toList());
        Bm25Scorer bm25 = new Bm25Scorer();
        bm25.buildCorpus(history.stream().map(Material::getContent).collect(Collectors.toList()));
        double bm25Score = bm25.score(hitWords, content);
        saveTrace(taskId, "BM25", inputDigest, "相关性得分" + String.format("%.2f", bm25Score), t4, persist);
        traceSteps.add("BM25: 相关性 " + String.format("%.2f", bm25Score));

        // ========== 第 5 路：加权评分（汇总 + 自动分级） ==========
        long t5 = System.currentTimeMillis();
        String maxSeverity = acHits.stream()
            .map(h -> ruleByPattern.get(h.word()))
            .filter(Objects::nonNull).map(Rule::getSeverity)
            .max(Comparator.comparingInt(this::severityWeight)).orElse("低");
        RiskGrader.RiskResult risk = new RiskGrader().grade(
            acHits.size(), variantHits.size(), maxSimilar, bm25Score, maxSeverity);
        saveTrace(taskId, "加权评分", inputDigest,
            "风险分" + risk.score() + "/" + risk.level(), t5, persist);
        traceSteps.add("加权评分: " + risk.score() + " 分/" + risk.level());

        // ========== 落库：违规项 + 可解释证据（命中原文位置） ==========
        List<VariantMap> mappings = variantMapMapper.selectList(new LambdaQueryWrapper<VariantMap>()
            .eq(VariantMap::getDeleted, 0));
        Map<Long, String> packNames = new HashMap<>();
        rulePackMapper.selectList(new LambdaQueryWrapper<RulePack>().eq(RulePack::getDeleted, 0))
            .forEach(p -> packNames.put(p.getPackId(), p.getPackName()));
        List<Map<String, Object>> explainHits = new ArrayList<>();
        Set<String> reportedWords = new HashSet<>();
        for (AcAutomaton.Hit h : acHits) {
            if (reportedWords.add(h.word())) {
                if (persist) insertViolation(taskId, content, h, ruleByPattern.get(h.word()), "AC自动机");
                Map<String, Object> hit = hitExplain(content, h.start(), h.end(), h.word(),
                    ruleByPattern.get(h.word()), "AC自动机", packNames);
                explainHits.add(hit);
            }
        }
        for (AcAutomaton.Hit h : variantHits) {
            // 同一个词 AC 已报过就不再重复报；只有变体还原后新增的词才记为变体来源
            if (reportedWords.add(h.word())) {
                if (persist) insertViolation(taskId, normalized, h, ruleByPattern.get(h.word()), "变体还原");
                int[] span = findOriginalSpan(content, h.word(), mappings);
                Map<String, Object> hit = span == null
                    ? hitExplain(content, 0, 0, h.word(), ruleByPattern.get(h.word()), "变体还原", packNames)
                    : hitExplain(content, span[0], span[1], h.word(), ruleByPattern.get(h.word()), "变体还原", packNames);
                List<String> variants = new ArrayList<>();
                for (VariantMap v : mappings) {
                    if (h.word().equals(v.getStandardForm()) && content.contains(v.getVariantForm())) {
                        variants.add(v.getVariantForm());
                    }
                }
                hit.put("variants", variants.stream().distinct().toList());
                explainHits.add(hit);
            }
        }
        if (dupMaterial != null) {
            Violation v = new Violation();
            v.setTaskId(taskId);
            v.setSnippet("与素材#" + dupMaterial.getMaterialId() + " 近重复(相似度"
                + String.format("%.0f%%", maxSimilar * 100) + ")");
            v.setType("SimHash");
            v.setSeverity("中");
            v.setSimhash(fp);
            if (persist) {
                violationMapper.insert(v);
            }
        }

        // ========== 落库：画像评分 + 任务状态 ==========
        if (persist) {
            Long alreadyScored = scoreDetailMapper.selectCount(new LambdaQueryWrapper<ScoreDetail>()
                .eq(ScoreDetail::getSourceId, taskId)
                .eq(ScoreDetail::getEventType, "审查违规扣分"));
            if (risk.score() > 0 && (alreadyScored == null || alreadyScored == 0)) {
                ScoreDetail detail = new ScoreDetail();
                detail.setAnchorId(ownerId);
                detail.setEventType("审查违规扣分");
                detail.setDelta((long) (-risk.score() / 10));
                detail.setSourceId(taskId);
                scoreDetailMapper.insert(detail);
                // 扣分同步回写画像总分、内容违规维度与主播合规分，保证卡片分数与审查记录一致
                applyScore(ownerId, detail.getDelta(), true);
            }
            if (task != null) {
                task.setRiskScore((long) risk.score());
                // 系统审查只负责出证据与分数，是否归档必须由复核员人工提交结论
                task.setStatus("待复核");
                reviewTaskMapper.updateById(task);
            }
        }

        traceSteps.add("总耗时 " + (System.currentTimeMillis() - totalStart) + "ms");
        int violationCount = reportedWords.size() + (dupMaterial != null ? 1 : 0);

        // ========== 可解释证据包 ==========
        Map<String, Object> explain = new LinkedHashMap<>();
        explain.put("text", content);
        explain.put("hits", explainHits);
        explain.put("scoreParts", scoreParts(acHits.size(), variantHits.size(), maxSimilar, bm25Score, maxSeverity, risk.score()));
        explain.put("profileDelta", -(risk.score() / 10));
        Anchor owner = ownerId == null ? null : anchorMapper.selectById(ownerId);
        explain.put("clauses", clauseEvidence(reportedWords, owner == null ? null : owner.getCategory()));
        if (dupMaterial != null) {
            Map<String, Object> similar = new LinkedHashMap<>();
            similar.put("materialId", dupMaterial.getMaterialId());
            similar.put("type", dupMaterial.getType());
            similar.put("content", dupMaterial.getContent());
            similar.put("similarity", Math.round(maxSimilar * 1000) / 10.0);
            similar.put("hamming", bestDist);
            explain.put("similar", similar);
        }
        return new EngineResult(taskId, risk.score(), risk.level(), violationCount, traceSteps, explain);
    }

    /**
     * 按素材ID直接审查：没有审查任务时自动建任务，不要求用户先送审。
     */
    @Transactional(rollbackFor = Exception.class)
    public EngineResult executeMaterial(Long materialId) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new ServiceException("素材不存在: " + materialId);
        }
        if (material.getContent() == null || material.getContent().isBlank()) {
            throw new ServiceException("该素材没有可审查的文本内容（图片/视频请先转写为文字）");
        }
        ReviewTask task = reviewTaskMapper.selectOne(new LambdaQueryWrapper<ReviewTask>()
            .eq(ReviewTask::getMaterialId, materialId)
            .orderByDesc(ReviewTask::getTaskId)
            .last("limit 1"));
        if (task == null || "已归档".equals(task.getStatus()) || "已驳回".equals(task.getStatus())) {
            // 已完结/已驳回的旧任务保留历史；重新送审必须生成新一轮任务
            task = new ReviewTask();
            task.setMaterialId(materialId);
            task.setStatus("待初审");
            task.setAiAssistStatus("未启用");
            reviewTaskMapper.insert(task);
        }
        material.setReviewStatus("审查中");
        materialMapper.updateById(material);
        EngineResult result = execute(task.getTaskId());
        material.setReviewStatus("待复核");
        materialMapper.updateById(material);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public EngineResult executeText(String content, Long ownerId) {
        Material material = new Material();
        material.setOwnerId(ownerId);
        material.setType("口播脚本");
        material.setContent(content);
        material.setVersion(1L);
        material.setReviewStatus("审查中");
        materialMapper.insert(material);

        ReviewTask task = new ReviewTask();
        task.setMaterialId(material.getMaterialId());
        task.setStatus("待初审");
        task.setAiAssistStatus("未启用");
        reviewTaskMapper.insert(task);

        EngineResult result = execute(task.getTaskId());
        material.setReviewStatus("待复核");
        materialMapper.updateById(material);
        return result;
    }

    /**
     * 保证任务有一个“当前轮”：同一正文重复跑只更新当前轮，改稿则生成新轮次并妥善保留历史轮。
     */
    private void ensureRound(ReviewTask task, Material material, String content, EngineResult result) {
        ReviewRound latest = reviewRoundMapper.selectOne(new LambdaQueryWrapper<ReviewRound>()
            .eq(ReviewRound::getTaskId, task.getTaskId())
            .orderByDesc(ReviewRound::getRoundNo)
            .last("limit 1"));
        ReviewRound round;
        boolean isNew = latest == null || !content.equals(latest.getContent());
        if (isNew) {
            if (latest != null) {
                ReviewRound hist = new ReviewRound();
                hist.setRoundId(latest.getRoundId());
                hist.setStatus("历史");
                reviewRoundMapper.updateById(hist);
            }
            round = new ReviewRound();
            round.setTaskId(task.getTaskId());
            round.setMaterialId(material.getMaterialId());
            round.setRoundNo(latest == null ? 1 : latest.getRoundNo() + 1);
            round.setSource(content.equals(material.getContent()) ? "原稿" : "整改稿");
            round.setContent(content);
            round.setCreatedAt(new Date());
            round.setDeleted(0L);
            LoginUser user = LoginHelper.getLoginUser();
            if (user != null) {
                round.setActorId(user.getUserId());
                round.setActorName(user.getUsername());
            }
        } else {
            round = latest;
        }
        round.setRiskScore(result.riskScore());
        round.setRiskLevel(result.riskLevel());
        round.setViolationCount(result.violationCount());
        round.setStatus("当前");
        if (isNew) {
            reviewRoundMapper.insert(round);
        } else {
            reviewRoundMapper.updateById(round);
        }
        task.setCurrentRoundId(round.getRoundId());
        task.setStatus("待复核");
        reviewTaskMapper.updateById(task);
    }

    private void insertViolation(Long taskId, String sourceText, AcAutomaton.Hit hit, Rule rule, String algo) {
        Violation v = new Violation();
        v.setTaskId(taskId);
        int s = Math.max(0, hit.start());
        int e = Math.min(sourceText.length(), hit.end());
        v.setSnippet(sourceText.substring(s, e));
        v.setType(algo);
        v.setSeverity(rule != null ? rule.getSeverity() : "低");
        v.setClauseId(rule != null ? rule.getRuleId() : null);
        violationMapper.insert(v);
    }

    /**
     * 将分差应用到画像总分/维度分与主播合规分（0-100 截断）。
     * @param dimViolation true 时同步扣减内容违规维度
     */
    private void applyScore(Long anchorId, long delta, boolean dimViolation) {
        if (anchorId == null || delta == 0) {
            return;
        }
        Profile profile = profileMapper.selectById(anchorId);
        if (profile == null) {
            profile = new Profile();
            profile.setAnchorId(anchorId);
            profile.setTotalScore(clampScore(100 + delta));
            profile.setDimViolation(clampScore(100 + (dimViolation ? delta : 0)));
            profile.setDimRectify(100L);
            profile.setDimOverturn(100L);
            profileMapper.insert(profile);
        } else {
            profile.setTotalScore(clampScore((profile.getTotalScore() == null ? 100 : profile.getTotalScore()) + delta));
            if (dimViolation) {
                profile.setDimViolation(clampScore((profile.getDimViolation() == null ? 100 : profile.getDimViolation()) + delta));
            }
            profileMapper.updateById(profile);
        }
        Anchor anchor = anchorMapper.selectById(anchorId);
        if (anchor != null) {
            long base = anchor.getRiskScore() == null ? 100 : anchor.getRiskScore();
            anchor.setRiskScore(clampScore(base + delta));
            anchorMapper.updateById(anchor);
        }
    }

    private long clampScore(long v) {
        return Math.max(0, Math.min(100, v));
    }

    private void saveTrace(Long taskId, String step, String input, String output, long stepStart, boolean persist) {
        if (!persist) {
            return;
        }
        ReviewTrace trace = new ReviewTrace();
        trace.setTaskId(taskId);
        trace.setStep(step);
        trace.setInputDigest(input);
        String out = output == null ? "" : output;
        trace.setOutputDigest(out.length() > 200 ? out.substring(0, 200) : out);
        trace.setElapsedMs((long) (System.currentTimeMillis() - stepStart));
        reviewTraceMapper.insert(trace);
    }

    /** 命中证据：原文位置 + 规则/规则包/严重级 */
    private Map<String, Object> hitExplain(String content, int start, int end, String word,
                                           Rule rule, String source, Map<Long, String> packNames) {
        int s = Math.max(0, Math.min(start, content.length()));
        int e = Math.max(s, Math.min(end, content.length()));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("raw", content.substring(s, e));
        m.put("start", s);
        m.put("end", e);
        m.put("word", word);
        m.put("rule", rule != null ? rule.getPattern() : word);
        m.put("severity", rule != null ? rule.getSeverity() : "低");
        m.put("source", source);
        m.put("pack", rule != null ? packNames.getOrDefault(rule.getPackId(), "规则库") : "规则库");
        return m;
    }

    /** 变体命中回原文定位：优先找原文里的变体写法，其次找标准写法 */
    private int[] findOriginalSpan(String content, String standard, List<VariantMap> mappings) {
        for (VariantMap v : mappings) {
            if (standard.equals(v.getStandardForm()) && content.contains(v.getVariantForm())) {
                int i = content.indexOf(v.getVariantForm());
                return new int[]{i, i + v.getVariantForm().length()};
            }
        }
        int i = content.indexOf(standard);
        return i >= 0 ? new int[]{i, i + standard.length()} : null;
    }

    /** 定级拆解：四路贡献 + 严重级倍率，与 RiskGrader 公式保持一致 */
    private List<Map<String, Object>> scoreParts(int acCount, int varCount, double sim, double bm25,
                                                 String maxSeverity, int total) {
        int sevW = severityWeight(maxSeverity);
        double sAc = Math.min(acCount, 5) / 5.0;
        double sVar = Math.min(varCount, 5) / 5.0;
        double sSim = Math.min(Math.max(sim, 0.0), 1.0);
        double sBm = Math.min(bm25, 8.0) / 8.0;
        List<Map<String, Object>> parts = new ArrayList<>();
        parts.add(scorePart("规则直接命中", "AC自动机", acCount + " 处", sAc * 0.35 * sevW * 100, sevW));
        parts.add(scorePart("变体还原命中", "变体还原", varCount + " 处", sVar * 0.30 * sevW * 100, sevW));
        parts.add(scorePart("近重复相似", "SimHash", String.format("%.0f%%", sSim * 100), sSim * 0.15 * sevW * 100, sevW));
        parts.add(scorePart("词面相关性", "BM25", String.format("%.2f", bm25), sBm * 0.20 * sevW * 100, sevW));
        double raw = parts.stream().mapToDouble(p -> (double) p.get("value")).sum();
        parts.forEach(p -> {
            p.put("total", total);
            p.put("rawTotal", Math.round(raw * 10) / 10.0);
        });
        return parts;
    }

    private Map<String, Object> scorePart(String name, String algo, String detail, double value, int sevW) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("algo", algo);
        m.put("detail", detail);
        m.put("value", Math.round(value * 10) / 10.0);
        m.put("sevW", sevW);
        return m;
    }

    /** 条款依据：按命中词的概念桶映射法条，再按主播类目加权 */
    private List<Map<String, Object>> clauseEvidence(Set<String> words, String category) {
        double medicalW = 0, absoluteW = 0, diversionW = 0, fakeW = 0, priceW = 0;
        List<String> medicalWords = new ArrayList<>(), absoluteWords = new ArrayList<>(),
            diversionWords = new ArrayList<>(), fakeWords = new ArrayList<>(), priceWords = new ArrayList<>();
        for (String w : words) {
            String lower = w.toLowerCase();
            if (containsAny(lower, "根治", "治愈", "治疗", "疗效", "药效", "特效", "抗癌", "防癌", "降血", "降糖",
                "降脂", "降尿", "消炎", "杀菌", "排毒", "祛斑", "生发", "助眠", "免疫", "修复受损", "医美", "药妆",
                "处方", "副作用", "包治", "疾病", "医药", "医疗器械")) {
                medicalW += 1; medicalWords.add(w);
            }
            if (containsAny(lower, "最好", "最佳", "最强", "最有效", "最低", "第一", "顶级", "100%", "极致", "唯一",
                "独家", "王牌", "国家级", "最高级", "史上")) {
                absoluteW += 1; absoluteWords.add(w);
            }
            if (containsAny(lower, "加微信", "加v", "加vx", "私信", "私我", "私下", "转账", "站外", "红包", "微信")) {
                diversionW += 1; diversionWords.add(w);
            }
            if (containsAny(lower, "保本", "稳赚", "虚假", "刷单", "刷好评", "返现", "好评", "销量", "数据", "欺骗")) {
                fakeW += 1; fakeWords.add(w);
            }
            if (containsAny(lower, "最低价", "全网最低", "史上最低", "价格", "原价", "秒杀")) {
                priceW += 1; priceWords.add(w);
            }
        }
        boolean food = category != null && (category.contains("食品") || category.contains("零食") || category.contains("生鲜"));
        boolean beauty = category != null && (category.contains("美妆") || category.contains("护肤") || category.contains("个护"));
        Map<Long, Double> score = new LinkedHashMap<>();
        Map<Long, List<String>> wordsByClause = new LinkedHashMap<>();
        addClause(score, wordsByClause, 2L, medicalW * 3, medicalWords);
        addClause(score, wordsByClause, 13L, medicalW * 2, medicalWords);
        addClause(score, wordsByClause, 15L, medicalW * 1, medicalWords);
        addClause(score, wordsByClause, 8L, medicalW * (food ? 3 : 1) + (food ? 2 : 0), medicalWords);
        addClause(score, wordsByClause, 9L, medicalW * (beauty ? 3 : 1) + (beauty ? 2 : 0), medicalWords);
        addClause(score, wordsByClause, 1L, absoluteW * 3, absoluteWords);
        addClause(score, wordsByClause, 3L, absoluteW + fakeW * 2, merge(absoluteWords, fakeWords));
        addClause(score, wordsByClause, 4L, fakeW * 2 + diversionW, merge(fakeWords, diversionWords));
        addClause(score, wordsByClause, 5L, fakeW * 2 + diversionW, merge(fakeWords, diversionWords));
        addClause(score, wordsByClause, 7L, diversionW * 2 + fakeW * 2, merge(diversionWords, fakeWords));
        addClause(score, wordsByClause, 6L, diversionW * 2, diversionWords);
        addClause(score, wordsByClause, 10L, priceW * 2 + fakeW, merge(priceWords, fakeWords));
        addClause(score, wordsByClause, 14L, priceW * 2, priceWords);
        if (score.isEmpty()) {
            return List.of();
        }
        List<Long> topIds = score.entrySet().stream()
            .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
            .limit(3).map(Map.Entry::getKey).toList();
        List<LawClause> clauses = lawClauseMapper.selectBatchIds(topIds);
        Map<Long, LawClause> byId = new HashMap<>();
        clauses.forEach(c -> byId.put(c.getClauseId(), c));
        Map<Long, LawCase> caseByClause = new HashMap<>();
        if (!topIds.isEmpty()) {
            lawCaseMapper.selectList(new LambdaQueryWrapper<LawCase>()
                    .in(LawCase::getClauseId, topIds).eq(LawCase::getDeleted, 0))
                .forEach(c -> caseByClause.putIfAbsent(c.getClauseId(), c));
        }
        double max = score.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Long id : topIds) {
            LawClause c = byId.get(id);
            if (c == null) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("clauseId", id);
            m.put("lawName", c.getLawName());
            m.put("articleNo", c.getArticleNo());
            m.put("fullText", c.getFullText());
            m.put("category", c.getCategory());
            m.put("score", Math.round(score.get(id) * 10) / 10.0);
            m.put("match", Math.round(score.get(id) * 100.0 / max));
            m.put("words", wordsByClause.getOrDefault(id, List.of()));
            LawCase lc = caseByClause.get(id);
            if (lc != null) {
                Map<String, Object> cm = new LinkedHashMap<>();
                cm.put("authority", lc.getAuthority());
                cm.put("docNo", lc.getPenaltyDocNo());
                cm.put("summary", lc.getSummary());
                cm.put("date", lc.getPublishDate());
                m.put("case", cm);
            }
            out.add(m);
        }
        return out;
    }

    private void addClause(Map<Long, Double> score, Map<Long, List<String>> wordsByClause,
                           Long id, double w, List<String> words) {
        if (w <= 0) {
            return;
        }
        score.merge(id, w, Double::sum);
        List<String> list = wordsByClause.computeIfAbsent(id, k -> new ArrayList<>());
        for (String wd : words) {
            if (!list.contains(wd)) {
                list.add(wd);
            }
        }
    }

    private List<String> merge(List<String> a, List<String> b) {
        List<String> out = new ArrayList<>(a);
        for (String s : b) {
            if (!out.contains(s)) {
                out.add(s);
            }
        }
        return out;
    }

    private boolean containsAny(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    /** 字符二元组覆盖率：短文本做 SimHash 噪声大，用“短文本被长文本覆盖的比例”识别加前缀/拼接式洗稿 */
    private double bigramContainment(String a, String b) {
        if (a == null || b == null || a.length() < 2 || b.length() < 2) {
            return 0;
        }
        Set<String> sa = new HashSet<>();
        Set<String> sb = new HashSet<>();
        for (int i = 0; i < a.length() - 1; i++) {
            sa.add(a.substring(i, i + 2));
        }
        for (int i = 0; i < b.length() - 1; i++) {
            sb.add(b.substring(i, i + 2));
        }
        int inter = 0;
        for (String g : sa) {
            if (sb.contains(g)) {
                inter++;
            }
        }
        return Math.max((double) inter / sa.size(), (double) inter / sb.size());
    }

    /** 变体试炼：把任意输入归一化，并列出命中的变体映射 */
    public Map<String, Object> restore(String text) {
        List<VariantMap> mappings = variantMapMapper.selectList(new LambdaQueryWrapper<VariantMap>()
            .eq(VariantMap::getDeleted, 0));
        VariantNormalizer normalizer = new VariantNormalizer();
        mappings.forEach(v -> normalizer.addMapping(v.getVariantForm(), v.getStandardForm()));
        List<Map<String, Object>> hits = new ArrayList<>();
        for (VariantMap v : mappings) {
            if (text != null && text.contains(v.getVariantForm())) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("from", v.getVariantForm());
                m.put("to", v.getStandardForm());
                hits.add(m);
            }
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("normalized", normalizer.normalize(text == null ? "" : text));
        data.put("hits", hits);
        return data;
    }

    private int severityWeight(String severity) {
        return switch (severity == null ? "低" : severity) {
            case "高" -> 3;
            case "中" -> 2;
            default -> 1;
        };
    }

    /** 符号位掩码：DB 的 simhash 是 unsigned bigint，mask 后恒为正，海明距离比较时两边同步 mask */
    private static long mask(long fingerprint) {
        return fingerprint & 0x7FFFFFFFFFFFFFFFL;
    }

    private static String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(s.hashCode());
        }
    }
}

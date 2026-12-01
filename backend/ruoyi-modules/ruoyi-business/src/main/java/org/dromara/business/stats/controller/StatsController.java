package org.dromara.business.stats.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.dromara.business.domain.*;
import org.dromara.business.mapper.*;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.domain.dto.RoleDTO;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 运营统计聚合接口：工作台首页 / 报告看板的大屏数据
 *
 * @author zhaohaibo
 * @date 2026-11-09
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/stats")
public class StatsController extends BaseController {

    private final AnchorMapper anchorMapper;
    private final ContractMapper contractMapper;
    private final OrderMapper orderMapper;
    private final ReviewTaskMapper reviewTaskMapper;
    private final ViolationMapper violationMapper;
    private final RectifyMapper rectifyMapper;
    private final MaterialMapper materialMapper;
    private final AnchorCertMapper anchorCertMapper;
    private final GoodsPrecheckMapper goodsPrecheckMapper;
    private final OrderGoodsMapper orderGoodsMapper;
    private final ScheduleMapper scheduleMapper;
    private final StudioMapper studioMapper;
    private final ReviewTraceMapper reviewTraceMapper;
    private final ClientMapper clientMapper;
    private final RuleMapper ruleMapper;
    private final LawClauseMapper lawClauseMapper;
    private final LawCaseMapper lawCaseMapper;
    private final OperLogLiteMapper operLogLiteMapper;

    /**
     * 首页工作台：三支柱总览指标
     */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();

        // 管人：主播与合同
        long anchorTotal = anchorMapper.selectCount(new LambdaQueryWrapper<Anchor>().eq(Anchor::getDeleted, 0));
        long contractActive = contractMapper.selectCount(new LambdaQueryWrapper<Contract>()
            .eq(Contract::getDeleted, 0).eq(Contract::getStatus, "履约中"));
        data.put("anchorTotal", anchorTotal);
        data.put("contractActive", contractActive);

        // 管事：商单与素材
        long orderTotal = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0));
        long materialTotal = materialMapper.selectCount(new LambdaQueryWrapper<Material>().eq(Material::getDeleted, 0));
        data.put("orderTotal", orderTotal);
        data.put("materialTotal", materialTotal);

        // 管合规：审查任务与风险
        long taskTotal = reviewTaskMapper.selectCount(new LambdaQueryWrapper<ReviewTask>().eq(ReviewTask::getDeleted, 0));
        long taskPending = reviewTaskMapper.selectCount(new LambdaQueryWrapper<ReviewTask>()
            .eq(ReviewTask::getDeleted, 0).in(ReviewTask::getStatus, "待初审", "待复核", "待审批"));
        long violationTotal = violationMapper.selectCount(new LambdaQueryWrapper<Violation>().eq(Violation::getDeleted, 0));
        data.put("taskTotal", taskTotal);
        data.put("taskPending", taskPending);
        data.put("violationTotal", violationTotal);

        // 风险分布：按任务等级
        List<ReviewTask> tasks = reviewTaskMapper.selectList(new LambdaQueryWrapper<ReviewTask>()
            .eq(ReviewTask::getDeleted, 0).isNotNull(ReviewTask::getRiskScore));
        Map<String, Long> riskDist = tasks.stream().collect(Collectors.groupingBy(
            t -> t.getRiskScore() >= 85 ? "严重" : t.getRiskScore() >= 60 ? "高" : t.getRiskScore() >= 30 ? "中" : "低",
            Collectors.counting()));
        data.put("riskDist", riskDist);
        data.put("reviewedTaskCount", tasks.size());

        // 整改及时率：已完成 / 全部整改
        long rectifyDone = rectifyMapper.selectCount(new LambdaQueryWrapper<Rectify>().eq(Rectify::getDeleted, 0).eq(Rectify::getStatus, "已完成"));
        long rectifyTotal = rectifyMapper.selectCount(new LambdaQueryWrapper<Rectify>().eq(Rectify::getDeleted, 0));
        data.put("rectifyDone", rectifyDone);
        data.put("rectifyTotal", rectifyTotal);

        return R.ok(data);
    }

    /**
     * 角色驾驶舱：管理员 / 运营经理 / 内容操作员 / 合规复核员 各自一个入口
     */
    @GetMapping("/cockpit")
    public R<Map<String, Object>> cockpit() {
        String variant = resolveVariant();
        Map<String, Object> data = new HashMap<>();
        data.put("variant", variant);
        data.put("generatedAt", new SimpleDateFormat("HH:mm").format(new Date()));

        List<Anchor> anchors = anchorMapper.selectList(new LambdaQueryWrapper<Anchor>().eq(Anchor::getDeleted, 0));
        Map<Long, Anchor> anchorMap = anchors.stream().collect(Collectors.toMap(Anchor::getAnchorId, a -> a, (a, b) -> a));
        long anchorActive = anchors.stream().filter(a -> "已签约".equals(a.getSignStatus())).count();

        List<Contract> contracts = contractMapper.selectList(new LambdaQueryWrapper<Contract>().eq(Contract::getDeleted, 0));
        List<Map<String, Object>> contractItems = contracts.stream().map(c -> {
            long days = daysUntil(c.getEndDate());
            Map<String, Object> m = new HashMap<>();
            Anchor a = anchorMap.get(c.getAnchorId());
            m.put("contractId", c.getContractId());
            m.put("contractNo", c.getContractNo());
            m.put("anchorName", a == null ? "未关联主播" : a.getName());
            m.put("category", a == null ? "" : a.getCategory());
            m.put("endDate", fmtDate(c.getEndDate()));
            m.put("daysLeft", days);
            m.put("state", days < 0 ? "已到期" : days <= 60 ? "即将到期" : "履约中");
            return m;
        }).sorted(Comparator.comparingLong(m -> (Long) m.get("daysLeft"))).collect(Collectors.toList());
        long contractActive = contractItems.stream()
            .filter(m -> ((Long) m.get("daysLeft")) >= 0).count();
        long contractDue = contractItems.stream()
            .filter(m -> ((Long) m.get("daysLeft")) >= 0 && ((Long) m.get("daysLeft")) <= 60).count();

        List<AnchorCert> certs = anchorCertMapper.selectList(new LambdaQueryWrapper<AnchorCert>()
            .eq(AnchorCert::getDeleted, 0).orderByAsc(AnchorCert::getExpireDate));
        List<Map<String, Object>> certItems = certs.stream().map(c -> {
            long days = daysUntil(c.getExpireDate());
            Map<String, Object> m = new HashMap<>();
            Anchor a = anchorMap.get(c.getAnchorId());
            m.put("certId", c.getCertId());
            m.put("anchorName", a == null ? "未关联主播" : a.getName());
            m.put("category", a == null ? "" : a.getCategory());
            m.put("level", a == null ? "" : a.getLevel());
            m.put("certType", c.getCertType());
            m.put("certNo", c.getCertNo());
            m.put("expireDate", fmtDate(c.getExpireDate()));
            m.put("daysLeft", days);
            m.put("state", days < 0 ? "已过期" : days <= 60 ? "即将到期" : "有效");
            return m;
        }).collect(Collectors.toList());
        long certDue = certItems.stream()
            .filter(m -> ((Long) m.get("daysLeft")) >= 0 && ((Long) m.get("daysLeft")) <= 60).count();

        // 商单预检
        List<GoodsPrecheck> prechecks = goodsPrecheckMapper.selectList(new LambdaQueryWrapper<GoodsPrecheck>()
            .eq(GoodsPrecheck::getDeleted, 0).orderByDesc(GoodsPrecheck::getCheckedAt));
        Map<Long, OrderGoods> goodsMap = orderGoodsMapper.selectList(new LambdaQueryWrapper<OrderGoods>()
                .eq(OrderGoods::getDeleted, 0))
            .stream().collect(Collectors.toMap(OrderGoods::getGoodsId, g -> g, (a, b) -> a));
        Map<Long, Order> orderMap = orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0))
            .stream().collect(Collectors.toMap(Order::getOrderId, o -> o, (a, b) -> a));
        Map<Long, Client> clientMap = clientMapper.selectList(new LambdaQueryWrapper<Client>().eq(Client::getDeleted, 0))
            .stream().collect(Collectors.toMap(Client::getClientId, c -> c, (a, b) -> a));
        List<Map<String, Object>> precheckItems = prechecks.stream().limit(6).map(p -> {
            OrderGoods g = goodsMap.get(p.getGoodsId());
            Order o = g == null ? null : orderMap.get(g.getOrderId());
            Client cl = o == null ? null : clientMap.get(o.getClientId());
            Map<String, Object> m = new HashMap<>();
            m.put("precheckId", p.getPrecheckId());
            m.put("goodsName", g == null ? "未知商品" : g.getGoodsName());
            m.put("orderNo", o == null ? "-" : o.getOrderNo());
            m.put("clientName", cl == null ? "-" : cl.getClientName());
            m.put("result", p.getResult());
            m.put("blocker", p.getBlocker());
            m.put("checkedAt", fmtDate(p.getCheckedAt()));
            return m;
        }).collect(Collectors.toList());
        long precheckPass = prechecks.stream().filter(p -> "通过".equals(p.getResult())).count();
        long precheckFail = prechecks.stream().filter(p -> "不通过".equals(p.getResult())).count();

        // 排期
        Map<Long, Studio> studioMap = studioMapper.selectList(new LambdaQueryWrapper<Studio>().eq(Studio::getDeleted, 0))
            .stream().collect(Collectors.toMap(Studio::getStudioId, s -> s, (a, b) -> a));
        Date now = new Date();
        List<Map<String, Object>> scheduleItems = scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDeleted, 0).ge(Schedule::getSlotStart, now).orderByAsc(Schedule::getSlotStart))
            .stream().limit(6).map(s -> {
                Anchor a = anchorMap.get(s.getAnchorId());
                Studio st = studioMap.get(s.getStudioId());
                Order o = s.getOrderId() == null ? null : orderMap.get(s.getOrderId());
                Map<String, Object> m = new HashMap<>();
                m.put("scheduleId", s.getScheduleId());
                m.put("anchorName", a == null ? "未指派主播" : a.getName());
                m.put("studioName", st == null ? "未分配直播间" : st.getStudioName());
                m.put("orderNo", o == null ? "-" : o.getOrderNo());
                m.put("date", fmtDate(s.getSlotStart()));
                m.put("time", new SimpleDateFormat("HH:mm").format(s.getSlotStart()) + "-" + new SimpleDateFormat("HH:mm").format(s.getSlotEnd()));
                m.put("conflict", s.getConflictFlag() != null && s.getConflictFlag() == 1);
                return m;
            }).collect(Collectors.toList());
        List<Schedule> upcomingSchedules = scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
            .eq(Schedule::getDeleted, 0).ge(Schedule::getSlotStart, now));
        long weekSchedule = upcomingSchedules.stream().filter(s -> daysUntil(s.getSlotStart()) <= 7).count();
        long scheduleConflicts = upcomingSchedules.stream()
            .filter(s -> s.getConflictFlag() != null && s.getConflictFlag() == 1).count();

        // 审查任务
        Map<Long, String> materialMap = materialMapper.selectList(new LambdaQueryWrapper<Material>().eq(Material::getDeleted, 0))
            .stream().collect(Collectors.toMap(Material::getMaterialId, m -> snippet(m.getContent()), (a, b) -> a));
        List<ReviewTask> taskList = reviewTaskMapper.selectList(new LambdaQueryWrapper<ReviewTask>()
            .eq(ReviewTask::getDeleted, 0).orderByDesc(ReviewTask::getRiskScore));
        long taskPending = taskList.stream().filter(t -> in(t.getStatus(), "待初审", "待复核", "待审批")).count();
        long pendingRecheck = taskList.stream().filter(t -> "待复核".equals(t.getStatus())).count();
        long archived = taskList.stream().filter(t -> "已归档".equals(t.getStatus())).count();
        List<Map<String, Object>> pendingTaskItems = taskList.stream()
            .filter(t -> "待复核".equals(t.getStatus())).limit(5).map(t -> {
                Map<String, Object> m = new HashMap<>();
                m.put("taskId", t.getTaskId());
                m.put("materialTitle", materialMap.getOrDefault(t.getMaterialId(), "素材 #" + t.getMaterialId()));
                m.put("status", t.getStatus());
                m.put("riskScore", t.getRiskScore());
                m.put("createdAt", fmtDate(t.getCreatedAt()));
                return m;
            }).collect(Collectors.toList());

        // 违规
        List<Violation> violations = violationMapper.selectList(new LambdaQueryWrapper<Violation>().eq(Violation::getDeleted, 0));
        Map<String, Long> byType = violations.stream().filter(v -> v.getType() != null)
            .collect(Collectors.groupingBy(Violation::getType, Collectors.counting()));
        Map<String, Long> bySeverity = violations.stream().filter(v -> v.getSeverity() != null)
            .collect(Collectors.groupingBy(Violation::getSeverity, Collectors.counting()));
        List<Map<String, Object>> topWords = violations.stream()
            .filter(v -> v.getSnippet() != null && v.getSnippet().length() <= 10)
            .collect(Collectors.groupingBy(Violation::getSnippet, Collectors.counting()))
            .entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(5)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("word", e.getKey());
                m.put("count", e.getValue());
                return m;
            }).collect(Collectors.toList());
        long highViolation = bySeverity.getOrDefault("高", 0L) + bySeverity.getOrDefault("严重", 0L);

        // 整改
        List<Rectify> rectifies = rectifyMapper.selectList(new LambdaQueryWrapper<Rectify>().eq(Rectify::getDeleted, 0));
        long rectifyDone = rectifies.stream().filter(r -> "已完成".equals(r.getStatus())).count();
        long rectifyOverdue = rectifies.stream()
            .filter(r -> !"已完成".equals(r.getStatus()) && daysUntil(r.getDeadline()) < 0).count();
        int rectifyRate = rectifies.isEmpty() ? 0 : (int) Math.round(rectifyDone * 100.0 / rectifies.size());

        // 五级审查链路
        List<ReviewTrace> traces = reviewTraceMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> stepCount = traces.stream()
            .collect(Collectors.groupingBy(ReviewTrace::getStep, Collectors.counting()));
        String[][] chainDef = {
            {"AC自动机", "规则预检"}, {"变体还原", "变体还原"}, {"SimHash", "相似检测"},
            {"BM25", "依据检索"}, {"加权评分", "加权定级"}
        };
        List<Map<String, Object>> chain = new ArrayList<>();
        for (String[] def : chainDef) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", def[1]);
            m.put("count", stepCount.getOrDefault(def[0], 0L));
            chain.add(m);
        }

        long materialTotal = materialMap.size();
        long materialPending = materialMapper.selectCount(new LambdaQueryWrapper<Material>()
            .eq(Material::getDeleted, 0).ne(Material::getReviewStatus, "已归档"));

        // 素材状态拆分 + 待处理清单（工作台 KPI 抽屉）
        List<Material> allMaterials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
            .eq(Material::getDeleted, 0).orderByDesc(Material::getMaterialId));
        Map<String, Long> materialByStatus = allMaterials.stream()
            .filter(m -> m.getReviewStatus() != null)
            .collect(Collectors.groupingBy(Material::getReviewStatus, Collectors.counting()));
        List<Map<String, Object>> materialPendingList = allMaterials.stream()
            .filter(m -> !"已归档".equals(m.getReviewStatus()))
            .limit(8)
            .map(m -> {
                Map<String, Object> x = new HashMap<>();
                x.put("materialId", m.getMaterialId());
                x.put("type", m.getType());
                x.put("status", m.getReviewStatus());
                x.put("createdAt", fmtDate(m.getCreatedAt()));
                return x;
            }).collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("anchorActive", anchorActive);
        stats.put("anchorTotal", anchors.size());
        stats.put("contractActive", contractActive);
        stats.put("contractTotal", contracts.size());
        stats.put("contractDue", contractDue);
        stats.put("certDue", certDue);
        stats.put("orderTotal", orderMap.size());
        stats.put("precheckPass", precheckPass);
        stats.put("precheckFail", precheckFail);
        stats.put("weekSchedule", weekSchedule);
        stats.put("conflictCount", scheduleConflicts);
        stats.put("studioTotal", studioMap.size());
        stats.put("taskTotal", taskList.size());
        stats.put("taskPending", taskPending);
        stats.put("pendingRecheck", pendingRecheck);
        stats.put("archived", archived);
        stats.put("materialTotal", materialTotal);
        stats.put("materialPending", materialPending);
        stats.put("materialByStatus", materialByStatus);
        stats.put("violationTotal", violations.size());
        stats.put("highViolation", highViolation);
        stats.put("rectifyDone", rectifyDone);
        stats.put("rectifyTotal", rectifies.size());
        stats.put("rectifyRate", rectifyRate);
        stats.put("rectifyOverdue", rectifyOverdue);
        stats.put("ruleTotal", ruleMapper.selectCount(new LambdaQueryWrapper<Rule>().eq(Rule::getDeleted, 0)));
        stats.put("clauseTotal", lawClauseMapper.selectCount(new LambdaQueryWrapper<LawClause>().eq(LawClause::getDeleted, 0)));
        stats.put("caseTotal", lawCaseMapper.selectCount(new LambdaQueryWrapper<LawCase>().eq(LawCase::getDeleted, 0)));

        data.put("stats", stats);
        data.put("certList", certItems);
        data.put("contractList", contractItems);
        data.put("precheckList", precheckItems);
        data.put("scheduleList", scheduleItems);
        data.put("taskList", pendingTaskItems);
        data.put("materialPendingList", materialPendingList);
        data.put("topWords", topWords);
        data.put("byType", byType);
        data.put("bySeverity", bySeverity);
        data.put("chain", chain);
        data.put("rectify", Map.of("done", rectifyDone, "total", rectifies.size(), "rate", rectifyRate, "overdue", rectifyOverdue));
        data.put("advice", buildAdvice(variant, certItems, contractItems, precheckItems, scheduleItems,
            taskPending, pendingRecheck, rectifyOverdue, materialPending));
        return R.ok(data);
    }

    /**
     * 跨角色主线监督（admin）：素材→审查→违规→整改→留痕 全链路时间线
     */
    @SaCheckPermission("business:mainline:list")
    @GetMapping("/mainline")
    public R<Map<String, Object>> mainline(@RequestParam Long materialId) {
        Map<String, Object> data = new LinkedHashMap<>();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<Map<String, Object>> steps = new ArrayList<>();
        Material m = materialMapper.selectById(materialId);
        if (m != null) {
            Map<String, Object> s0 = new LinkedHashMap<>();
            s0.put("stage", "内容生产");
            s0.put("role", "operator");
            s0.put("title", "素材入库/自检/送审");
            s0.put("detail", "状态=" + m.getReviewStatus() + (m.getSelfCheckResult() == null ? "" : "；" + m.getSelfCheckResult()));
            s0.put("time", m.getCreatedAt() == null ? "" : fmt.format(m.getCreatedAt()));
            steps.add(s0);
        }
        List<ReviewTask> tasks = reviewTaskMapper.selectList(new LambdaQueryWrapper<ReviewTask>()
            .eq(ReviewTask::getMaterialId, materialId).eq(ReviewTask::getDeleted, 0));
        for (ReviewTask t : tasks) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("stage", "合规审查");
            s.put("role", "rechecker");
            s.put("title", "审查任务 #" + t.getTaskId());
            s.put("detail", "状态=" + t.getStatus());
            s.put("time", t.getCreatedAt() == null ? "" : fmt.format(t.getCreatedAt()));
            steps.add(s);
            List<Violation> vios = violationMapper.selectList(new LambdaQueryWrapper<Violation>()
                .eq(Violation::getTaskId, t.getTaskId()).eq(Violation::getDeleted, 0));
            for (Violation v : vios) {
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("stage", "违规命中");
                sv.put("role", "rechecker");
                sv.put("title", "违规[" + v.getSeverity() + "]");
                sv.put("detail", v.getSnippet());
                sv.put("time", v.getCreatedAt() == null ? "" : fmt.format(v.getCreatedAt()));
                steps.add(sv);
                List<Rectify> rs = rectifyMapper.selectList(new LambdaQueryWrapper<Rectify>()
                    .eq(Rectify::getViolationId, v.getViolationId()).eq(Rectify::getDeleted, 0));
                for (Rectify r : rs) {
                    Map<String, Object> sr = new LinkedHashMap<>();
                    sr.put("stage", "整改闭环");
                    sr.put("role", "operator/rechecker");
                    sr.put("title", "整改任务 #" + r.getRectifyId());
                    sr.put("detail", "状态=" + r.getStatus() + "；责任人=" + r.getOwnerId());
                    sr.put("time", r.getCreatedAt() == null ? "" : fmt.format(r.getCreatedAt()));
                    steps.add(sr);
                }
            }
            List<ReviewTrace> traces = reviewTraceMapper.selectList(new LambdaQueryWrapper<ReviewTrace>()
                .eq(ReviewTrace::getTaskId, t.getTaskId()));
            for (ReviewTrace tr : traces) {
                Map<String, Object> st = new LinkedHashMap<>();
                st.put("stage", "审查留痕");
                st.put("role", "rechecker");
                st.put("title", tr.getStep());
                st.put("detail", tr.getOutputDigest());
                st.put("time", tr.getCreatedAt() == null ? "" : fmt.format(tr.getCreatedAt()));
                steps.add(st);
            }
        }
        // 归档之后的去向：这条文案被哪些档期实际用上（上播申请批准时绑定）
        for (Map<String, Object> u : scheduleMapper.selectUsageByMaterial(materialId)) {
            Map<String, Object> su = new LinkedHashMap<>();
            su.put("stage", "排期使用");
            su.put("role", "manager");
            su.put("title", u.get("sessionId") != null
                ? "已用于场次 #" + u.get("sessionId") : "已绑定档期，尚未生成场次");
            su.put("detail", "批准人=" + u.get("boundByName") + "；来源流程单 #" + u.get("requestId"));
            su.put("time", u.get("boundAt") == null ? "" : fmt.format((java.util.Date) u.get("boundAt")));
            steps.add(su);
        }
        data.put("material", m);
        data.put("steps", steps);
        return R.ok(data);
    }

    private String resolveVariant() {
        try {
            List<RoleDTO> roles = LoginHelper.getLoginUser().getRoles();
            if (roles != null) {
                Set<String> keys = roles.stream().map(RoleDTO::getRoleKey)
                    .filter(Objects::nonNull).collect(Collectors.toSet());
                if (keys.contains("superadmin")) return "admin";
                if (keys.contains("operator")) return "operator";
                if (keys.contains("rechecker")) return "rechecker";
            }
        } catch (Exception ignore) {
            // 兜底按运营经理处理
        }
        return "manager";
    }

    private List<Map<String, Object>> buildAdvice(String variant,
                                                  List<Map<String, Object>> certs,
                                                  List<Map<String, Object>> contracts,
                                                  List<Map<String, Object>> prechecks,
                                                  List<Map<String, Object>> schedules,
                                                  long taskPending, long pendingRecheck,
                                                  long rectifyOverdue, long materialPending) {
        List<Map<String, Object>> advice = new ArrayList<>();
        if ("rechecker".equals(variant)) {
            if (pendingRecheck > 0) addAdvice(advice, "hi", pendingRecheck + " 项审查任务待复核，建议今日完成定级。");
            if (rectifyOverdue > 0) addAdvice(advice, "hi", rectifyOverdue + " 项整改已逾期，需通知责任人补交。");
            addAdvice(advice, "mid", "高风险违规项持续跟踪，复核时优先查看高严重级命中。");
            addAdvice(advice, "lo", "规则库与法条库保持同步，新增判例及时回填依据。");
            return advice;
        }
        Map<String, Object> cert = certs.stream()
            .filter(c -> ((Long) c.get("daysLeft")) >= 0 && ((Long) c.get("daysLeft")) <= 60).findFirst().orElse(null);
        if (cert != null) {
            addAdvice(advice, "hi", "「" + cert.get("anchorName") + "」的" + cert.get("certType")
                + "将于 " + cert.get("expireDate") + " 到期，本周内启动续办。");
        }
        Map<String, Object> contract = contracts.stream()
            .filter(c -> ((Long) c.get("daysLeft")) <= 60).findFirst().orElse(null);
        if (contract != null) {
            String state = ((Long) contract.get("daysLeft")) < 0 ? "已到期" : "即将到期";
            addAdvice(advice, "mid", "「" + contract.get("anchorName") + "」合同" + state
                + "（" + contract.get("endDate") + "），续约结果同步至排期与画像。");
        }
        Map<String, Object> fail = prechecks.stream()
            .filter(p -> "不通过".equals(p.get("result"))).findFirst().orElse(null);
        if (fail != null) {
            addAdvice(advice, "mid", "商单 " + fail.get("orderNo") + "「" + fail.get("goodsName")
                + "」预检不通过：" + fail.get("blocker") + "，已禁止进入排期。");
        }
        if ("operator".equals(variant)) {
            Map<String, Object> conflict = schedules.stream()
                .filter(s -> Boolean.TRUE.equals(s.get("conflict"))).findFirst().orElse(null);
            if (conflict != null) {
                addAdvice(advice, "hi", "「" + conflict.get("anchorName") + "」" + conflict.get("date")
                    + " 档期冲突，请调整直播间或时段。");
            }
            if (materialPending > 0) {
                addAdvice(advice, "lo", materialPending + " 条素材尚未归档，提交审查后可进入排期。");
            }
        } else {
            if (taskPending > 0) {
                addAdvice(advice, "mid", taskPending + " 项审查任务待处理，其中待复核 " + pendingRecheck + " 项。");
            }
            if (rectifyOverdue > 0) {
                addAdvice(advice, "hi", rectifyOverdue + " 项整改已逾期，建议今日销项。");
            }
            if (advice.size() < 3) {
                addAdvice(advice, "lo", "合规覆盖链路运行正常，规则预检与变体还原均已留痕。");
            }
        }
        return advice.stream().limit(3).collect(Collectors.toList());
    }

    private static void addAdvice(List<Map<String, Object>> list, String level, String text) {
        if (list.size() >= 3) return;
        Map<String, Object> m = new HashMap<>();
        m.put("level", level);
        m.put("text", text);
        list.add(m);
    }

    private static boolean in(String value, String... options) {
        for (String o : options) if (o.equals(value)) return true;
        return false;
    }

    private static String snippet(String content) {
        if (content == null) return "（无文案）";
        String s = content.replaceAll("\\s+", " ").trim();
        return s.length() <= 22 ? s : s.substring(0, 22) + "…";
    }

    private static String fmtDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat("MM-dd").format(date);
    }

    private static long daysUntil(Date date) {
        if (date == null) return Long.MAX_VALUE;
        LocalDate d = java.time.Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(LocalDate.now(), d);
    }

    /**
     * 报告看板：违规词 TOP / 违规类型分布
     */
    @GetMapping("/dashboard")
    public R<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        List<Violation> violations = violationMapper.selectList(new LambdaQueryWrapper<Violation>().eq(Violation::getDeleted, 0));

        // 高频违规词 TOP5（snippet 即命中词）
        Map<String, Long> wordCount = violations.stream()
            .filter(v -> v.getSnippet() != null && v.getSnippet().length() <= 10)
            .collect(Collectors.groupingBy(Violation::getSnippet, Collectors.counting()));
        List<Map<String, Object>> topWords = wordCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(15)
            .map(e -> {
                Map<String, Object> m = new HashMap<String, Object>();
                m.put("word", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
        data.put("topWords", topWords);

        // 违规类型分布：按算法来源 + 按严重级
        Map<String, Long> byType = violations.stream()
            .collect(Collectors.groupingBy(Violation::getType, Collectors.counting()));
        Map<String, Long> bySeverity = violations.stream()
            .collect(Collectors.groupingBy(Violation::getSeverity, Collectors.counting()));
        data.put("byType", byType);
        data.put("bySeverity", bySeverity);

        // 趋势：近 7 日审查任务数（按创建时间）——补上时间过滤，与「近 7 日」口径一致（2026-11-20 大排查修复）
        java.util.Date since7d = java.util.Date.from(java.time.LocalDate.now().minusDays(6)
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        Map<String, Long> trend = reviewTaskMapper.selectList(new LambdaQueryWrapper<ReviewTask>()
                .eq(ReviewTask::getDeleted, 0)
                .ge(ReviewTask::getCreatedAt, since7d))
            .stream().filter(t -> t.getCreatedAt() != null)
            .collect(Collectors.groupingBy(t -> new java.text.SimpleDateFormat("yyyy-MM-dd").format(t.getCreatedAt()), Collectors.counting()));
        data.put("taskTrend", trend);
        return R.ok(data);
    }

    /**
     * 操作审计：业务模块最近操作记录
     */
    @SaCheckPermission("business:audit:list")
    @GetMapping("/auditLogs")
    public R<Map<String, Object>> auditLogs(@org.springframework.web.bind.annotation.RequestParam(value = "keyword", required = false) String keyword) {
        LambdaQueryWrapper<OperLogLite> wrapper = new LambdaQueryWrapper<OperLogLite>()
            .like(OperLogLite::getOperUrl, "/business/");
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(OperLogLite::getTitle, keyword)
                .or().like(OperLogLite::getOperName, keyword)
                .or().like(OperLogLite::getOperParam, keyword));
        }
        wrapper.orderByDesc(OperLogLite::getOperTime).last("limit 80");
        List<OperLogLite> logs = operLogLiteMapper.selectList(wrapper);

        List<Map<String, Object>> items = logs.stream().map(l -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("operId", l.getOperId());
            m.put("title", l.getTitle());
            m.put("businessType", l.getBusinessType());
            m.put("operName", l.getOperName());
            m.put("deptName", l.getDeptName());
            m.put("operUrl", l.getOperUrl());
            m.put("requestMethod", l.getRequestMethod());
            String param = l.getOperParam() == null ? "" : l.getOperParam();
            m.put("operParam", param.length() > 120 ? param.substring(0, 120) + "…" : param);
            m.put("status", l.getStatus());
            m.put("errorMsg", l.getErrorMsg());
            m.put("operTime", l.getOperTime() == null ? null : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(l.getOperTime()));
            m.put("costTime", l.getCostTime());
            return m;
        }).collect(Collectors.toList());

        Map<String, Long> byType = items.stream().collect(Collectors.groupingBy(
            i -> String.valueOf(i.get("businessType")), Collectors.counting()));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("items", items);
        data.put("total", items.size());
        data.put("byType", byType);
        data.put("failCount", items.stream().filter(i -> Integer.valueOf(1).equals(i.get("status"))).count());
        return R.ok(data);
    }

    /**
     * 全局搜索：主播 / 商单 / 客户 / 素材 / 场地（每组最多 5 条）
     */
    @GetMapping("/search")
    public R<Map<String, Object>> search(@org.springframework.web.bind.annotation.RequestParam(value = "keyword", required = false) String keyword) {
        Map<String, Object> data = new LinkedHashMap<>();
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            data.put("groups", List.of());
            return R.ok(data);
        }

        Map<Long, String> clientNames = clientMapper.selectList(new LambdaQueryWrapper<Client>()
                .eq(Client::getDeleted, 0))
            .stream().collect(Collectors.toMap(Client::getClientId, Client::getClientName, (a, b) -> a));

        List<Map<String, Object>> groups = new ArrayList<>();

        List<Map<String, Object>> anchors = anchorMapper.selectList(new LambdaQueryWrapper<Anchor>()
                .eq(Anchor::getDeleted, 0).like(Anchor::getName, kw).last("limit 5"))
            .stream().map(a -> searchHit("anchor", a.getAnchorId(), a.getName(),
                StringUtils.defaultIfBlank(a.getPlatform(), "—") + " · " + StringUtils.defaultIfBlank(a.getLevel(), "普通")))
            .collect(Collectors.toList());
        addGroup(groups, "anchor", "主播", anchors);

        List<Map<String, Object>> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getDeleted, 0)
                .and(w -> w.like(Order::getOrderNo, kw).or().like(Order::getCategory, kw))
                .last("limit 5"))
            .stream().map(o -> searchHit("order", o.getOrderId(), o.getOrderNo(),
                StringUtils.defaultIfBlank(clientNames.get(o.getClientId()), "—") + " · " + StringUtils.defaultIfBlank(o.getStatus(), "")))
            .collect(Collectors.toList());
        addGroup(groups, "order", "商单", orders);

        List<Map<String, Object>> clients = clientMapper.selectList(new LambdaQueryWrapper<Client>()
                .eq(Client::getDeleted, 0).like(Client::getClientName, kw).last("limit 5"))
            .stream().map(c -> searchHit("client", c.getClientId(), c.getClientName(),
                StringUtils.defaultIfBlank(c.getLevel(), "—") + " · " + StringUtils.defaultIfBlank(c.getCreditStatus(), "")))
            .collect(Collectors.toList());
        addGroup(groups, "client", "客户/品牌方", clients);

        List<Map<String, Object>> materials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .eq(Material::getDeleted, 0).like(Material::getContent, kw).last("limit 5"))
            .stream().map(m -> {
                String content = m.getContent() == null ? "" : m.getContent();
                return searchHit("material", m.getMaterialId(), "素材 #" + m.getMaterialId(),
                    content.length() > 42 ? content.substring(0, 42) + "…" : content);
            })
            .collect(Collectors.toList());
        addGroup(groups, "material", "内容素材", materials);

        List<Map<String, Object>> studios = studioMapper.selectList(new LambdaQueryWrapper<Studio>()
                .eq(Studio::getDeleted, 0).like(Studio::getStudioName, kw).last("limit 5"))
            .stream().map(s -> searchHit("studio", s.getStudioId(), s.getStudioName(),
                StringUtils.defaultIfBlank(s.getType(), "—") + " · " + StringUtils.defaultIfBlank(s.getStatus(), "")))
            .collect(Collectors.toList());
        addGroup(groups, "studio", "直播场地", studios);

        data.put("groups", groups);
        return R.ok(data);
    }

    private Map<String, Object> searchHit(String type, Long id, String title, String sub) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("id", id);
        m.put("title", title);
        m.put("sub", sub);
        return m;
    }

    private void addGroup(List<Map<String, Object>> groups, String type, String label, List<Map<String, Object>> items) {
        if (items.isEmpty()) {
            return;
        }
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("type", type);
        g.put("label", label);
        g.put("items", items);
        groups.add(g);
    }

    /**
     * 预警中心：证照临期 / 合同到期 / 整改逾期倒计时
     */
    @GetMapping("/warnings")
    public R<Map<String, Object>> warnings() {
        LocalDate today = LocalDate.now();

        Map<Long, String> anchorNames = anchorMapper.selectList(new LambdaQueryWrapper<Anchor>()
                .eq(Anchor::getDeleted, 0))
            .stream().collect(Collectors.toMap(Anchor::getAnchorId, Anchor::getName, (a, b) -> a));

        // 证照：60 天内到期或已过期
        List<Map<String, Object>> certList = anchorCertMapper.selectList(new LambdaQueryWrapper<AnchorCert>()
                .eq(AnchorCert::getDeleted, 0).isNotNull(AnchorCert::getExpireDate))
            .stream()
            .map(c -> warnItem(c.getCertId(), "cert", anchorNames.getOrDefault(c.getAnchorId(), "主播#" + c.getAnchorId()),
                c.getCertType(), c.getCertNo(), c.getExpireDate(), today))
            .filter(i -> (Long) i.get("days") <= 60)
            .sorted(Comparator.comparingLong(i -> (Long) i.get("days")))
            .collect(Collectors.toList());

        // 合同：履约中/已到期，90 天内到期（含已过期）
        List<Map<String, Object>> contractList = contractMapper.selectList(new LambdaQueryWrapper<Contract>()
                .eq(Contract::getDeleted, 0).isNotNull(Contract::getEndDate)
                .in(Contract::getStatus, "履约中", "已到期"))
            .stream()
            .map(c -> warnItem(c.getContractId(), "contract", anchorNames.getOrDefault(c.getAnchorId(), "主播#" + c.getAnchorId()),
                c.getContractNo(), c.getStatus(), c.getEndDate(), today))
            .filter(i -> {
                long d = (Long) i.get("days");
                return d <= 90 && d >= -90;
            })
            .sorted(Comparator.comparingLong(i -> (Long) i.get("days")))
            .collect(Collectors.toList());

        // 整改：未完成整改，30 天内到期或已逾期
        Map<Long, String> snippets = violationMapper.selectList(new LambdaQueryWrapper<Violation>()
                .eq(Violation::getDeleted, 0))
            .stream().collect(Collectors.toMap(Violation::getViolationId,
                v -> v.getSnippet() == null ? "" : v.getSnippet(), (a, b) -> a));
        List<Map<String, Object>> rectifyList = rectifyMapper.selectList(new LambdaQueryWrapper<Rectify>()
                .eq(Rectify::getDeleted, 0).isNotNull(Rectify::getDeadline)
                .in(Rectify::getStatus, "整改中", "待复审"))
            .stream()
            .map(r -> warnItem(r.getRectifyId(), "rectify",
                snippets.getOrDefault(r.getViolationId(), "违规项#" + r.getViolationId()), r.getStatus(), "", r.getDeadline(), today))
            .filter(i -> (Long) i.get("days") <= 30)
            .sorted(Comparator.comparingLong(i -> (Long) i.get("days")))
            .collect(Collectors.toList());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("certList", certList);
        data.put("contractList", contractList);
        data.put("rectifyList", rectifyList);
        data.put("summary", warningSummary(certList, contractList, rectifyList));
        return R.ok(data);
    }

    private Map<String, Object> warnItem(Long id, String kind, String title, String type, String no, Date date, LocalDate today) {
        LocalDate due = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long days = ChronoUnit.DAYS.between(today, due);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("kind", kind);
        m.put("title", title);
        m.put("type", type);
        m.put("no", no);
        m.put("date", due.toString());
        m.put("days", days);
        m.put("level", days < 0 ? "overdue" : days <= 7 ? "urgent" : days <= 30 ? "soon" : "watch");
        return m;
    }

    private Map<String, Object> warningSummary(List<Map<String, Object>> certs,
                                               List<Map<String, Object>> contracts,
                                               List<Map<String, Object>> rectifies) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("certTotal", certs.size());
        s.put("contractTotal", contracts.size());
        s.put("rectifyTotal", rectifies.size());
        s.put("total", certs.size() + contracts.size() + rectifies.size());
        s.put("overdue", countDays(certs, -999, -1) + countDays(contracts, -999, -1) + countDays(rectifies, -999, -1));
        s.put("urgent7", countDays(certs, 0, 7) + countDays(contracts, 0, 7) + countDays(rectifies, 0, 7));
        s.put("soon30", countDays(certs, 0, 30) + countDays(contracts, 0, 30) + countDays(rectifies, 0, 30));
        return s;
    }

    private long countDays(List<Map<String, Object>> list, long min, long max) {
        return list.stream().filter(i -> {
            long d = (Long) i.get("days");
            return d >= min && d <= max;
        }).count();
    }
}

package org.dromara.business.stats.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.dromara.business.domain.AnchorTraining;
import org.dromara.business.domain.Course;
import org.dromara.business.mapper.AnchorTrainingMapper;
import org.dromara.business.mapper.CourseMapper;
import org.dromara.business.mapper.SurfaceMapper;
import org.dromara.business.mapper.TalentSurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 主播成长：等级进度 / 能力雷达 / 勋章墙 / 培训路径
 * 经验值口径：GMV/2000 + 场次*25 + 已完成培训*15 + 合规分/2；晋升阈值 铜150/银350/金600。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/growth")
public class GrowthController extends BaseController {

    private final TalentSurfaceMapper talentMapper;
    private final SurfaceMapper surfaceMapper;
    private final AnchorTrainingMapper trainingMapper;
    private final CourseMapper courseMapper;

    private static final Map<String, Integer> NEXT_THRESHOLD = Map.of(
        "普通", 150, "铜牌", 350, "银牌", 600);
    private static final Map<String, String> NEXT_LEVEL = Map.of(
        "普通", "铜牌", "铜牌", "银牌", "银牌", "金牌");

    @SaCheckPermission("business:growth:list")
    @GetMapping("/anchors")
    public R<List<Map<String, Object>>> anchors() {
        List<Map<String, Object>> sessions = surfaceMapper.selectSessions();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> a : talentMapper.selectSignedAnchors()) {
            Long id = ((Number) a.get("anchorId")).longValue();
            Map<String, Object> row = new HashMap<>(a);
            Stats st = stats(id, sessions);
            int done = doneTrainings(id);
            int exp = exp(st, done, (int) num(a.get("riskScore")));
            row.put("sessions", st.sessions);
            row.put("gmv", st.gmv);
            row.put("exp", exp);
            row.put("trainDone", done);
            Integer th = NEXT_THRESHOLD.get(String.valueOf(a.get("level")));
            row.put("nextLevel", NEXT_LEVEL.get(String.valueOf(a.get("level"))));
            row.put("nextThreshold", th);
            row.put("pct", th == null ? 100 : Math.min(100, Math.round(exp * 100.0 / th)));
            out.add(row);
        }
        out.sort((x, y) -> Integer.compare((int) y.get("exp"), (int) x.get("exp")));
        return R.ok(out);
    }

    @SaCheckPermission("business:growth:list")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable("id") Long id) {
        Map<String, Object> anchor = talentMapper.selectSignedAnchors().stream()
            .filter(a -> ((Number) a.get("anchorId")).longValue() == id).findFirst().orElse(null);
        if (anchor == null) {
            return R.fail("主播不存在或未签约");
        }
        List<Map<String, Object>> sessions = surfaceMapper.selectSessions();
        Stats st = stats(id, sessions);
        List<Map<String, Object>> trainings = talentMapper.selectTrainings(id);
        int done = (int) trainings.stream().filter(t -> "已完成".equals(t.get("status"))).count();
        int risk = (int) num(anchor.get("riskScore"));
        int exp = exp(st, done, risk);

        Map<String, Object> data = new HashMap<>();
        data.put("anchor", anchor);

        // 等级进度
        String level = String.valueOf(anchor.get("level"));
        Integer th = NEXT_THRESHOLD.get(level);
        Map<String, Object> levelInfo = new HashMap<>();
        levelInfo.put("level", level);
        levelInfo.put("exp", exp);
        levelInfo.put("nextLevel", NEXT_LEVEL.get(level));
        levelInfo.put("nextThreshold", th);
        levelInfo.put("pct", th == null ? 100 : Math.min(100, Math.round(exp * 100.0 / th)));
        levelInfo.put("formula", "经验值 = GMV/2000 + 场次×25 + 已完成培训×15 + 合规分/2");
        data.put("levelInfo", levelInfo);

        // 能力雷达
        Map<String, Object> profile = talentMapper.selectProfile(id);
        double compliance = profile != null ? num(profile.get("totalScore")) : risk;
        double content = 40, convert = 40;
        boolean hasLive = st.sessions > 0;
        if (hasLive) {
            double enter = 0, click = 0;
            int n = 0;
            for (Map<String, Object> s : sessions) {
                if (((Number) s.get("anchorId")).longValue() != id) continue;
                for (Map<String, Object> m : surfaceMapper.selectMetrics(((Number) s.get("sessionId")).longValue())) {
                    enter += num(m.get("enterRate"));
                    click += num(m.get("clickRate"));
                    n++;
                }
            }
            if (n > 0) {
                content = Math.min(100, Math.round(enter / n * 3 + click / n * 4));
            }
            double uv = st.viewers > 0 ? st.gmv / st.viewers : 0;
            convert = Math.min(100, Math.round(uv * 30));
        }
        int total = trainings.size();
        double collab = total > 0 ? Math.round(done * 100.0 / total) : 60;
        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("内容力", content);
        radar.put("转化力", convert);
        radar.put("合规力", compliance);
        radar.put("稳定度", Math.min(100, st.sessions * 18 + 20));
        radar.put("协作度", collab);
        data.put("radar", radar);
        data.put("hasLive", hasLive);

        // 勋章墙
        long recentVio = talentMapper.countRecentViolations(id);
        boolean topScore = trainings.stream().anyMatch(t -> t.get("score") != null && num(t.get("score")) >= 90);
        double uv = st.viewers > 0 ? st.gmv / st.viewers : 0;
        long dimRectify = profile != null ? (long) num(profile.get("dimRectify")) : 0;
        List<Map<String, Object>> medals = new ArrayList<>();
        medals.add(medal("金牌主播", "等级达到金牌", "金牌".equals(level)));
        medals.add(medal("单场破十万", "单场 GMV ≥ 10 万", st.maxGmv >= 100000));
        medals.add(medal("连续合规", "合规分 ≥ 80", risk >= 80));
        medals.add(medal("零违规月", "近 30 天无违规项", recentVio == 0));
        medals.add(medal("培训标兵", "任一考核 ≥ 90 分", topScore));
        medals.add(medal("全勤主播", "累计开播 ≥ 4 场", st.sessions >= 4));
        medals.add(medal("转化之星", "UV 价值 ≥ 2.5 元", uv >= 2.5));
        medals.add(medal("稳健运营", "整改维度 ≥ 80", dimRectify >= 80));
        data.put("medals", medals);

        // 培训路径：课程目录 + 该主播记录
        List<Map<String, Object>> path = new ArrayList<>();
        for (Course c : courseMapper.selectList(new LambdaQueryWrapper<Course>().orderByAsc(Course::getId))) {
            Map<String, Object> item = new HashMap<>();
            item.put("courseId", c.getId());
            item.put("title", c.getTitle());
            item.put("type", c.getType());
            item.put("durationMin", c.getDurationMin());
            item.put("passScore", c.getPassScore());
            Map<String, Object> rec = trainings.stream()
                .filter(t -> c.getId().equals(t.get("courseId"))).findFirst().orElse(null);
            item.put("status", rec == null ? "未报名" : rec.get("status"));
            item.put("score", rec == null ? null : rec.get("score"));
            item.put("result", rec == null ? null : rec.get("result"));
            item.put("trainingId", rec == null ? null : rec.get("trainingId"));
            item.put("trainDate", rec == null ? null : rec.get("trainDate"));
            path.add(item);
        }
        data.put("path", path);

        // 晋升条件
        List<String> requiredIds = List.of("1", "2", "6");
        boolean requiredPass = trainings.stream()
            .filter(t -> requiredIds.contains(String.valueOf(t.get("courseId"))))
            .filter(t -> "合格".equals(t.get("result")))
            .map(t -> String.valueOf(t.get("courseId"))).distinct().count() >= 3;
        List<Map<String, Object>> promo = new ArrayList<>();
        promo.add(cond("经验值 ≥ " + (th == null ? "-" : th), th != null && exp >= th, "当前 " + exp));
        promo.add(cond("合规分 ≥ 70", risk >= 70, "当前 " + risk));
        promo.add(cond("三门必修全部合格", requiredPass, requiredPass ? "已完成" : "仍有必修未合格"));
        promo.add(cond("近 30 天零违规", recentVio == 0, recentVio == 0 ? "保持中" : recentVio + " 项违规"));
        data.put("promotion", promo);
        data.put("stats", Map.of("sessions", st.sessions, "gmv", st.gmv, "maxGmv", st.maxGmv,
            "viewers", st.viewers, "recentViolations", recentVio));
        return R.ok(data);
    }

    @SaCheckPermission("business:growth:edit")
    @PostMapping("/enroll")
    public R<Void> enroll(@RequestBody Map<String, Object> body) {
        Long anchorId = Long.valueOf(String.valueOf(body.get("anchorId")));
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return R.fail("课程不存在");
        }
        Long exists = trainingMapper.selectCount(new LambdaQueryWrapper<AnchorTraining>()
            .eq(AnchorTraining::getAnchorId, anchorId)
            .eq(AnchorTraining::getCourseId, courseId)
            .eq(AnchorTraining::getDeleted, 0));
        if (exists != null && exists > 0) {
            return R.fail("已报名该课程，无需重复报名");
        }
        AnchorTraining t = new AnchorTraining();
        t.setAnchorId(anchorId);
        t.setCourseId(courseId);
        t.setTheme(course.getTitle());
        t.setTrainDate(new Date());
        t.setTrainer("系统报名");
        t.setStatus("已报名");
        t.setDeleted(0L);
        trainingMapper.insert(t);
        return R.ok();
    }

    @SaCheckPermission("business:growth:edit")
    @PostMapping("/exam")
    public R<Void> exam(@RequestBody Map<String, Object> body) {
        Long trainingId = Long.valueOf(String.valueOf(body.get("trainingId")));
        int score = Integer.parseInt(String.valueOf(body.get("score")));
        if (score < 0 || score > 100) {
            return R.fail("分数需在 0-100 之间");
        }
        AnchorTraining t = trainingMapper.selectById(trainingId);
        if (t == null) {
            return R.fail("培训记录不存在");
        }
        Course c = t.getCourseId() == null ? null : courseMapper.selectById(t.getCourseId());
        int pass = c != null && c.getPassScore() != null ? c.getPassScore() : 60;
        t.setScore(score);
        t.setResult(score >= pass ? "合格" : "补考");
        t.setStatus("已完成");
        trainingMapper.updateById(t);
        return R.ok();
    }

    private Stats stats(Long anchorId, List<Map<String, Object>> sessions) {
        Stats st = new Stats();
        for (Map<String, Object> s : sessions) {
            if (((Number) s.get("anchorId")).longValue() != anchorId) continue;
            st.sessions++;
            double g = num(s.get("gmv"));
            st.gmv += g;
            st.maxGmv = Math.max(st.maxGmv, g);
            st.viewers += num(s.get("viewers"));
        }
        return st;
    }

    private int doneTrainings(Long anchorId) {
        return (int) talentMapper.selectTrainings(anchorId).stream()
            .filter(t -> "已完成".equals(t.get("status"))).count();
    }

    private int exp(Stats st, int done, int risk) {
        return (int) Math.round(st.gmv / 2000) + st.sessions * 25 + done * 15 + Math.round(risk / 2.0f);
    }

    private Map<String, Object> medal(String name, String desc, boolean earned) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("desc", desc);
        m.put("earned", earned);
        return m;
    }

    private Map<String, Object> cond(String label, boolean ok, String detail) {
        Map<String, Object> m = new HashMap<>();
        m.put("label", label);
        m.put("ok", ok);
        m.put("detail", detail);
        return m;
    }

    private static double num(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }

    private static class Stats {
        int sessions;
        double gmv;
        double maxGmv;
        double viewers;
    }
}
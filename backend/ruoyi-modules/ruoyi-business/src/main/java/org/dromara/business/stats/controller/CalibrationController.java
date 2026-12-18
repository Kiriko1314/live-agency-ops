package org.dromara.business.stats.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 引擎校准台：复核标注（t_recheck_mark）的消费端。
 * 复核员的"确认/误报"裁决此前落库后无人消费，这里把它变成引擎校准信号：
 * 总误报率 KPI、规则误报 TOP10、周误报率曲线、标注明细，供规则变更单引用。
 *
 * @author zhaohaibo
 * @date 2026-12-18
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/calibration")
public class CalibrationController extends BaseController {

    private final JdbcTemplate jdbc;

    @SaCheckPermission("business:calibration:list")
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        Map<String, Object> out = new LinkedHashMap<>();

        Map<String, Object> kpi = jdbc.queryForMap("""
            select count(*) total,
                   coalesce(sum(verdict = '确认'), 0) conf,
                   coalesce(sum(verdict = '误报'), 0) fp,
                   coalesce(sum(verdict = '待复核'), 0) pend
            from t_recheck_mark
            """);
        long conf = ((Number) kpi.get("conf")).longValue();
        long fp = ((Number) kpi.get("fp")).longValue();
        Map<String, Object> kpiOut = new LinkedHashMap<>(kpi);
        kpiOut.put("fpRate", conf + fp == 0 ? 0d : Math.round(fp * 10000d / (conf + fp)) / 10000d);
        Long covered = jdbc.queryForObject("""
            select count(distinct v.rule_id) from t_recheck_mark m
            join t_violation v on v.violation_id = m.violation_id
            where m.verdict in ('确认', '误报') and v.rule_id is not null
            """, Long.class);
        kpiOut.put("rulesCovered", covered == null ? 0 : covered);
        out.put("kpi", kpiOut);

        List<Map<String, Object>> top = jdbc.queryForList("""
            select v.rule_id ruleId,
                   coalesce(r.pattern, concat('引擎·', v.type)) word,
                   coalesce(r.type, v.type) rtype,
                   count(*) total,
                   coalesce(sum(m.verdict = '误报'), 0) fp
            from t_recheck_mark m
            join t_violation v on v.violation_id = m.violation_id
            left join t_rule r on r.rule_id = v.rule_id
            where m.verdict in ('确认', '误报')
            group by v.rule_id, word, rtype
            order by fp desc, total desc
            limit 10
            """);
        top.forEach(r -> r.put("fpRate", ((Number) r.get("total")).longValue() == 0 ? 0d
            : Math.round(((Number) r.get("fp")).longValue() * 10000d / ((Number) r.get("total")).longValue()) / 10000d));
        out.put("top", top);

        List<Map<String, Object>> weekly = jdbc.queryForList("""
            select date_format(m.created_at, '%x-W%v') wk, min(m.created_at) d,
                   count(*) total, coalesce(sum(m.verdict = '误报'), 0) fp
            from t_recheck_mark m
            where m.verdict in ('确认', '误报')
            group by wk
            order by d
            limit 20
            """);
        weekly.forEach(r -> {
            r.put("rate", ((Number) r.get("total")).longValue() == 0 ? 0d
                : Math.round(((Number) r.get("fp")).longValue() * 10000d / ((Number) r.get("total")).longValue()) / 10000d);
            r.remove("d");
        });
        out.put("weekly", weekly);

        List<Map<String, Object>> rows = jdbc.queryForList("""
            select m.mark_id markId, m.verdict, m.created_at createdAt, m.in_eval_set inEvalSet,
                   u.nick_name marker, v.snippet vsn, v.type vtype,
                   coalesce(r.pattern, concat('引擎·', v.type)) word,
                   left(mt.content, 40) mcontent, m.task_id taskId
            from t_recheck_mark m
            left join t_violation v on v.violation_id = m.violation_id
            left join t_rule r on r.rule_id = v.rule_id
            left join t_review_task t on t.task_id = m.task_id
            left join t_material mt on mt.material_id = t.material_id
            left join sys_user u on u.user_id = m.marker_id
            order by m.created_at desc
            limit 50
            """);
        out.put("rows", rows);
        return R.ok(out);
    }
}

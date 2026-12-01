package org.dromara.business.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.core.domain.R;
import org.dromara.business.domain.AlertTriage;
import org.dromara.business.mapper.AlertTriageMapper;

/**
 * 预警分诊闭环（manager）：预警为派生视图，分诊状态存 t_alert_triage 覆盖表
 * 状态流 new → triaged → assigned → closed
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/alerts")
public class AlertTriageController extends BaseController {

    private final AlertTriageMapper triageMapper;

    /**
     * 查询全部分诊记录（前端与预警派生视图按 kind+sourceId 合并）
     */
    @SaCheckPermission("business:alerts:list")
    @GetMapping("/triageList")
    public R<List<AlertTriage>> triageList() {
        return R.ok(triageMapper.selectList(new LambdaQueryWrapper<AlertTriage>().eq(AlertTriage::getDeleted, 0)));
    }

    /**
     * 分诊：new → triaged
     */
    @SaCheckPermission("business:alerts:triage")
    @Log(title = "预警分诊", businessType = BusinessType.UPDATE)
    @PostMapping("/triage/{kind}/{sourceId}")
    public R<Void> triage(@PathVariable String kind, @PathVariable Long sourceId) {
        return toAjax(upsert(kind, sourceId, "triaged", null, null, null));
    }

    /**
     * 指派：→ assigned（指派到 operator/rechecker）
     */
    @SaCheckPermission("business:alerts:triage")
    @Log(title = "预警分诊", businessType = BusinessType.UPDATE)
    @PostMapping("/assign/{kind}/{sourceId}")
    public R<Void> assign(@PathVariable String kind, @PathVariable Long sourceId, @RequestBody Map<String, Object> body) {
        String role = (String) body.get("assigneeRole");
        Long uid = body.get("assigneeId") == null ? null : Long.valueOf(String.valueOf(body.get("assigneeId")));
        String note = (String) body.get("note");
        return toAjax(upsert(kind, sourceId, "assigned", role, uid, note));
    }

    /**
     * 闭环：→ closed
     */
    @SaCheckPermission("business:alerts:triage")
    @Log(title = "预警分诊", businessType = BusinessType.UPDATE)
    @PostMapping("/close/{kind}/{sourceId}")
    public R<Void> close(@PathVariable String kind, @PathVariable Long sourceId) {
        return toAjax(upsert(kind, sourceId, "closed", null, null, null));
    }

    private boolean upsert(String kind, Long sourceId, String status, String role, Long uid, String note) {
        AlertTriage exist = triageMapper.selectOne(new LambdaQueryWrapper<AlertTriage>()
            .eq(AlertTriage::getKind, kind).eq(AlertTriage::getSourceId, sourceId).eq(AlertTriage::getDeleted, 0));
        Date now = new Date();
        if (exist == null) {
            AlertTriage t = new AlertTriage();
            t.setKind(kind);
            t.setSourceId(sourceId);
            t.setStatus(status);
            t.setAssigneeRole(role);
            t.setAssigneeId(uid);
            t.setNote(note);
            t.setCreatedAt(now);
            t.setUpdatedAt(now);
            t.setDeleted(0L);
            return triageMapper.insert(t) > 0;
        }
        exist.setStatus(status);
        if (role != null) exist.setAssigneeRole(role);
        if (uid != null) exist.setAssigneeId(uid);
        if (note != null) exist.setNote(note);
        exist.setUpdatedAt(now);
        return triageMapper.updateById(exist) > 0;
    }
}
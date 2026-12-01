package org.dromara.business.stats.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.business.mapper.MineSurfaceMapper;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.domain.dto.RoleDTO;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 消息中心：按角色投递（all/operator/manager/rechecker），已读落 t_notice_read。
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/notice")
public class NoticeController extends BaseController {

    private final MineSurfaceMapper mineMapper;

    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(defaultValue = "false") boolean unreadOnly) {
        String role = resolveRole();
        Long userId = LoginHelper.getUserId();
        List<Map<String, Object>> list = mineMapper.selectNotices(role, userId);
        int unread = 0;
        for (Map<String, Object> n : list) {
            boolean read = num(n.get("readFlag")) > 0;
            n.put("read", read);
            if (!read) unread++;
        }
        if (unreadOnly) {
            list = list.stream().filter(n -> !Boolean.TRUE.equals(n.get("read"))).toList();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("unread", unread);
        data.put("role", role);
        return R.ok(data);
    }

    @PostMapping("/read/{id}")
    public R<Void> read(@PathVariable("id") Long id) {
        mineMapper.markRead(LoginHelper.getUserId(), id);
        return R.ok();
    }

    @PostMapping("/readAll")
    public R<Map<String, Object>> readAll() {
        String role = resolveRole();
        Long userId = LoginHelper.getUserId();
        List<Long> ids = mineMapper.selectUnreadNoticeIds(role, userId);
        for (Long id : ids) {
            mineMapper.markRead(userId, id);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("marked", ids.size());
        return R.ok(data);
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

    private String resolveRole() {
        try {
            List<RoleDTO> roles = LoginHelper.getLoginUser().getRoles();
            if (roles != null) {
                Set<String> keys = roles.stream().map(RoleDTO::getRoleKey).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());
                if (keys.contains("superadmin") || keys.contains("admin")) return "admin";
                if (keys.contains("operator")) return "operator";
                if (keys.contains("rechecker")) return "rechecker";
                if (keys.contains("manager")) return "manager";
            }
        } catch (Exception ignore) {
            // 解析失败兜底按运营经理可见范围处理（只影响收件箱过滤，不放开任何写权限）
        }
        return "manager";
    }
}
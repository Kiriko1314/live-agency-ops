-- 二期：管理员「治理审批台」独立菜单页（幂等）
-- 页面：plus-ui/src/views/business/opsStudio 同款骨架 → views/business/govStudio/index.vue
-- 挂在 全局管理(900000035 govern) 目录下，授权 superadmin(1)
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000059, '治理审批台', 900000035, 0, 'govStudio', 'business/govStudio/index', '', 1, 0,
 'C', '0', '0', 'business:workflow:list', 'validCode', 103, 1, NOW(), NULL, NULL, '管理员治理作业台：流程审批+规则启停+体检销项'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000059);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 900000059 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 900000059);
-- 命名消歧：作战室对经理即作业台；菜单名与页面标题统一
-- 900000041 保持共享页原名 直播作战室（作业功能拆到独立 900000060 经营作业台）
UPDATE sys_menu SET menu_name='治理中枢' WHERE menu_id=900000059;

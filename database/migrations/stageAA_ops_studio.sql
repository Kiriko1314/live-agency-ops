-- 一期打样：运营「素材作业台」独立菜单页（幂等，可重复执行）
-- 页面：plus-ui/src/views/business/opsStudio/index.vue
-- 挂在 直播运营(900000031) 目录下，置顶显示；授权 operator(5) 与 superadmin(1)
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000058, '素材作业台', 900000031, 1, 'opsStudio', 'business/opsStudio/index', '', 1, 0,
 'C', '0', '0', 'business:material:list', 'edit', 103, 1, NOW(), NULL, NULL, '运营内容生产作业台：编辑器+实时合规雷达+自检送审闭环'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000058);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 5, 900000058 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 5 AND menu_id = 900000058);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 900000058 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 900000058);

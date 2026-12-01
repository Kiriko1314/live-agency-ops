-- Batch6 admin 跨角色主线监督菜单（仅管理员；superadmin 亦自动可见全部菜单）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000018, '主线监督', 0, 14, 'mainline', 'business/mainline/index', NULL, 1, 0, 'C', '0', '0', 'business:mainline:list', 'tree', create_dept, create_by, NOW(), update_by, update_time, 'admin 跨角色主线监督'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000018) t);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 900000018 FROM dual
WHERE NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = 1 AND t.menu_id = 900000018);
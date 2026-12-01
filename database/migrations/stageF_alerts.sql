-- E 预警中心：顶层单页菜单 + 运营经理/合规复核员授权
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000016, '预警中心', 0, 9, 'alerts', 'business/alerts/index', NULL, 1, 0, 'C', 0, 0, 'business:alerts:list', 'warning', create_dept, create_by, NOW(), update_by, update_time, '证照/合同/整改到期倒计时'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000016) t);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, 900000016 FROM sys_role r
WHERE r.role_id IN (6, 7) AND r.del_flag = '0'
AND NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu WHERE menu_id = 900000016) t WHERE t.role_id = r.role_id);

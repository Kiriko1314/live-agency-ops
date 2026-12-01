-- 二期整改：经理独立「经营作业台」（只授 role 6，杜绝共享页套功能）
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000060, '经营作业台', 900000034, 0, 'mgrStudio', 'business/mgrStudio/index', '', 1, 0,
 'C', '0', '0', 'business:order:list', 'chart', 103, 1, NOW(), NULL, NULL, '运营经理专属：今日时刻表+上播审批/撞档裁决/结算确认三泳道'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000060);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 900000060 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 6 AND menu_id = 900000060);

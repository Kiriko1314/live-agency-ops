-- 分析页第二批：主播与履约 + 商单经营分析（2026-11-16）
SET NAMES utf8mb4;

DELETE FROM sys_role_menu WHERE menu_id IN (900000055, 900000056);
DELETE FROM sys_menu      WHERE menu_id IN (900000055, 900000056);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(900000055, '主播与履约', 900000032, 4, 'readiness', 'business/anchorReadiness/index', '', 1, 0,
 'C', '0', '0', 'business:anchor:readiness', 'peoples', 103, 1, NOW(), NULL, NULL, '到期时间轴/证照合同清单/平台品类'),
(900000056, '商单经营分析', 900000002, 3, 'analysis', 'business/orderAnalysis/index', '', 1, 0,
 'C', '0', '0', 'business:order:analysis', 'money', 103, 1, NOW(), NULL, NULL, '状态漏斗/客户品类/预检失败/档期');

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 900000055), (5, 900000055), (6, 900000055), (7, 900000055),
(1, 900000056), (6, 900000056);
-- 分析页：内容生产分析 + 违规与整改分析（2026-11-16）
-- 幂等：先清本脚本两个菜单与授权再插
SET NAMES utf8mb4;

DELETE FROM sys_role_menu WHERE menu_id IN (900000053, 900000054);
DELETE FROM sys_menu      WHERE menu_id IN (900000053, 900000054);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(900000053, '内容生产分析', 900000031, 8, 'contentAnalysis', 'business/contentAnalysis/index', '', 1, 0,
 'C', '0', '0', 'business:content:analysis', 'pie-chart', 103, 1, NOW(), NULL, NULL, '素材漏斗/状态/时效/待处理清单'),
(900000054, '违规与整改分析', 900000003, 2, 'violationAnalysis', 'business/violationAnalysis/index', '', 1, 0,
 'C', '0', '0', 'business:violation:analysis', 'chart', 103, 1, NOW(), NULL, NULL, '违规趋势/分布/规则/整改SLA/明细');

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 900000053), (5, 900000053), (6, 900000053),
(1, 900000054), (6, 900000054), (7, 900000054);
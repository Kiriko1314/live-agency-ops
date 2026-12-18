-- stageAK_calibration_menu.sql  引擎校准台菜单（合规域目录 900000003 下）
-- 幂等：INSERT IGNORE；回滚见 rollback 文件
INSERT IGNORE INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES (900000066, '引擎校准台', 900000003, 6, 'calibration', 'business/calibration/index', '', 1, 0, 'C', '0', '0', 'business:calibration:list', 'chart', 103, 1, NOW(), NULL, NULL, '复核标注消费端：误报率 KPI/规则 TOP10/周曲线/明细');

INSERT IGNORE INTO sys_role_menu(role_id, menu_id) VALUES (1, 900000066);
INSERT IGNORE INTO sys_role_menu(role_id, menu_id) VALUES (7, 900000066);

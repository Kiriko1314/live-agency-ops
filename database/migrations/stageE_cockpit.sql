-- ============================================================
-- 阶段 E：角色驾驶舱（工作台菜单 + 演示数据）
-- 前置备份：sql/backup_cockpit_20261109.sql
-- 执行：mysql -uroot -p live_agency < sql/stageE_cockpit.sql
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 1. 顶层「工作台」菜单，四角色统一入口 ----------
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, remark)
VALUES
(900000014, '工作台', 0, 0, 'cockpit', NULL, '', 1, 0,
 'M', '0', '0', '', 'dashboard', NULL, 1, NOW(), '角色驾驶舱入口')
ON DUPLICATE KEY UPDATE menu_name = VALUES(menu_name);

-- 原「运营工作台」挂到顶层工作台下，作为唯一子页
UPDATE sys_menu
SET menu_name = '工作台', parent_id = 900000014, path = 'index',
    component = 'business/overview/index', order_num = 0, visible = '0', status = '0',
    icon = 'dashboard'
WHERE menu_id = 900000011;

-- 授予三个业务角色（admin 隐式全量）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(5, 900000014), (5, 900000011),
(6, 900000014), (6, 900000011),
(7, 900000014), (7, 900000011);

-- ---------- 2. 合同状态按真实日期校正 ----------
UPDATE t_contract
SET status = CASE WHEN end_date < CURDATE() THEN '已到期' ELSE '履约中' END
WHERE deleted = 0;

-- 让「合同临期」有第二张牌（38 天后到期）
UPDATE t_contract SET end_date = DATE_ADD(CURDATE(), INTERVAL 38 DAY), status = '履约中'
WHERE contract_id = 4;

-- ---------- 3. 直播间 ----------
INSERT INTO t_studio (studio_id, studio_name, type, status, remark, created_at, updated_at, deleted)
VALUES
(1, 'A厅 · 主直播间', '直播间', '可用', '双机位，支持品牌专场', NOW(), NOW(), 0),
(2, 'B厅 · 美妆间', '直播间', '可用', '环形灯 + 产品展示台', NOW(), NOW(), 0),
(3, 'C厅 · 食品间', '直播间', '可用', '独立冷链与试吃区', NOW(), NOW(), 0),
(4, 'D厅 · 备用间', '演播厅', '维修', '灯光升级中', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE studio_name = VALUES(studio_name);

-- ---------- 4. 主播证照（含临期 / 过期） ----------
INSERT INTO t_anchor_cert (cert_id, anchor_id, cert_type, cert_no, issue_date, expire_date, remind_flag, created_at, updated_at, deleted)
VALUES
(1, 1, '行业资质', 'ZZ-2026-0101', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 18 DAY), 1, NOW(), NOW(), 0),
(2, 2, '平台认证', 'PT-2026-0102', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 35 DAY), 1, NOW(), NOW(), 0),
(3, 3, '行业资质', 'ZZ-2026-0103', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 55 DAY), 1, NOW(), NOW(), 0),
(4, 4, '行业资质', 'ZZ-2026-0104', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 240 DAY), 0, NOW(), NOW(), 0),
(5, 5, '身份证',   'ID-2026-0105', DATE_SUB(CURDATE(), INTERVAL 2 YEAR), DATE_ADD(CURDATE(), INTERVAL 330 DAY), 0, NOW(), NOW(), 0),
(6, 7, '行业资质', 'ZZ-2026-0106', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 120 DAY), 0, NOW(), NOW(), 0),
(7, 8, '平台认证', 'PT-2026-0107', DATE_SUB(CURDATE(), INTERVAL 1 YEAR), DATE_ADD(CURDATE(), INTERVAL 400 DAY), 0, NOW(), NOW(), 0),
(8, 6, '行业资质', 'ZZ-2025-0108', DATE_SUB(CURDATE(), INTERVAL 2 YEAR), DATE_SUB(CURDATE(), INTERVAL 30 DAY), 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE expire_date = VALUES(expire_date);

-- ---------- 5. 商单商品 + 合规预检 ----------
INSERT INTO t_order_goods (goods_id, order_id, goods_name, category, precheck_status, created_at, updated_at, deleted)
VALUES
(101, 1, '某品牌精华液', '美妆', '待预检', NOW(), NOW(), 0),
(102, 2, '某减肥茶', '食品', '不通过', NOW(), NOW(), 0),
(103, 3, '某品牌面霜', '美妆', '通过', NOW(), NOW(), 0),
(104, 4, '零食大礼包', '食品', '通过', NOW(), NOW(), 0),
(105, 5, '智能保温杯', '家居', '不通过', NOW(), NOW(), 0),
(106, 6, '家居清洁套装', '家居', '通过', NOW(), NOW(), 0),
(107, 7, '军工风保温杯', '数码', '不通过', NOW(), NOW(), 0),
(108, 8, '某品牌口红', '美妆', '通过', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE goods_name = VALUES(goods_name), precheck_status = VALUES(precheck_status);

INSERT INTO t_goods_precheck (precheck_id, goods_id, result, blocker, checker_id, checked_at, created_at, updated_at, deleted)
VALUES
(1, 102, '不通过', '商品宣称治疗功能，违反《广告法》第十七条', 7, DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), NOW(), 0),
(2, 103, '通过',   NULL, 7, DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW(), NOW(), 0),
(3, 105, '不通过', '背书“军工品质”无授权，命中误导对比', 7, DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW(), NOW(), 0),
(4, 106, '通过',   NULL, 7, DATE_SUB(NOW(), INTERVAL 6 HOUR), NOW(), NOW(), 0),
(5, 107, '不通过', '使用绝对化用语“军工品质”，且无授权证明', 7, DATE_SUB(NOW(), INTERVAL 8 HOUR), NOW(), NOW(), 0),
(6, 108, '通过',   NULL, 7, DATE_SUB(NOW(), INTERVAL 10 HOUR), NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE result = VALUES(result), blocker = VALUES(blocker);

-- ---------- 6. 本周直播排期（含 1 组档期冲突） ----------
INSERT INTO t_schedule (schedule_id, anchor_id, studio_id, order_id, slot_start, slot_end, conflict_flag, created_at, updated_at, deleted)
VALUES
(1, 1, 1, 1, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 19 HOUR), INTERVAL 0 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 21 HOUR), INTERVAL 0 DAY), 0, NOW(), NOW(), 0),
(2, 2, 2, 3, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 20 HOUR), INTERVAL 1 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 22 HOUR), INTERVAL 1 DAY), 0, NOW(), NOW(), 0),
(3, 3, 3, 6, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 19 HOUR), INTERVAL 2 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 21 HOUR), INTERVAL 2 DAY), 0, NOW(), NOW(), 0),
(4, 4, 1, 4, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 20 HOUR), INTERVAL 3 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 22 HOUR), INTERVAL 3 DAY), 0, NOW(), NOW(), 0),
(5, 5, 2, 5, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 19 HOUR), INTERVAL 4 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 20 HOUR), INTERVAL 4 DAY), 1, NOW(), NOW(), 0),
(6, 7, 2, 8, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 19 HOUR), INTERVAL 4 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 21 HOUR), INTERVAL 4 DAY), 1, NOW(), NOW(), 0),
(7, 1, 3, 7, DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 15 HOUR), INTERVAL 5 DAY), DATE_ADD(DATE_ADD(CURDATE(), INTERVAL 17 HOUR), INTERVAL 5 DAY), 0, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE slot_start = VALUES(slot_start), conflict_flag = VALUES(conflict_flag);

-- ---------- 7. 校验 ----------
SELECT 'menus' AS k, COUNT(*) AS c FROM sys_menu WHERE menu_id IN (900000011, 900000014)
UNION ALL SELECT 'role5', COUNT(*) FROM sys_role_menu WHERE role_id = 5 AND menu_id IN (900000011, 900000014)
UNION ALL SELECT 'role6', COUNT(*) FROM sys_role_menu WHERE role_id = 6 AND menu_id IN (900000011, 900000014)
UNION ALL SELECT 'role7', COUNT(*) FROM sys_role_menu WHERE role_id = 7 AND menu_id IN (900000011, 900000014)
UNION ALL SELECT 'certs', COUNT(*) FROM t_anchor_cert WHERE deleted = 0
UNION ALL SELECT 'studios', COUNT(*) FROM t_studio WHERE deleted = 0
UNION ALL SELECT 'schedules', COUNT(*) FROM t_schedule WHERE deleted = 0
UNION ALL SELECT 'goods', COUNT(*) FROM t_order_goods WHERE deleted = 0
UNION ALL SELECT 'prechecks', COUNT(*) FROM t_goods_precheck WHERE deleted = 0;

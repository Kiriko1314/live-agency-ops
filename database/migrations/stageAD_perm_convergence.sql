-- =====================================================================
-- 第0期权限收敛（2026-11-20 全景审计落地，幂等可重跑）
-- 决策四项：
--   A. 运营主播经纪域 → 只读（撤 add/edit/remove/export，留 list/query）
--   B. 复核员 规则库/规则包/评分明细 → 只读（审改分离，改规则走 RULE_CHANGE 流程单）
--   C. 运营排期入口隐藏但保留读接口（上播申请选档期不断链）
--   D. 新按钮权限：settlement:settle(经理) / selection:edit(运营+经理) /
--      growth:edit(运营+经理) / alerts:triage(经理)
-- =====================================================================

-- ---------- A. 运营(5)经纪域只读 ----------
DELETE rm FROM sys_role_menu rm JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE rm.role_id = 5 AND m.menu_type = 'F' AND m.perms IN (
  'business:anchor:add','business:anchor:edit','business:anchor:remove','business:anchor:export',
  'business:anchorCert:add','business:anchorCert:edit','business:anchorCert:remove','business:anchorCert:export',
  'business:anchorTraining:add','business:anchorTraining:edit','business:anchorTraining:remove','business:anchorTraining:export',
  'business:contract:add','business:contract:edit','business:contract:remove','business:contract:export',
  'business:contractRenewal:add','business:contractRenewal:edit','business:contractRenewal:remove','business:contractRenewal:export',
  'business:profile:add','business:profile:edit','business:profile:remove','business:profile:export'
);

-- ---------- A2. 经理(6) 接手经纪维护：证照/合同/续约 写权限（query+add+edit） ----------
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, m.menu_id FROM sys_menu m
WHERE m.menu_type = 'F' AND m.perms IN (
  'business:anchorCert:query','business:anchorCert:add','business:anchorCert:edit',
  'business:contract:query','business:contract:add','business:contract:edit',
  'business:contractRenewal:query','business:contractRenewal:add','business:contractRenewal:edit'
) AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 6 AND rm.menu_id = m.menu_id);

-- ---------- B. 复核员(7) 规则域+评分明细只读 ----------
DELETE rm FROM sys_role_menu rm JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE rm.role_id = 7 AND m.menu_type = 'F' AND m.perms IN (
  'business:rule:add','business:rule:edit','business:rule:remove','business:rule:export',
  'business:rulePack:add','business:rulePack:edit','business:rulePack:remove','business:rulePack:export',
  'business:scoreDetail:add','business:scoreDetail:edit','business:scoreDetail:remove','business:scoreDetail:export'
);

-- ---------- C1. 运营摘掉可见的排期菜单 ----------
DELETE FROM sys_role_menu WHERE role_id = 5 AND menu_id = 2118641527890243586;

-- ---------- C2. 运营挂隐藏排期只读菜单（visible='1' 侧栏不显示，接口权限保留） ----------
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000061, '直播排期(流程只读)', 900000031, 9, 'scheduleRo', 'business/schedule/index', '', 1, 0,
 'C', '1', '0', 'business:schedule:list', 'calendar', 103, 1, NOW(), NULL, NULL, '运营上播申请选档期用：隐藏入口，保留读接口'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000061);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 5, 900000061 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 5 AND menu_id = 900000061);

-- ---------- D. 新按钮权限 F 菜单 ----------
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000062, '标记结算', 900000047, 1, '', '', '', 1, 0,
 'F', '0', '0', 'business:settlement:settle', '#', 103, 1, NOW(), NULL, NULL, '仅经理：结算确认/生成结算单'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000062);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000063, '选品编辑', 900000046, 1, '', '', '', 1, 0,
 'F', '0', '0', 'business:selection:edit', '#', 103, 1, NOW(), NULL, NULL, '运营+经理：保存选品方案/复制/预检'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000063);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000064, '成长维护', 900000044, 1, '', '', '', 1, 0,
 'F', '0', '0', 'business:growth:edit', '#', 103, 1, NOW(), NULL, NULL, '运营+经理：培训报名/考核记录'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000064);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000065, '预警分诊', 900000016, 1, '', '', '', 1, 0,
 'F', '0', '0', 'business:alerts:triage', '#', 103, 1, NOW(), NULL, NULL, '仅经理：分诊/指派/闭环'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 900000065);

-- 授权：结算/分诊 → 经理(6)；选品/成长 → 运营(5)+经理(6)
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 900000062 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 6 AND menu_id = 900000062);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 5, 900000063 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 5 AND menu_id = 900000063);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 900000063 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 6 AND menu_id = 900000063);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 5, 900000064 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 5 AND menu_id = 900000064);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 900000064 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 6 AND menu_id = 900000064);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 900000065 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 6 AND menu_id = 900000065);

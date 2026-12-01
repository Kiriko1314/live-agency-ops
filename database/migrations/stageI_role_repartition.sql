-- Batch1 角色菜单重划：共通业务页 8 -> 3（anchor/alerts/scoreDetail 自适应）
-- 幂等：DELETE 天然幂等；INSERT 用 NOT EXISTS 守卫。可重复执行。
-- 目标：
--   operator(5) 不变；
--   manager(6) 侧栏移除 素材子/证照/合同/画像，保留 audit，新增 3 个隐藏只读 perms 菜单；
--   rechecker(7) 移除 audit/素材子。

-- 1) manager 移除可见的 素材子/证照/合同/画像 授权
DELETE FROM sys_role_menu WHERE role_id = 6 AND menu_id IN
 (2118641522831912961, 2118641517098299394, 2118641518855712769, 2118641524396388354);

-- 2) rechecker 移除 审计/素材子 授权
DELETE FROM sys_role_menu WHERE role_id = 7 AND menu_id IN
 (900000017, 2118641522831912961);

-- 3) manager 隐藏只读 perms 菜单（visible='1' 不进侧栏，但保留 perms 供 oversight 抽屉）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000021, '主播证照(经理只读)', 900000002, 90, 'anchorCertRo', 'business/anchorCert/index', NULL, 1, 0, 'C', '1', '0', 'business:anchorCert:list', 'form', create_dept, create_by, NOW(), update_by, update_time, '经理 oversight 读权限'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000021) t);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000022, '主播合同(经理只读)', 900000002, 91, 'contractRo', 'business/contract/index', NULL, 1, 0, 'C', '1', '0', 'business:contract:list', 'form', create_dept, create_by, NOW(), update_by, update_time, '经理 oversight 读权限'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000022) t);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000023, '合规画像(经理只读)', 900000002, 92, 'profileRo', 'business/profile/index', NULL, 1, 0, 'C', '1', '0', 'business:profile:list', 'form', create_dept, create_by, NOW(), update_by, update_time, '经理 oversight 读权限'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000023) t);

-- 4) 隐藏菜单授权给 manager
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, m.menu_id FROM (SELECT 900000021 AS menu_id UNION ALL SELECT 900000022 UNION ALL SELECT 900000023) m
WHERE NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = 6 AND t.menu_id = m.menu_id);

-- 5) 清除 manager 残留的按钮级(F)写权限：素材/证照/合同/画像 四个被移除页下的所有子按钮
--    （否则 manager 虽无侧栏页仍持 add/edit/remove/export perms，与"只读 oversight"矛盾）
DELETE FROM sys_role_menu WHERE role_id = 6 AND menu_id IN
 (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE parent_id IN
   (2118641522831912961, 2118641517098299394, 2118641518855712769, 2118641524396388354)) x);

-- 6) 素材隐藏只读 perms 菜单：manager(上下文抽屉)/rechecker(审查工作台) 仍需 material:list 读权限
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
SELECT 900000024, '内容素材(上下文只读)', 900000002, 93, 'materialRo', 'business/material/index', NULL, 1, 0, 'C', '1', '0', 'business:material:list', 'form', create_dept, create_by, NOW(), update_by, update_time, '经理/复核员上下文读权限'
FROM sys_menu WHERE menu_id = 900000015
AND NOT EXISTS (SELECT 1 FROM (SELECT menu_id FROM sys_menu WHERE menu_id = 900000024) t);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, 900000024 FROM (SELECT 6 AS role_id UNION ALL SELECT 7) r
WHERE NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = r.role_id AND t.menu_id = 900000024);

-- 7) 补齐 manager/rechecker 的「主播中心」父菜单 900000001
--    （原先仅 operator 持父菜单，manager/rechecker 只有 anchor 子菜单 → /anchors 路由不成立落 404；
--      共享自适应主播页需三角色都能进 /anchors）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, 900000001 FROM (SELECT 6 AS role_id UNION ALL SELECT 7) r
WHERE NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = r.role_id AND t.menu_id = 900000001);
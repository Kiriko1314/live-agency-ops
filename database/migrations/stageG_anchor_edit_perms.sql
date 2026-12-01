-- 主播编辑能力授权：运营经理获得主播/证照/合同的新增与修改按钮权限（按钮本身在侧栏不可见）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, m.menu_id FROM sys_menu m
WHERE m.perms IN ('business:anchor:add','business:anchor:edit','business:anchorCert:add','business:anchorCert:edit','business:contract:add','business:contract:edit')
AND NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = 6 AND t.menu_id = m.menu_id);

-- 画像抽屉展示评分明细：授予运营经理评分明细列表权限（菜单行本身隐藏，不改变侧栏）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, 2118641528477446146 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT role_id, menu_id FROM sys_role_menu) t WHERE t.role_id = 6 AND t.menu_id = 2118641528477446146);

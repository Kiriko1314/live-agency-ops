-- 阶段 D：角色菜单细分（2026-11-09）
-- 现状：角色5/6/7 各有168条系统菜单授权、业务菜单0条（与交接日志"已建全量"不符，按库实况重建）
-- 目标：admin 隐式全量（超管不走 sys_role_menu）；业务角色只留业务菜单
--   operator(5)  = 管人全 + 素材（素材挂管事下，需带管事目录）
--   manager(6)   = 管事全（含运营工作台900000011）+ 管合规目录 + 报告看板900000013
--   rechecker(7) = 管合规全（含审查工作台900000012 + 报告看板900000013）

DELETE FROM sys_role_menu WHERE role_id IN (5,6,7);

-- operator：管人子树全 + 管事M + 素材子树
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 5, m.menu_id FROM sys_menu m WHERE
  m.menu_id = 900000001
  OR m.parent_id = 900000001
  OR m.parent_id IN (SELECT menu_id FROM sys_menu WHERE parent_id = 900000001)
  OR m.menu_id IN (900000002, 2118641522831912961)
  OR m.parent_id = 2118641522831912961;

-- manager：管事子树全 + 管合规M + 报告看板
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 6, m.menu_id FROM sys_menu m WHERE
  m.menu_id = 900000002
  OR m.parent_id = 900000002
  OR m.parent_id IN (SELECT menu_id FROM sys_menu WHERE parent_id = 900000002)
  OR m.menu_id IN (900000003, 900000013);

-- rechecker：管合规子树全
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 7, m.menu_id FROM sys_menu m WHERE
  m.menu_id = 900000003
  OR m.parent_id = 900000003
  OR m.parent_id IN (SELECT menu_id FROM sys_menu WHERE parent_id = 900000003);

-- 校验
SELECT role_id, count(*) cnt FROM sys_role_menu WHERE role_id IN (5,6,7) GROUP BY role_id;

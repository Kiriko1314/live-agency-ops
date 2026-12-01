-- 演示菜单/账号/测试表清理 v2（改用实表暂存绕过 MySQL 临时表 reopen 限制）
DROP TABLE IF EXISTS _tmp_del_menu;
CREATE TABLE _tmp_del_menu (menu_id BIGINT PRIMARY KEY);

INSERT INTO _tmp_del_menu VALUES (2),(3),(4),(5),(6),(11616),(11618),(11630);
INSERT INTO _tmp_del_menu
  SELECT m.menu_id FROM sys_menu m JOIN _tmp_del_menu d ON m.parent_id = d.menu_id
  WHERE NOT EXISTS (SELECT 1 FROM _tmp_del_menu WHERE menu_id = m.menu_id);
INSERT INTO _tmp_del_menu
  SELECT m.menu_id FROM sys_menu m JOIN _tmp_del_menu d ON m.parent_id = d.menu_id
  WHERE NOT EXISTS (SELECT 1 FROM _tmp_del_menu WHERE menu_id = m.menu_id);
INSERT INTO _tmp_del_menu
  SELECT m.menu_id FROM sys_menu m JOIN _tmp_del_menu d ON m.parent_id = d.menu_id
  WHERE NOT EXISTS (SELECT 1 FROM _tmp_del_menu WHERE menu_id = m.menu_id);
INSERT INTO _tmp_del_menu
  SELECT m.menu_id FROM sys_menu m JOIN _tmp_del_menu d ON m.parent_id = d.menu_id
  WHERE NOT EXISTS (SELECT 1 FROM _tmp_del_menu WHERE menu_id = m.menu_id);
INSERT INTO _tmp_del_menu
  SELECT m.menu_id FROM sys_menu m JOIN _tmp_del_menu d ON m.parent_id = d.menu_id
  WHERE NOT EXISTS (SELECT 1 FROM _tmp_del_menu WHERE menu_id = m.menu_id);

SELECT '危险项检查(应为空)' AS chk, GROUP_CONCAT(menu_id) AS ids FROM _tmp_del_menu
  WHERE menu_id IN (1, 100, 101, 102, 103, 104, 105, 106, 107, 108, 130, 131, 132, 133, 500, 501)
     OR menu_id >= 900000000;
SELECT '待删菜单数' AS info, COUNT(*) AS cnt FROM _tmp_del_menu;

DELETE FROM sys_role_menu WHERE menu_id IN (SELECT menu_id FROM _tmp_del_menu);
DELETE FROM sys_menu WHERE menu_id IN (SELECT menu_id FROM _tmp_del_menu);
DROP TABLE _tmp_del_menu;

DELETE FROM sys_user_role WHERE user_id IN (3, 4);
DELETE FROM sys_user WHERE user_id IN (3, 4);
DELETE FROM sys_role_menu WHERE role_id IN (3, 4);
DELETE FROM sys_role WHERE role_id IN (3, 4);

DROP TABLE IF EXISTS test_demo, test_leave, test_tree;

UPDATE sys_menu SET menu_name = '主播管理' WHERE menu_id = 900000001;
UPDATE sys_menu SET menu_name = '运营管理' WHERE menu_id = 900000002;
UPDATE sys_menu SET menu_name = '审查中心' WHERE menu_id = 900000003;

SELECT menu_id, menu_name FROM sys_menu WHERE parent_id = 0 ORDER BY menu_id;
SELECT user_id, user_name, nick_name FROM sys_user;
SELECT role_id, role_name, role_key FROM sys_role;
SHOW TABLES LIKE 'test_%';

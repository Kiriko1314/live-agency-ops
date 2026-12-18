-- stageAI_batch1_guard_and_orphans_rollback.sql
DELETE FROM t_material WHERE material_id = 2133900000000000002;
DELETE FROM t_violation WHERE violation_id IN (900003,900004,900005,900006,900010,10001,10002,10003,10004,10005,10006);
-- 菜单隐藏态为既有策略，回滚不恢复显示；如需显式恢复执行下句：
-- UPDATE sys_menu SET visible = '0' WHERE menu_id IN (900000023, 2118641524396388354);

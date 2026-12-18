-- stageAK_calibration_menu_rollback.sql
DELETE FROM sys_role_menu WHERE menu_id = 900000066;
DELETE FROM sys_menu WHERE menu_id = 900000066;

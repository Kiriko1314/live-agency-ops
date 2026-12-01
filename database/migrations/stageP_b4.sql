-- 产品面扩容 · B4：主播成长/排行榜/选品/结算
-- 1) t_anchor_training 扩列（课程关联/分数/状态），幂等
-- 2) 四个新页面菜单放开可见
SET NAMES utf8mb4;

SET @c := (SELECT COUNT(*) FROM information_schema.columns
           WHERE table_schema = DATABASE() AND table_name = 't_anchor_training' AND column_name = 'course_id');
SET @s := IF(@c = 0,
  'ALTER TABLE t_anchor_training ADD COLUMN course_id BIGINT NULL COMMENT ''关联课程(t_course.id)''',
  'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c := (SELECT COUNT(*) FROM information_schema.columns
           WHERE table_schema = DATABASE() AND table_name = 't_anchor_training' AND column_name = 'score');
SET @s := IF(@c = 0,
  'ALTER TABLE t_anchor_training ADD COLUMN score INT NULL COMMENT ''考核分数''',
  'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c := (SELECT COUNT(*) FROM information_schema.columns
           WHERE table_schema = DATABASE() AND table_name = 't_anchor_training' AND column_name = 'status');
SET @s := IF(@c = 0,
  'ALTER TABLE t_anchor_training ADD COLUMN status VARCHAR(16) DEFAULT ''已完成'' COMMENT ''已报名/进行中/已完成''',
  'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

UPDATE sys_menu SET visible = '0' WHERE menu_id IN (900000044, 900000045, 900000046, 900000047);
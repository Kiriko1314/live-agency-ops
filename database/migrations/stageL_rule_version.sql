-- Batch5 rechecker 治理闭环：规则/规则包发布状态列（版本治理），整改指派/复审复用既有 status/ownerId
-- 幂等：列用 information_schema 守卫；种子用 WHERE 限定。

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_rule' AND COLUMN_NAME = 'pub_status');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_rule ADD COLUMN pub_status VARCHAR(20) NOT NULL DEFAULT ''published'' COMMENT ''发布状态 draft/published/retired'' AFTER enabled',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist2 := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_rule_pack' AND COLUMN_NAME = 'pub_status');
SET @sql2 := IF(@exist2 = 0,
  'ALTER TABLE t_rule_pack ADD COLUMN pub_status VARCHAR(20) NOT NULL DEFAULT ''published'' COMMENT ''发布状态 draft/published/retired'' AFTER enabled',
  'SELECT 1');
PREPARE stmt2 FROM @sql2; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;

UPDATE t_rule SET pub_status = 'published' WHERE pub_status IS NULL OR pub_status = '';
UPDATE t_rule_pack SET pub_status = 'published' WHERE pub_status IS NULL OR pub_status = '';

-- 治理类留痕(规则发布/整改指派/复审)不绑定审查任务，task_id 允许为空
ALTER TABLE t_review_trace MODIFY COLUMN task_id BIGINT NULL COMMENT '审查任务ID(→t_review_task)，治理类留痕可为空';
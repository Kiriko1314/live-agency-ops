-- 合规复核闭环：任务接单、人工判定、整改稿/附件、复核结论、动作流水
-- 幂等：列用 information_schema 守卫；表用 CREATE IF NOT EXISTS。

-- 1) 审查任务：接单人、结论、意见、整改稿、附件、人工判定快照
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'assignee_id');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN assignee_id BIGINT NULL COMMENT ''接单复核员ID'' AFTER status',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'assignee_name');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN assignee_name VARCHAR(50) NULL COMMENT ''接单复核员'' AFTER assignee_id',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'claimed_at');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN claimed_at DATETIME NULL COMMENT ''接单时间'' AFTER assignee_name',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'conclusion');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN conclusion VARCHAR(16) NULL COMMENT ''复核结论(通过/驳回)'' AFTER claimed_at',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'review_comment');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN review_comment VARCHAR(500) NULL COMMENT ''复核意见/驳回原因'' AFTER conclusion',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'reviewed_at');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN reviewed_at DATETIME NULL COMMENT ''复核完成时间'' AFTER review_comment',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'revised_content');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN revised_content LONGTEXT NULL COMMENT ''复核整改稿'' AFTER reviewed_at',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'attachments');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN attachments TEXT NULL COMMENT ''整改附件JSON'' AFTER revised_content',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'human_checks');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN human_checks TEXT NULL COMMENT ''人工判定快照JSON'' AFTER attachments',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2) 违规项：人工判定结果
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation' AND COLUMN_NAME = 'human_result');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_violation ADD COLUMN human_result VARCHAR(16) NOT NULL DEFAULT ''待确认'' COMMENT ''人工判定(待确认/确认/误报)'' AFTER severity',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation' AND COLUMN_NAME = 'human_note');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_violation ADD COLUMN human_note VARCHAR(255) NULL COMMENT ''人工判定备注'' AFTER human_result',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_violation' AND COLUMN_NAME = 'reviewed_at');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_violation ADD COLUMN reviewed_at DATETIME NULL COMMENT ''人工判定时间'' AFTER human_note',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3) 复核动作流水
CREATE TABLE IF NOT EXISTS t_review_action (
  action_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '动作ID',
  task_id     BIGINT       NOT NULL COMMENT '审查任务ID',
  material_id BIGINT       NULL COMMENT '素材ID',
  action      VARCHAR(32)  NOT NULL COMMENT '动作(接单/保存整改稿/上传附件/提交复核)',
  detail      VARCHAR(1000) NULL COMMENT '动作摘要',
  actor_id    BIGINT       NULL COMMENT '操作人ID',
  actor_name  VARCHAR(50)  NULL COMMENT '操作人',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '动作时间',
  deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (action_id),
  KEY idx_task (task_id),
  KEY idx_material (material_id)
) COMMENT = '复核动作流水';
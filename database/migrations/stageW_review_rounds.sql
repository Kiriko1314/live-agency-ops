-- 按轮次审查：同一任务下保存 原稿 R1 / 整改稿 R2 / R3 ...
-- 幂等：字段存在性守卫；表 CREATE IF NOT EXISTS。

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_review_task' AND COLUMN_NAME = 'current_round_id');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_review_task ADD COLUMN current_round_id BIGINT NULL COMMENT ''当前审查轮次ID'' AFTER conclusion',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS t_review_round (
  round_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '轮次ID',
  task_id         BIGINT       NOT NULL COMMENT '审查任务ID',
  material_id     BIGINT       NOT NULL COMMENT '素材ID',
  round_no        INT          NOT NULL COMMENT '轮次序号',
  source          VARCHAR(16)  NOT NULL DEFAULT '原稿' COMMENT '本轮来源(原稿/整改稿)',
  content         LONGTEXT     NOT NULL COMMENT '本轮审查正文',
  risk_score      INT          NULL COMMENT '本轮风险分',
  risk_level      VARCHAR(8)   NULL COMMENT '本轮风险等级',
  violation_count INT          NULL COMMENT '本轮命中数',
  status          VARCHAR(16)  NOT NULL DEFAULT '当前' COMMENT '当前/历史/已归档/已驳回',
  actor_id        BIGINT       NULL COMMENT '提交人ID',
  actor_name      VARCHAR(50)  NULL COMMENT '提交人',
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (round_id),
  KEY idx_task (task_id),
  KEY idx_material (material_id)
) COMMENT = '审查轮次快照';
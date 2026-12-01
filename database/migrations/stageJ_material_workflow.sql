-- Batch3 operator 内容生产闭环：复用 t_material.review_status 状态机（未提交/待初审/待复核/待审批/已归档/已驳回），
-- 仅补「合规自检结果」列；送审动作在后端置 review_status=待复核 并建 t_review_task。
-- 幂等：列存在性用 information_schema 守卫；种子用 LIMIT 限定。

SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_material' AND COLUMN_NAME = 'self_check_result');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_material ADD COLUMN self_check_result VARCHAR(500) NULL COMMENT ''合规自检结果'' AFTER review_status',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 演示就绪：保证有两条「未提交」草稿供 operator 走 自检→送审
UPDATE t_material SET review_status = '未提交', self_check_result = NULL
ORDER BY material_id ASC LIMIT 2;
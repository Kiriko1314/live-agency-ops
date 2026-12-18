-- stageAJ_calibration_backfill_rollback.sql
DELETE FROM t_recheck_mark WHERE mark_id BETWEEN 2026121800000000001 AND 2026121800000000999;
UPDATE t_violation SET rule_id=NULL WHERE rule_id IS NOT NULL;
-- 列保留不删（回滚后校准台 TOP10 退化为按引擎路径聚合）：
-- ALTER TABLE t_violation DROP INDEX idx_violation_rule, DROP COLUMN rule_id;

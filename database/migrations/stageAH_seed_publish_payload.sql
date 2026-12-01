-- ============================================================
-- stageAH：把两张上播申请单的关联素材指到「确实已归档」的文案（2026-11-26）
-- 起因：种子单 #1 payload.materialId=1（面膜，状态=待复核）、#4 payload.materialId=3（养生茶，待复核）。
--       上播链守卫要求素材必须已归档，实测经理批准时会被第二道守卫挡下：
--       「素材当前状态为「待复核」，未归档的文案不能安排上播」。
--       种子数据是审查流程改造之前手搓的，与现行口径不自洽。
-- 处置：#1 → 粉底液（anchor 1 林小满，已归档，正好配「美妆专场」）
--       #4 → 牛肉干（anchor 3，已归档，配「坚果礼盒专场」）
--       两张单都刻意保留 payload 里没有 scheduleId，用来演示「经理批准时定档期」这个新出口。
-- 回滚：stageAH_seed_publish_payload_rollback.sql
-- ============================================================

UPDATE t_workflow_request
SET payload = JSON_SET(payload, '$.materialId', 2122700000000000009),
    related_id = 2122700000000000009,
    updated_at = NOW()
WHERE request_id = 1;

UPDATE t_workflow_request
SET payload = JSON_SET(payload, '$.materialId', 2122700000000000021),
    related_id = 2122700000000000021,
    updated_at = NOW()
WHERE request_id = 4;

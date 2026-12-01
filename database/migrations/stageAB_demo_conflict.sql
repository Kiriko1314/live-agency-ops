-- 演示种子：给经理的「排期冲突裁决」准备一对冲突档期（幂等）
INSERT INTO t_schedule (schedule_id, anchor_id, studio_id, slot_start, slot_end, conflict_flag, created_at, updated_at, deleted)
SELECT 910000001, 101, 2, '2026-12-03 19:00:00', '2026-12-03 21:00:00', 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM t_schedule WHERE schedule_id = 910000001);
INSERT INTO t_schedule (schedule_id, anchor_id, studio_id, slot_start, slot_end, conflict_flag, created_at, updated_at, deleted)
SELECT 910000002, 101, 1, '2026-12-03 20:00:00', '2026-12-03 22:00:00', 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM t_schedule WHERE schedule_id = 910000002);

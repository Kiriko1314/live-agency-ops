-- ============================================================
-- stageAF：合规画像「整改时效维度」口径收紧（2026-11-26 收尾自检）
-- 问题：v_profile_dims 原先对 t_rectify 里任何 deleted=0 的行都计数，
--       而整改看板之外的裸 CRUD 曾允许手填「状态=已完成」；done_at 为 NULL 又按按期计，
--       于是手工造一行就能把某主播的合规画像抬分，且一键自检的「画像口径一致」不变量抓不到
--       （它比的是 t_profile 与视图是否一致，造的数据两边一起变）。
-- 处置：只统计有违规挂钩（violation_id is not null）的整改行 —— 那才是审查流程产生的账。
--       裸 CRUD 接口同时在控制器层被拒（RectifyController / ViolationController）。
-- 实测影响：现库 18 条整改全部 violation_id 非空 → 演示数字零变动，只挡未来的手填行。
-- 回滚：stageAF_profile_dims_scope_rollback.sql
-- ============================================================

CREATE OR REPLACE VIEW v_profile_dims AS
SELECT a.anchor_id,
       CAST(LEAST(100, GREATEST(0, ROUND(
           CASE WHEN COALESCE(r.closed, 0) = 0 THEN 100
                ELSE 100 * COALESCE(r.ontime, 0) / r.closed END
           - 10 * COALESCE(r.overdue, 0)
       ))) AS SIGNED)                                   AS dim_rectify,
       CAST(LEAST(100, GREATEST(0, 100 - 10 * COALESCE(v.confirmed, 0))) AS SIGNED)
                                                        AS dim_overturn
FROM t_anchor a
LEFT JOIN (
    SELECT rt.owner_id AS anchor_id,
           SUM(rt.status IN ('已完成', '已销项')) AS closed,
           SUM(rt.status IN ('已完成', '已销项')
               AND (rt.deadline IS NULL OR rt.done_at IS NULL OR rt.done_at <= rt.deadline)) AS ontime,
           SUM(rt.status NOT IN ('已完成', '已销项')
               AND rt.deadline IS NOT NULL AND rt.deadline < CURDATE()) AS overdue
    FROM t_rectify rt
    WHERE rt.deleted = 0
      -- 本次唯一改动：只认审查流程产生的整改（有违规挂钩）。手填无挂钩的行不再进分母。
      AND rt.violation_id IS NOT NULL
    GROUP BY rt.owner_id
) r ON r.anchor_id = a.anchor_id
LEFT JOIN (
    SELECT m.owner_id AS anchor_id,
           SUM(v.human_result = '确认') AS confirmed
    FROM t_violation v
    JOIN t_review_task t ON t.task_id = v.task_id AND t.deleted = 0
    JOIN t_material m ON m.material_id = t.material_id AND m.deleted = 0
    WHERE v.deleted = 0
    GROUP BY m.owner_id
) v ON v.anchor_id = a.anchor_id
WHERE a.deleted = 0;

-- 视图口径变了，把已落库的画像按新口径刷一遍（与 ProfileDimService.recalc 同一套 SQL 语义）
UPDATE t_profile p
JOIN v_profile_dims d ON d.anchor_id = p.anchor_id
SET p.dim_rectify = d.dim_rectify,
    p.dim_overturn = d.dim_overturn,
    p.updated_at = NOW();

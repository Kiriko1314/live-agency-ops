-- stageAF 回滚：恢复 2026-11-25 版的 v_profile_dims（不按 violation 挂钩过滤）并刷新画像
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

UPDATE t_profile p
JOIN v_profile_dims d ON d.anchor_id = p.anchor_id
SET p.dim_rectify = d.dim_rectify,
    p.dim_overturn = d.dim_overturn,
    p.updated_at = NOW();

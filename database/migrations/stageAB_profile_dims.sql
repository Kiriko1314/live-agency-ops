-- stageAB：画像两个死维度的实算口径
-- 背景：t_profile.dim_rectify（整改时效）与 dim_overturn（复核推翻）此前只在建档时写死 100，
--       全系统没有任何业务动作更新它们，但主播画像雷达图、画像列表和「稳健运营」徽章都在读这两个值
--       ——等于在展示一个恒真的度量（徽章对每个主播都亮）。
-- 口径与 SurfaceMapper 既有的整改统计保持一致：结项 = 已完成 / 已销项；逾期 = 未结项且已过 deadline。
-- 公式只写在这一处（视图），Java 侧 ProfileDimService 与下面的全量回填都读它，避免两处漂移。
-- 依赖：须在 stageAC（t_rectify.done_at 列）之后执行。
--
--   dim_rectify  = clamp( 结项按期率 − 10 × 逾期未结项数 )
--                  结项按期率 = 无结项记录时按 100 计；否则 100 × 按期结项数 / 结项数
--                  按期 = 结项且（无期限 或 done_at 无记录 或 done_at <= deadline）
--                        done_at 为 NULL 属历史数据，没有证据判迟交时按按期处理，不凭空扣分
--   dim_overturn = clamp( 100 − 10 × 人工判定为「确认」的违规条数 )   判为误报的不扣分
-- 回滚见 stageAB_profile_dims_rollback.sql

CREATE OR REPLACE VIEW v_profile_dims AS
SELECT a.anchor_id                                                                             AS anchor_id,
       CAST(LEAST(100, GREATEST(0, ROUND(
               (CASE WHEN COALESCE(r.closed, 0) = 0 THEN 100
                     ELSE 100 * COALESCE(r.ontime, 0) / r.closed END)
                 - 10 * COALESCE(r.overdue, 0)
           ))) AS SIGNED)                                                                      AS dim_rectify,
       CAST(LEAST(100, GREATEST(0, 100 - 10 * COALESCE(v.confirmed, 0))) AS SIGNED)            AS dim_overturn
FROM t_anchor a
         LEFT JOIN (SELECT owner_id                                                                       AS anchor_id,
                           SUM(status IN ('已完成', '已销项'))                                            AS closed,
                           SUM(status IN ('已完成', '已销项')
                               AND (deadline IS NULL OR done_at IS NULL OR done_at <= deadline))           AS ontime,
                           SUM(status NOT IN ('已完成', '已销项')
                               AND deadline IS NOT NULL
                               AND deadline < CURDATE())                                                  AS overdue
                    FROM t_rectify
                    WHERE deleted = 0
                    GROUP BY owner_id) r ON r.anchor_id = a.anchor_id
         LEFT JOIN (SELECT m.owner_id                                          AS anchor_id,
                           SUM(v.human_result = '确认') AS confirmed
                    FROM t_violation v
                             JOIN t_review_task t ON t.task_id = v.task_id AND t.deleted = 0
                             JOIN t_material m ON m.material_id = t.material_id AND m.deleted = 0
                    WHERE v.deleted = 0
                    GROUP BY m.owner_id) v ON v.anchor_id = a.anchor_id
WHERE a.deleted = 0;

-- 一次性回填：把现存画像从常量 100 换成按上面口径算出来的真实值
UPDATE t_profile p
    JOIN v_profile_dims d ON d.anchor_id = p.anchor_id
SET p.dim_rectify  = d.dim_rectify,
    p.dim_overturn = d.dim_overturn,
    p.updated_at   = NOW();

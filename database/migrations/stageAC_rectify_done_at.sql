-- stageAC：整改任务补「真结项时间」
-- 背景：画像 dim_rectify 要判「按期销项」，但 t_rectify 没有结项时间列。
--       早期口径想用 updated_at 代理，实测不可靠——updated_at 任何字段改动都会刷新，
--       且种子数据里 deadline 普遍早于 updated_at，会把大半主播误算成「全部迟交」（dim_rectify=0）。
-- 本列只在状态进入 已完成/已销项 时写入，退回整改中时清空。
-- 历史数据本列为 NULL：没有证据判定迟交时按按期处理（见 v_profile_dims 口径），不凭空扣分。
-- 回滚见 stageAC_rectify_done_at_rollback.sql

ALTER TABLE t_rectify
    ADD COLUMN done_at DATETIME NULL COMMENT '结项时间（状态进入已完成/已销项时写入，退回时清空）' AFTER deadline;

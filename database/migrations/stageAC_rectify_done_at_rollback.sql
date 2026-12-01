-- stageAC 回滚：删掉本次新增的列
ALTER TABLE t_rectify DROP COLUMN done_at;

-- stageAB 回滚：删掉视图即可。
-- 注意：回填改过 t_profile.dim_rectify / dim_overturn 的值，回滚公式本身不回滚数据；
-- 要回到原始数值请用 _chk/demo_reset.py restore 到 stageAB 之前的快照。
DROP VIEW IF EXISTS v_profile_dims;

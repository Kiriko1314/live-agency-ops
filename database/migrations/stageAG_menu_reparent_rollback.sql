-- stageAG 回滚：把「合同变更/续约记录」挪回原父节点。
-- 原始行取自 snap-20261126-095755.sql：parent_id=900000001, order_num=1, path='contractRenewal'（已核实，非推测）。
-- 注意：挪回去之后这页再次变成「无路由可进」——RuoYi 的 getRouters 不给 C 型叶子页下挂子页生成路由，
--       这正是 11-27 把它挪到 商单客户(M) 目录下的原因。
UPDATE sys_menu
SET parent_id = 900000001,
    order_num = 1,
    path      = 'contractRenewal'
WHERE menu_id = 2118641520197890049;

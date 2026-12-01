-- ============================================================
-- stageAE：合同变更/续约链补全 + 断头授权收敛（2026-11-26 收尾自检）
-- 依据：38 张业务表扫描出 t_contract_renewal 是孤岛（除自身 CRUD 无任何读取方），
--       且控制器全文没碰过 end_date —— 登记续约后合同到期日照旧、预警照旧报。
-- 幂等：列已存在时 ALTER 会报错，执行前先看 _chk/_dbq.txt 的 describe 结果。
-- 回滚：stageAE_contract_chain_rollback.sql
-- ============================================================

-- 1) 续约需要「新到期日」才能回写合同，原表只有前后佣金比例，没有可回写的到期日字段
ALTER TABLE t_contract_renewal
    ADD COLUMN new_end_date DATE NULL COMMENT '续约后新到期日(回写t_contract.end_date)' AFTER effective_date;

-- 2) 整改/违规的裸 CRUD 已在控制器层拒绝手工写入（数据只能由审查流程产生），
--    对应的按钮授权留着就是「有权限但必然失败」的误导，收掉。
--    注意保留 business:rectify:edit —— 整改看板的 assign/reReview 用的就是它，撤了看板就废。
DELETE rm FROM sys_role_menu rm
    JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE m.perms IN ('business:rectify:add', 'business:rectify:remove',
                  'business:violation:add', 'business:violation:edit', 'business:violation:remove');

-- 3) 合同变更/续约记录：合同的归属角色是经理，此前这页只授权给操作员且菜单隐藏，
--    等于「能改合同佣金率的人看不到入口，看得到合同的人没有工具」。
UPDATE sys_menu SET visible = '0' WHERE menu_id = 2118641520197890049;

DELETE rm FROM sys_role_menu rm
    JOIN sys_role r ON r.role_id = rm.role_id
    JOIN sys_menu m ON m.menu_id = rm.menu_id
WHERE r.role_key = 'operator'
  AND m.menu_id IN (2118641520197890049, 2118641520197890050, 2118641520197890051,
                    2118641520197890052, 2118641520197890053, 2118641520197890054);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
JOIN sys_menu m ON m.menu_id IN (2118641520197890049, 2118641520197890050, 2118641520197890051,
                                 2118641520197890052, 2118641520197890053, 2118641520197890054)
WHERE r.role_key = 'manager';

-- 4) 同一个 business/anchor/index 挂了两个菜单节点（/talent/anchors 与 /anchors/anchor），
--    后者是历史残留，隐藏状态留着会让「同一页面两条路由」在排障时反复迷惑人。置停用不删，可反悔。
UPDATE sys_menu SET status = '1' WHERE menu_id = 2118641515898728450;

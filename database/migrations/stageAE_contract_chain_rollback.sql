-- stageAE 回滚：恢复列、授权与菜单状态
ALTER TABLE t_contract_renewal DROP COLUMN new_end_date;

-- 还原复核员的整改/违规按钮授权（2026-11-26 之前它们都在）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
    (7, 2118641525193306115),  -- business:rectify:add
    (7, 2118641525193306117),  -- business:rectify:remove
    (7, 2118641529853177860),  -- business:violation:add
    (7, 2118641529853177861),  -- business:violation:edit
    (7, 2118641529853177862);  -- business:violation:remove

-- 合同变更/续约菜单交回操作员、撤经理授权、菜单重新隐藏
UPDATE sys_menu SET visible = '1' WHERE menu_id = 2118641520197890049;

DELETE rm FROM sys_role_menu rm
    JOIN sys_role r ON r.role_id = rm.role_id
WHERE r.role_key = 'manager'
  AND rm.menu_id IN (2118641520197890049, 2118641520197890050, 2118641520197890051,
                     2118641520197890052, 2118641520197890053, 2118641520197890054);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
JOIN sys_menu m ON m.menu_id IN (2118641520197890049, 2118641520197890050, 2118641520197890051,
                                 2118641520197890052, 2118641520197890053, 2118641520197890054)
WHERE r.role_key = 'operator';

UPDATE sys_menu SET status = '0' WHERE menu_id = 2118641515898728450;

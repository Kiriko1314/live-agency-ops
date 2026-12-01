-- 产品面扩容 · 权限修补：操作员跨页只读依赖
-- 根因：排期页下拉需读商单、主播画像页需读评分明细，但这两个权限只挂在 C 级页面菜单上，
--       操作员按角色设计不持有这些页面 → 页内并行请求 403 → 整页空数据+无权限提示。
-- 修法：F 级按钮菜单只授接口读权限，不开放页面；幂等。
SET NAMES utf8mb4;

DELETE FROM sys_role_menu WHERE menu_id IN (900000051, 900000052);
DELETE FROM sys_menu      WHERE menu_id IN (900000051, 900000052);

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(900000051, '商单只读(排期关联)',     2118641527890243586, 10, '', '', '', 1, 0, 'F', '0', '0', 'business:order:list',      '#', 103, 1, NOW(), NULL, NULL, '排期页下拉需读商单，不开放商单页'),
(900000052, '评分明细只读(画像关联)', 2118641515898728450, 10, '', '', '', 1, 0, 'F', '0', '0', 'business:scoreDetail:list', '#', 103, 1, NOW(), NULL, NULL, '主播画像页需读评分明细，不开放明细页');

INSERT INTO sys_role_menu (role_id, menu_id) VALUES (5, 900000051), (5, 900000052);
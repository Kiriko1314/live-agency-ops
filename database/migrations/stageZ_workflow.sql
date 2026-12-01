-- 跨角色流程中心：上播申请 / 规则变更 / 异常处置
-- 幂等：表 IF NOT EXISTS，种子显式 ID + INSERT IGNORE
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS t_workflow_request (
  request_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  type VARCHAR(32) NOT NULL COMMENT 'PUBLISH/RULE_CHANGE/EXCEPTION',
  title VARCHAR(200) NOT NULL,
  initiator_id BIGINT DEFAULT NULL,
  initiator_name VARCHAR(50) DEFAULT NULL,
  initiator_role VARCHAR(32) DEFAULT NULL,
  current_role VARCHAR(32) DEFAULT NULL,
  status VARCHAR(32) NOT NULL COMMENT 'PENDING_MANAGER/PENDING_ADMIN/PENDING_HANDLER/RETURNED/APPROVED/PUBLISHED/COMPLETED/CLOSED',
  payload TEXT,
  related_id BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (request_id),
  KEY idx_wf_current (current_role, status),
  KEY idx_wf_initiator (initiator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨角色流程单';

CREATE TABLE IF NOT EXISTS t_workflow_action (
  action_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  request_id BIGINT UNSIGNED NOT NULL,
  action VARCHAR(32) NOT NULL,
  from_role VARCHAR(32) DEFAULT NULL,
  to_role VARCHAR(32) DEFAULT NULL,
  actor_id BIGINT DEFAULT NULL,
  actor_name VARCHAR(50) DEFAULT NULL,
  comment VARCHAR(500) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (action_id),
  KEY idx_wf_action_request (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程动作时间线';

INSERT IGNORE INTO t_workflow_request
(request_id,type,title,initiator_id,initiator_name,initiator_role,current_role,status,payload,related_id,created_at,updated_at,deleted) VALUES
(1,'PUBLISH','林小满 11-18 美妆专场上播申请',5,'内容操作员','operator','manager','PENDING_MANAGER',
 '{"materialId":1,"desiredSlot":"2026-11-18 19:00","note":"美妆专场，内容已过合规，请确认档期。"}',1,NOW(),NOW(),0),
(2,'RULE_CHANGE','新增“全网最低”变体规则',7,'合规复核员','rechecker','admin','PENDING_ADMIN',
 '{"pattern":"全网最低","ruleType":"绝对化用语","severity":"高","reason":"近期直播中反复出现变体，建议新增规则。"}',NULL,NOW(),NOW(),0),
(3,'EXCEPTION','逾期结算单处置',6,'运营经理','manager','operator','PENDING_HANDLER',
 '{"assigneeRole":"operator","alertKind":"settlement","note":"结算单逾期，请核对后回复。"}',NULL,NOW(),NOW(),0),
(4,'PUBLISH','坚果礼盒专场上播申请',5,'内容操作员','operator','operator','RETURNED',
 '{"materialId":3,"desiredSlot":"2026-11-19 20:00","note":"坚果礼盒专场，请确认排期。"}',3,NOW(),NOW(),0);

INSERT IGNORE INTO t_workflow_action
(action_id,request_id,action,from_role,to_role,actor_id,actor_name,comment,created_at) VALUES
(1,1,'提交','operator','manager',5,'内容操作员','内容已过合规，申请上播。',NOW()),
(2,2,'提交','rechecker','admin',7,'合规复核员','近 7 天命中 4 次，建议新增规则。',NOW()),
(3,3,'提交','manager','operator',6,'运营经理','请核对结算单并提交处置回执。',NOW()),
(4,4,'提交','operator','manager',5,'内容操作员','申请坚果礼盒专场。',NOW()),
(5,4,'退回','manager','operator',6,'运营经理','档期与现有场次冲突，请调整后重提。',NOW());

DELETE FROM sys_role_menu WHERE menu_id = 900000057;
DELETE FROM sys_menu WHERE menu_id = 900000057;
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(900000057, '流程中心', 900000034, 4, 'workflow', 'business/workflow/index', '', 1, 0,
 'C', '0', '0', 'business:workflow:list', 'guide', 103, 1, NOW(), NULL, NULL, '上播/规则/异常跨角色流转');
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,900000057),(5,900000057),(6,900000057),(7,900000057);

-- 产品面扩容 · B1：六域分组、10 个页面入口、7 张新表
-- 依赖：无（在现有库 live_agency 上执行）
-- 幂等：重复执行会重建本脚本新增的菜单与授权；表为 IF NOT EXISTS

SET NAMES utf8mb4;

/* ============ 1. 新表 ============ */

CREATE TABLE IF NOT EXISTS t_live_metric (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  session_id    BIGINT       NOT NULL COMMENT '直播场次',
  stat_time     DATETIME     NOT NULL COMMENT '统计时刻（分钟）',
  online        INT          DEFAULT 0 COMMENT '实时在线',
  viewers       INT          DEFAULT 0 COMMENT '累计观看',
  enter_rate    DECIMAL(6,2) DEFAULT 0 COMMENT '进入率%',
  click_rate    DECIMAL(6,2) DEFAULT 0 COMMENT '点击率%',
  gmv           DECIMAL(12,2) DEFAULT 0 COMMENT '累计成交',
  comments      INT          DEFAULT 0 COMMENT '评论数',
  likes         INT          DEFAULT 0 COMMENT '点赞数',
  event_type    VARCHAR(20)  DEFAULT NULL COMMENT '讲解/上架/预警/违规/上下场',
  event_label   VARCHAR(64)  DEFAULT NULL COMMENT '事件文案',
  event_ref_id  BIGINT       DEFAULT NULL COMMENT '关联业务ID',
  created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_session_time (session_id, stat_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直播分钟级指标与事件';

CREATE TABLE IF NOT EXISTS t_product (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  product_name     VARCHAR(128) NOT NULL,
  category         VARCHAR(64)  DEFAULT NULL,
  price            DECIMAL(10,2) DEFAULT 0,
  cost             DECIMAL(10,2) DEFAULT 0,
  commission_rate  DECIMAL(5,2)  DEFAULT 0 COMMENT '佣金率%',
  stock            INT           DEFAULT 0,
  supplier         VARCHAR(128)  DEFAULT NULL,
  risk_level       VARCHAR(8)    DEFAULT '低' COMMENT '低/中/高',
  cover            VARCHAR(255)  DEFAULT NULL,
  status           VARCHAR(16)   DEFAULT '在库' COMMENT '在库/已下架/待预检',
  created_at       DATETIME      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选品商品库';

CREATE TABLE IF NOT EXISTS t_selection_plan (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  session_id    BIGINT       NOT NULL,
  product_id    BIGINT       NOT NULL,
  seq           INT          DEFAULT 1 COMMENT '出场顺序',
  slot_minutes  INT          DEFAULT 5 COMMENT '讲解时长',
  script_text   VARCHAR(500) DEFAULT NULL,
  status        VARCHAR(16)  DEFAULT '待讲' COMMENT '待讲/已讲/跳过',
  created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_session_seq (session_id, seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场次排品表';

CREATE TABLE IF NOT EXISTS t_settlement (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  order_id       BIGINT       NOT NULL,
  anchor_id      BIGINT       DEFAULT NULL,
  settle_amount  DECIMAL(12,2) DEFAULT 0 COMMENT '应结金额',
  platform_fee   DECIMAL(12,2) DEFAULT 0 COMMENT '平台费',
  anchor_share   DECIMAL(12,2) DEFAULT 0 COMMENT '主播分成',
  cost           DECIMAL(12,2) DEFAULT 0 COMMENT '执行成本',
  gross_profit   DECIMAL(12,2) DEFAULT 0 COMMENT '毛利',
  status         VARCHAR(16)  DEFAULT '待结算' COMMENT '待结算/已结算/逾期',
  due_date       DATE         DEFAULT NULL,
  settled_at     DATETIME     DEFAULT NULL,
  created_at     DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_due (status, due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商单分账结算';

CREATE TABLE IF NOT EXISTS t_course (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  title        VARCHAR(128) NOT NULL,
  type         VARCHAR(16)  DEFAULT '必修' COMMENT '必修/选修',
  duration_min INT          DEFAULT 30,
  required     TINYINT      DEFAULT 1,
  pass_score   INT          DEFAULT 60,
  cover        VARCHAR(255) DEFAULT NULL,
  description  VARCHAR(500) DEFAULT NULL,
  created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训课程目录';

CREATE TABLE IF NOT EXISTS t_notice (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  title       VARCHAR(128) NOT NULL,
  content     VARCHAR(500) DEFAULT NULL,
  type        VARCHAR(16)  DEFAULT '系统' COMMENT '系统/预警/审批',
  level       VARCHAR(8)   DEFAULT '普通' COMMENT '普通/重要/紧急',
  target_role VARCHAR(20)  DEFAULT 'all' COMMENT 'all/operator/manager/rechecker',
  created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_role_time (target_role, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息中心通知';

CREATE TABLE IF NOT EXISTS t_notice_read (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  user_id    BIGINT   NOT NULL,
  notice_id  BIGINT   NOT NULL,
  read_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_notice (user_id, notice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读';

/* t_client 增加省份（地图用），幂等 */
SET @c := (SELECT COUNT(*) FROM information_schema.columns
           WHERE table_schema = DATABASE() AND table_name = 't_client' AND column_name = 'province');
SET @s := IF(@c = 0,
  'ALTER TABLE t_client ADD COLUMN province varchar(32) NULL COMMENT ''所属省份''',
  'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

/* ============ 2. 菜单：5 个分组 + 9 个新页面（先隐藏） ============ */

DELETE FROM sys_role_menu WHERE menu_id BETWEEN 900000031 AND 900000049;
DELETE FROM sys_menu      WHERE menu_id BETWEEN 900000031 AND 900000049;

INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
 menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(900000034, '我的工作', 0, 1, 'mine',       NULL, '', 1, 0, 'M', '0', '0', NULL, 'user',       103, 1, NOW(), NULL, NULL, '六域导航'),
(900000031, '直播运营', 0, 2, 'liveOps',    NULL, '', 1, 0, 'M', '0', '0', NULL, 'monitor',    103, 1, NOW(), NULL, NULL, '六域导航'),
(900000032, '主播经纪', 0, 3, 'talent',     NULL, '', 1, 0, 'M', '0', '0', NULL, 'peoples',    103, 1, NOW(), NULL, NULL, '六域导航'),
(900000033, '选品结算', 0, 4, 'supply',     NULL, '', 1, 0, 'M', '0', '0', NULL, 'shopping',   103, 1, NOW(), NULL, NULL, '六域导航'),
(900000035, '全局管理', 0, 7, 'govern',     NULL, '', 1, 0, 'M', '0', '0', NULL, 'tree',       103, 1, NOW(), NULL, NULL, '六域导航'),

(900000041, '直播作战室', 900000031, 1, 'room',      'business/live/room/index',        '', 1, 0, 'C', '1', '0', 'business:live:room',      'monitor',  103, 1, NOW(), NULL, NULL, '直播实时大屏'),
(900000042, '场次复盘',   900000031, 4, 'review',    'business/live/review/index',      '', 1, 0, 'C', '1', '0', 'business:live:review',    'chart',    103, 1, NOW(), NULL, NULL, '单场复盘报告'),

(900000044, '主播成长',   900000032, 2, 'growth',    'business/growth/index',           '', 1, 0, 'C', '1', '0', 'business:growth:list',    'education',103, 1, NOW(), NULL, NULL, '等级/能力/勋章/培训'),
(900000045, '绩效排行榜', 900000032, 3, 'rank',      'business/rank/index',             '', 1, 0, 'C', '1', '0', 'business:rank:list',      'chart',    103, 1, NOW(), NULL, NULL, '主播绩效榜单'),

(900000046, '选品中心',   900000033, 1, 'selection', 'business/selection/index',        '', 1, 0, 'C', '1', '0', 'business:selection:list', 'shopping', 103, 1, NOW(), NULL, NULL, '商品库与排品'),
(900000047, '结算中心',   900000033, 2, 'settlement','business/settlement/index',       '', 1, 0, 'C', '1', '0', 'business:settlement:list','money',    103, 1, NOW(), NULL, NULL, '分账与账期'),

(900000043, '合规驾驶舱', 900000003, 0, 'cockpit',   'business/complianceCockpit/index','', 1, 0, 'C', '1', '0', 'business:cockpit:compliance','chart',  103, 1, NOW(), NULL, NULL, '风险热力与趋势'),

(900000048, '我的待办',   900000034, 1, 'todo',      'business/todo/index',             '', 1, 0, 'C', '1', '0', 'business:todo:list',      'list',     103, 1, NOW(), NULL, NULL, '按角色聚合待办'),
(900000049, '消息中心',   900000034, 2, 'notice',    'business/notice/index',            '', 1, 0, 'C', '1', '0', 'business:notice:list',    'message',  103, 1, NOW(), NULL, NULL, '系统/预警/审批通知');

/* ============ 3. 既有页面归组（路径随之变化） ============ */

UPDATE sys_menu SET parent_id = 900000031, order_num = 2 WHERE menu_id = 900000015; -- 内容素材
UPDATE sys_menu SET parent_id = 900000031, order_num = 3 WHERE menu_id = 2118641527890243586; -- 直播排期
UPDATE sys_menu SET parent_id = 900000031, order_num = 5 WHERE menu_id = 900000016; -- 预警中心
UPDATE sys_menu SET parent_id = 900000031, order_num = 6 WHERE menu_id = 2118641529391804417; -- 直播场地
UPDATE sys_menu SET parent_id = 900000031, order_num = 7 WHERE menu_id = 2118641528804601857; -- 场次档案

UPDATE sys_menu SET parent_id = 900000032, order_num = 1 WHERE menu_id = 900000001; -- 主播中心

UPDATE sys_menu SET parent_id = 900000035, order_num = 1 WHERE menu_id = 900000018; -- 主线监督
UPDATE sys_menu SET parent_id = 900000035, order_num = 2 WHERE menu_id = 900000017; -- 操作审计

UPDATE sys_menu SET menu_name = '商单客户', order_num = 5, visible = '0' WHERE menu_id = 900000002;
UPDATE sys_menu SET menu_name = '合规审查', order_num = 6, visible = '0' WHERE menu_id = 900000003;

/* ============ 4. 授权：分组父菜单必须授给有子页面的角色 ============ */

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, 900000031 FROM sys_role_menu rm
WHERE rm.menu_id IN (900000041, 900000042, 900000015, 900000016, 2118641527890243586, 2118641529391804417, 2118641528804601857);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, 900000032 FROM sys_role_menu rm
WHERE rm.menu_id IN (900000001, 900000044, 900000045);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, 900000033 FROM sys_role_menu rm
WHERE rm.menu_id IN (900000046, 900000047);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, 900000034 FROM sys_role_menu rm
WHERE rm.menu_id IN (900000048, 900000049);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, 900000035 FROM sys_role_menu rm
WHERE rm.menu_id IN (900000017, 900000018);

/* 管理员：全部新页面 */
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(1, 900000034), (1, 900000031), (1, 900000032), (1, 900000033), (1, 900000035),
(1, 900000041), (1, 900000042), (1, 900000043), (1, 900000044), (1, 900000045),
(1, 900000046), (1, 900000047), (1, 900000048), (1, 900000049);

/* 内容操作员（5）：作战室、复盘、成长、选品、待办、消息 */
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(5, 900000034), (5, 900000031), (5, 900000032), (5, 900000033),
(5, 900000041), (5, 900000042), (5, 900000044),
(5, 900000046), (5, 900000048), (5, 900000049);

/* 运营经理（6）：全部业务页 + 合规驾驶舱 */
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(6, 900000034), (6, 900000031), (6, 900000032), (6, 900000033),
(6, 900000041), (6, 900000042), (6, 900000043), (6, 900000044), (6, 900000045),
(6, 900000046), (6, 900000047), (6, 900000048), (6, 900000049);

/* 合规复核员（7）：合规驾驶舱、复盘回看、作战室只读、待办、消息 */
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(7, 900000034), (7, 900000031),
(7, 900000041), (7, 900000042), (7, 900000043),
(7, 900000048), (7, 900000049);

/* ============ 5. 修正 ============ */
-- 工作台切换为经营驾驶舱（manager/admin 走新版，operator/rechecker 内部回退旧版）
UPDATE sys_menu SET component = 'business/cockpit/index' WHERE menu_id = 900000011;
-- 隐藏重复的内容素材菜单（保留 900000015）
UPDATE sys_menu SET visible = '1' WHERE menu_id = 2118641522831912961;
-- 合规驾驶舱排在工作台之前
UPDATE sys_menu SET order_num = 0 WHERE menu_id = 900000043;
UPDATE sys_menu SET order_num = 1 WHERE menu_id = 900000012;
-- 补齐父菜单授权
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(6, 900000003), (5, 2118641527890243586), (5, 2118641529391804417);
-- 作战室上线（B2）
UPDATE sys_menu SET visible = '0' WHERE menu_id = 900000041;
-- B3 上线：复盘与合规驾驶舱
UPDATE sys_menu SET visible = '0' WHERE menu_id IN (900000042, 900000043);

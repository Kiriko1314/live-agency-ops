-- 直播机构运营管理系统 · 业务表结构（38 张 t_* 表）
-- sys_/flow_/sj_/gen_ 由上游 RuoYi-Vue-Plus 脚手架脚本提供，此处不重复导出，
-- 以免重建时把脚手架的基线数据 DROP 掉。
DROP TABLE IF EXISTS `t_alert_triage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_alert_triage` (
  `triage_id` bigint NOT NULL COMMENT '分诊ID',
  `kind` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '预警类型 cert/contract/rectify',
  `source_id` bigint NOT NULL COMMENT '来源ID(证照/合同/整改)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'new' COMMENT 'new/triaged/assigned/closed',
  `assignee_role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '指派角色 operator/rechecker',
  `assignee_id` bigint DEFAULT NULL COMMENT '指派人ID',
  `note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分诊/指派备注',
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `deleted` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`triage_id`),
  UNIQUE KEY `uk_kind_source` (`kind`,`source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='预警分诊闭环覆盖表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_anchor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_anchor` (
  `anchor_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主播ID',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主播姓名/艺名',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '性别 0未知 1男 2女',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话',
  `platform` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '主要直播平台',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '主类目',
  `level` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '普通' COMMENT '等级(普通/金牌/头部)',
  `sign_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '未签约' COMMENT '签约状态(未签约/在约/解约)',
  `risk_score` int NOT NULL DEFAULT '100' COMMENT '合规风险分缓存(与t_profile.total_score同步)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`anchor_id`),
  KEY `idx_anchor_category` (`category`),
  KEY `idx_anchor_sign` (`sign_status`)
) ENGINE=InnoDB AUTO_INCREMENT=2119722103586426883 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主播档案';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_anchor_cert`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_anchor_cert` (
  `cert_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '证照ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `cert_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证照类型(身份证/行业资质/平台认证)',
  `cert_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '证照编号',
  `issue_date` date DEFAULT NULL COMMENT '签发日期',
  `expire_date` date DEFAULT NULL COMMENT '到期日期',
  `remind_flag` tinyint(1) NOT NULL DEFAULT '0' COMMENT '到期提醒是否已发 0否 1是',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`cert_id`),
  KEY `idx_cert_anchor` (`anchor_id`),
  KEY `idx_cert_expire` (`expire_date`)
) ENGINE=InnoDB AUTO_INCREMENT=2119721751239725059 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主播资质证照';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_anchor_training`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_anchor_training` (
  `training_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '培训记录ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `theme` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '培训主题',
  `train_date` date NOT NULL COMMENT '培训日期',
  `trainer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '讲师/组织人',
  `result` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '考核结果(合格/不合格/补考)',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `course_id` bigint DEFAULT NULL COMMENT '关联课程(t_course.id)',
  `score` int DEFAULT NULL COMMENT '考核分数',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '已完成' COMMENT '已报名/进行中/已完成',
  PRIMARY KEY (`training_id`),
  KEY `idx_training_anchor` (`anchor_id`),
  KEY `idx_training_date` (`train_date`)
) ENGINE=InnoDB AUTO_INCREMENT=2122148075371831298 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主播培训考核记录';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_client` (
  `client_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `client_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户/品牌方名称',
  `contact` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话',
  `level` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '普通' COMMENT '客户等级(普通/重点/战略)',
  `credit_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '良好' COMMENT '信用状态(良好/待核实/风险)',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `province` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '所属省份',
  PRIMARY KEY (`client_id`),
  KEY `idx_client_name` (`client_name`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000210004 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客户/品牌方主数据';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_contract`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_contract` (
  `contract_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '合同ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `contract_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '合同编号',
  `start_date` date NOT NULL COMMENT '合同开始日期',
  `end_date` date NOT NULL COMMENT '合同结束日期',
  `commission_rate` decimal(5,2) NOT NULL DEFAULT '0.00' COMMENT '佣金比例(%)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '生效中' COMMENT '状态(生效中/已到期/已终止)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`contract_id`),
  KEY `idx_contract_anchor` (`anchor_id`),
  KEY `idx_contract_end` (`end_date`)
) ENGINE=InnoDB AUTO_INCREMENT=2119721751571075074 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主播合同';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_contract_renewal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_contract_renewal` (
  `renewal_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '变更记录ID',
  `contract_id` bigint unsigned NOT NULL COMMENT '合同ID(→t_contract)',
  `change_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '变更类型(续约/变更/终止)',
  `before_rate` decimal(5,2) DEFAULT NULL COMMENT '变更前佣金比例(%)',
  `after_rate` decimal(5,2) DEFAULT NULL COMMENT '变更后佣金比例(%)',
  `effective_date` date NOT NULL COMMENT '生效日期',
  `new_end_date` date DEFAULT NULL COMMENT '续约后新到期日(回写t_contract.end_date)',
  `operator_id` bigint unsigned DEFAULT NULL COMMENT '操作人(→t_user)',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`renewal_id`),
  KEY `idx_renewal_contract` (`contract_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000150009 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='合同变更/续约记录';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(128) NOT NULL,
  `type` varchar(16) DEFAULT '必修' COMMENT '必修/选修',
  `duration_min` int DEFAULT '30',
  `required` tinyint DEFAULT '1',
  `pass_score` int DEFAULT '60',
  `cover` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000230005 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训课程目录';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_goods_precheck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_goods_precheck` (
  `precheck_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '预检记录ID',
  `goods_id` bigint unsigned NOT NULL COMMENT '商单商品ID(→t_order_goods)',
  `result` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '预检结果(通过/不通过)',
  `blocker` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '不通过原因/禁排理由',
  `checker_id` bigint unsigned DEFAULT NULL COMMENT '预检人(→t_user)',
  `checked_at` datetime DEFAULT NULL COMMENT '预检时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`precheck_id`),
  KEY `idx_precheck_goods` (`goods_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000120006 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品合规预检记录';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_law_case`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_law_case` (
  `case_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '案例ID',
  `clause_id` bigint unsigned DEFAULT NULL COMMENT '依据法条ID(→t_law_clause)',
  `authority` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '处罚机关',
  `penalty_doc_no` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '处罚文书编号',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '案例摘要',
  `publish_date` date DEFAULT NULL COMMENT '公布日期',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`case_id`),
  KEY `idx_case_clause` (`clause_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000250006 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='处罚案例库';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_law_clause`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_law_clause` (
  `clause_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '法条ID',
  `law_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '法规名称',
  `article_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '条款号',
  `full_text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '条款全文',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '适用违规类别',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`clause_id`),
  KEY `idx_clause_category` (`category`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000240009 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='法规条款库';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_live_metric`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_live_metric` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL COMMENT '直播场次',
  `stat_time` datetime NOT NULL COMMENT '统计时刻（分钟）',
  `online` int DEFAULT '0' COMMENT '实时在线',
  `viewers` int DEFAULT '0' COMMENT '累计观看',
  `enter_rate` decimal(6,2) DEFAULT '0.00' COMMENT '进入率%',
  `click_rate` decimal(6,2) DEFAULT '0.00' COMMENT '点击率%',
  `gmv` decimal(12,2) DEFAULT '0.00' COMMENT '累计成交',
  `comments` int DEFAULT '0' COMMENT '评论数',
  `likes` int DEFAULT '0' COMMENT '点赞数',
  `event_type` varchar(20) DEFAULT NULL COMMENT '讲解/上架/预警/违规/上下场',
  `event_label` varchar(64) DEFAULT NULL COMMENT '事件文案',
  `event_ref_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session_time` (`session_id`,`stat_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000080133 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='直播分钟级指标与事件';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_material` (
  `material_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '素材ID',
  `owner_id` bigint unsigned DEFAULT NULL COMMENT '提交人(→t_user)',
  `type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型(文案/话术)',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '素材正文',
  `version` int NOT NULL DEFAULT '1' COMMENT '版本号',
  `simhash` bigint unsigned DEFAULT NULL COMMENT 'SimHash指纹(64位)',
  `review_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '未提交' COMMENT '审核状态(未提交/待初审/待复核/待审批/已归档/已驳回)',
  `self_check_result` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '合规自检结果',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`material_id`),
  KEY `idx_material_owner` (`owner_id`),
  KEY `idx_material_simhash` (`simhash`)
) ENGINE=InnoDB AUTO_INCREMENT=2133900000000000003 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容素材';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(128) NOT NULL,
  `content` varchar(500) DEFAULT NULL,
  `type` varchar(16) DEFAULT '系统' COMMENT '系统/预警/审批',
  `level` varchar(8) DEFAULT '普通' COMMENT '普通/重要/紧急',
  `target_role` varchar(20) DEFAULT 'all' COMMENT 'all/operator/manager/rechecker',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_role_time` (`target_role`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000180023 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息中心通知';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_notice_read`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_notice_read` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `notice_id` bigint NOT NULL,
  `read_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_notice` (`user_id`,`notice_id`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知已读';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_order` (
  `order_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '商单ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '商单编号',
  `client_id` bigint unsigned NOT NULL COMMENT '客户ID(→t_client)',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '商单品类',
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '商单金额',
  `cost` bigint DEFAULT NULL COMMENT '成本(毛利=金额-成本)',
  `expect_start` date DEFAULT NULL COMMENT '期望档期起',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待评审' COMMENT '评审状态(待评审/预检中/待排期/已驳回/已排期)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  KEY `idx_order_client` (`client_id`),
  KEY `idx_order_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000100011 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商单';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_order_goods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_order_goods` (
  `goods_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '商单商品ID',
  `order_id` bigint unsigned NOT NULL COMMENT '商单ID(→t_order)',
  `goods_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品名称',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '商品类目',
  `precheck_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待预检' COMMENT '预检状态(待预检/通过/不通过)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`goods_id`),
  KEY `idx_goods_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000110030 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商单商品';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_name` varchar(128) NOT NULL,
  `category` varchar(64) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `cost` decimal(10,2) DEFAULT '0.00',
  `commission_rate` decimal(5,2) DEFAULT '0.00' COMMENT '佣金率%',
  `stock` int DEFAULT '0',
  `supplier` varchar(128) DEFAULT NULL,
  `risk_level` varchar(8) DEFAULT '低' COMMENT '低/中/高',
  `cover` varchar(255) DEFAULT NULL,
  `status` varchar(16) DEFAULT '在库' COMMENT '在库/已下架/待预检',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000200011 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='选品商品库';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_profile` (
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(主键兼外键,1:1)',
  `total_score` int NOT NULL DEFAULT '100' COMMENT '综合合规分',
  `dim_violation` int NOT NULL DEFAULT '100' COMMENT '内容违规维度分',
  `dim_rectify` int NOT NULL DEFAULT '100' COMMENT '整改时效维度分',
  `dim_overturn` int NOT NULL DEFAULT '100' COMMENT '复核推翻维度分',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`anchor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='主播合规画像(派生表,由t_score_detail汇总)';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_recheck_mark`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_recheck_mark` (
  `mark_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '标注ID',
  `task_id` bigint unsigned NOT NULL COMMENT '审查任务ID(→t_review_task)',
  `violation_id` bigint unsigned DEFAULT NULL COMMENT '违规项ID(→t_violation)',
  `verdict` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '裁定(确认/推翻/改判)',
  `marker_id` bigint unsigned DEFAULT NULL COMMENT '复核员(→t_user)',
  `in_eval_set` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否入评测集 0否 1是',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '标注时间',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`mark_id`),
  KEY `idx_mark_task` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026121800000000215 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='复核标注';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_rectify`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_rectify` (
  `rectify_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '整改任务ID',
  `violation_id` bigint unsigned NOT NULL COMMENT '违规项ID(→t_violation)',
  `owner_id` bigint unsigned DEFAULT NULL COMMENT '责任人(→t_user)',
  `deadline` date DEFAULT NULL COMMENT '整改期限',
  `done_at` datetime DEFAULT NULL COMMENT '结项时间（状态进入已完成/已销项时写入，退回时清空）',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '整改中' COMMENT '状态(整改中/待复审/已销项/已超期)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`rectify_id`),
  KEY `idx_rectify_viol` (`violation_id`),
  KEY `idx_rectify_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2122525700477009923 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='整改任务';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_review_action`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_review_action` (
  `action_id` bigint NOT NULL AUTO_INCREMENT COMMENT '动作ID',
  `task_id` bigint NOT NULL COMMENT '审查任务ID',
  `material_id` bigint DEFAULT NULL COMMENT '素材ID',
  `action` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '动作(接单/保存整改稿/上传附件/提交复核)',
  `detail` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '动作摘要',
  `actor_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `actor_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '动作时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`action_id`),
  KEY `idx_task` (`task_id`),
  KEY `idx_material` (`material_id`)
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='复核动作流水';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_review_round`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_review_round` (
  `round_id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮次ID',
  `task_id` bigint NOT NULL COMMENT '审查任务ID',
  `material_id` bigint NOT NULL COMMENT '素材ID',
  `round_no` int NOT NULL COMMENT '轮次序号',
  `source` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '原稿' COMMENT '本轮来源(原稿/整改稿)',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '本轮审查正文',
  `risk_score` int DEFAULT NULL COMMENT '本轮风险分',
  `risk_level` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '本轮风险等级',
  `violation_count` int DEFAULT NULL COMMENT '本轮命中数',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '当前' COMMENT '当前/历史/已归档/已驳回',
  `actor_id` bigint DEFAULT NULL COMMENT '提交人ID',
  `actor_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '提交人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`round_id`),
  KEY `idx_task` (`task_id`),
  KEY `idx_material` (`material_id`)
) ENGINE=InnoDB AUTO_INCREMENT=70 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审查轮次快照';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_review_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_review_task` (
  `task_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '审查任务ID',
  `material_id` bigint unsigned NOT NULL COMMENT '素材ID(→t_material)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待初审' COMMENT '状态(待初审/待复核/待审批/已归档/已驳回)',
  `assignee_id` bigint DEFAULT NULL COMMENT '接单复核员ID',
  `assignee_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '接单复核员',
  `claimed_at` datetime DEFAULT NULL COMMENT '接单时间',
  `conclusion` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '复核结论(通过/驳回)',
  `current_round_id` bigint DEFAULT NULL COMMENT '当前审查轮次ID',
  `review_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '复核意见/驳回原因',
  `reviewed_at` datetime DEFAULT NULL COMMENT '复核完成时间',
  `revised_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '复核整改稿',
  `attachments` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '整改附件JSON',
  `human_checks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '人工判定快照JSON',
  `risk_score` int DEFAULT NULL COMMENT '综合风险分',
  `ai_assist_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '未启用' COMMENT 'AI辅助状态(未启用/已生成)',
  `ai_suggestion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'AI改写建议',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`task_id`),
  KEY `idx_task_material` (`material_id`),
  KEY `idx_task_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2133752343794552834 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审查任务';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_review_trace`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_review_trace` (
  `trace_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '留痕ID',
  `task_id` bigint DEFAULT NULL COMMENT '审查任务ID(→t_review_task)，治理类留痕可为空',
  `step` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)',
  `input_digest` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '输入摘要',
  `output_digest` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '输出摘要',
  `elapsed_ms` int DEFAULT NULL COMMENT '耗时(毫秒)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '执行时间',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`trace_id`),
  KEY `idx_trace_task` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2133752346755731459 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审查留痕(追加型)';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_rule` (
  `rule_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `pack_id` bigint unsigned NOT NULL COMMENT '规则包ID(→t_rule_pack)',
  `pattern` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '匹配模式/关键词',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '违规类型(四类)',
  `severity` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '中' COMMENT '默认严重度(高/中/低)',
  `weight` int NOT NULL DEFAULT '1' COMMENT '加权权重',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '启用 0停用 1启用',
  `pub_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'published' COMMENT '发布状态 draft/published/retired',
  `version` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'v1' COMMENT '版本',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`rule_id`),
  KEY `idx_rule_pack` (`pack_id`),
  KEY `idx_rule_type` (`type`)
) ENGINE=InnoDB AUTO_INCREMENT=2123346532325490691 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='规则';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_rule_pack`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_rule_pack` (
  `pack_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '规则包ID',
  `pack_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '规则包名称',
  `content_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '适用内容类型(文案/话术/通用)',
  `version` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'v1' COMMENT '版本号',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '启用 0停用 1启用',
  `pub_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'published' COMMENT '发布状态 draft/published/retired',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`pack_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='规则包';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_schedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_schedule` (
  `schedule_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '排期ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `studio_id` bigint unsigned DEFAULT NULL COMMENT '场地ID(→t_studio)',
  `order_id` bigint unsigned DEFAULT NULL COMMENT '关联商单ID(→t_order)',
  `slot_start` datetime NOT NULL COMMENT '档期开始',
  `slot_end` datetime NOT NULL COMMENT '档期结束',
  `conflict_flag` tinyint(1) NOT NULL DEFAULT '0' COMMENT '冲突标记 0无 1有',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`schedule_id`),
  KEY `idx_sched_anchor` (`anchor_id`),
  KEY `idx_sched_studio` (`studio_id`),
  KEY `idx_sched_slot` (`slot_start`,`slot_end`)
) ENGINE=InnoDB AUTO_INCREMENT=2119722639794638850 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='直播排期';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_schedule_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_schedule_material` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `schedule_id` bigint unsigned NOT NULL COMMENT '排期ID(→t_schedule)',
  `material_id` bigint unsigned NOT NULL COMMENT '素材ID(→t_material，写入时必须已归档)',
  `request_id` bigint unsigned DEFAULT NULL COMMENT '来源流程单ID(→t_workflow_request)',
  `bound_by` bigint DEFAULT NULL COMMENT '批准人用户ID',
  `bound_by_name` varchar(50) DEFAULT NULL COMMENT '批准人姓名',
  `bound_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '批准绑定时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_schedule_material` (`schedule_id`,`material_id`),
  KEY `idx_sm_material` (`material_id`),
  KEY `idx_sm_request` (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000090026 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='排期-已审素材使用关联（上播链落点）';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_score_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_score_detail` (
  `detail_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `event_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件类型(违规/整改/复核推翻)',
  `delta` int NOT NULL COMMENT '分值变化(正加负减)',
  `source_id` bigint unsigned DEFAULT NULL COMMENT '来源ID(违规项/整改/标注ID)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`detail_id`),
  KEY `idx_score_anchor` (`anchor_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2133752347137413122 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='画像评分明细(追加型)';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_selection_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_selection_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `seq` int DEFAULT '1' COMMENT '出场顺序',
  `slot_minutes` int DEFAULT '5' COMMENT '讲解时长',
  `script_text` varchar(500) DEFAULT NULL,
  `status` varchar(16) DEFAULT '待讲' COMMENT '待讲/已讲/跳过',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_seq` (`session_id`,`seq`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000190050 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='场次排品表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_session` (
  `session_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '场次ID',
  `anchor_id` bigint unsigned NOT NULL COMMENT '主播ID(→t_anchor)',
  `order_id` bigint unsigned DEFAULT NULL COMMENT '关联商单ID(→t_order)',
  `schedule_id` bigint unsigned DEFAULT NULL COMMENT '关联排期ID(→t_schedule)',
  `start_time` datetime DEFAULT NULL COMMENT '开播时间',
  `end_time` datetime DEFAULT NULL COMMENT '下播时间',
  `archive_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '未归档' COMMENT '归档状态(未归档/已归档)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  KEY `idx_session_anchor` (`anchor_id`),
  KEY `idx_session_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000070013 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='直播场次档案';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_settlement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_settlement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `anchor_id` bigint DEFAULT NULL,
  `settle_amount` decimal(12,2) DEFAULT '0.00' COMMENT '应结金额',
  `platform_fee` decimal(12,2) DEFAULT '0.00' COMMENT '平台费',
  `anchor_share` decimal(12,2) DEFAULT '0.00' COMMENT '主播分成',
  `cost` decimal(12,2) DEFAULT '0.00' COMMENT '执行成本',
  `gross_profit` decimal(12,2) DEFAULT '0.00' COMMENT '毛利',
  `status` varchar(16) DEFAULT '待结算' COMMENT '待结算/已结算/逾期',
  `due_date` date DEFAULT NULL,
  `settled_at` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_due` (`status`,`due_date`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000130009 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商单分账结算';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_studio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_studio` (
  `studio_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '场地ID',
  `studio_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '场地名称',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '直播间' COMMENT '场地类型(直播间/演播厅/外景)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '可用' COMMENT '状态(可用/停用/维修)',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`studio_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2119711225369100291 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='直播场地';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_variant_map`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_variant_map` (
  `map_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '映射ID',
  `variant_form` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '变体形式(谐音/拼音/拆字/emoji写法)',
  `standard_form` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '还原标准形式',
  `kind` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '种类(谐音/拼音/拆字/emoji)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`map_id`),
  KEY `idx_variant_kind` (`kind`)
) ENGINE=InnoDB AUTO_INCREMENT=2026112900000260011 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='变体映射表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_violation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_violation` (
  `violation_id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '违规项ID',
  `task_id` bigint unsigned NOT NULL COMMENT '审查任务ID(→t_review_task)',
  `snippet` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '违规片段',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '违规类型(绝对化用语/虚假承诺/误导对比/行业禁语)',
  `severity` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '中' COMMENT '严重度(高/中/低)',
  `human_result` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待确认' COMMENT '人工判定(待确认/确认/误报)',
  `human_note` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '人工判定备注',
  `reviewed_at` datetime DEFAULT NULL COMMENT '人工判定时间',
  `clause_id` bigint unsigned DEFAULT NULL COMMENT '依据法条ID(→t_law_clause)',
  `rule_id` bigint unsigned DEFAULT NULL,
  `simhash` bigint unsigned DEFAULT NULL COMMENT '片段SimHash',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除 0否 1是',
  `create_dept` bigint DEFAULT NULL,
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`violation_id`),
  KEY `idx_viol_task` (`task_id`),
  KEY `idx_viol_type` (`type`),
  KEY `idx_viol_clause` (`clause_id`),
  KEY `idx_violation_rule` (`rule_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2133752346999001092 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='违规项';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_workflow_action`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_workflow_action` (
  `action_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `request_id` bigint unsigned NOT NULL,
  `action` varchar(32) NOT NULL,
  `from_role` varchar(32) DEFAULT NULL,
  `to_role` varchar(32) DEFAULT NULL,
  `actor_id` bigint DEFAULT NULL,
  `actor_name` varchar(50) DEFAULT NULL,
  `comment` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`action_id`),
  KEY `idx_wf_action_request` (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='流程动作时间线';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `t_workflow_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_workflow_request` (
  `request_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `type` varchar(32) NOT NULL COMMENT 'PUBLISH/RULE_CHANGE/EXCEPTION',
  `title` varchar(200) NOT NULL,
  `initiator_id` bigint DEFAULT NULL,
  `initiator_name` varchar(50) DEFAULT NULL,
  `initiator_role` varchar(32) DEFAULT NULL,
  `current_role` varchar(32) DEFAULT NULL,
  `status` varchar(32) NOT NULL COMMENT 'PENDING_MANAGER/PENDING_ADMIN/PENDING_HANDLER/RETURNED/APPROVED/PUBLISHED/COMPLETED/CLOSED',
  `payload` text,
  `related_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`request_id`),
  KEY `idx_wf_current` (`current_role`,`status`),
  KEY `idx_wf_initiator` (`initiator_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='跨角色流程单';
/*!40101 SET character_set_client = @saved_cs_client */;

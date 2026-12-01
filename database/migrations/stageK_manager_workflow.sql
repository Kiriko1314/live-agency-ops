-- Batch4 manager 经营闭环：商单毛利(补 cost 列) + 预警分诊闭环覆盖表 + 排期裁决(复用 conflict_flag)
-- 幂等：列用 information_schema 守卫；表用 CREATE IF NOT EXISTS；种子用 WHERE 限定。

-- 1) 商单成本列（毛利 = amount - cost）
SET @exist := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_order' AND COLUMN_NAME = 'cost');
SET @sql := IF(@exist = 0,
  'ALTER TABLE t_order ADD COLUMN cost BIGINT NULL COMMENT ''成本(毛利=金额-成本)'' AFTER amount',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE t_order SET cost = ROUND(amount * 0.6) WHERE cost IS NULL AND amount IS NOT NULL;

-- 2) 预警分诊闭环覆盖表（预警本身是派生视图，分诊状态独立存储，键=kind+source_id）
CREATE TABLE IF NOT EXISTS t_alert_triage (
  triage_id     BIGINT       NOT NULL COMMENT '分诊ID',
  kind          VARCHAR(20)  NOT NULL COMMENT '预警类型 cert/contract/rectify',
  source_id     BIGINT       NOT NULL COMMENT '来源ID(证照/合同/整改)',
  status        VARCHAR(20)  NOT NULL DEFAULT 'new' COMMENT 'new/triaged/assigned/closed',
  assignee_role VARCHAR(20)  NULL COMMENT '指派角色 operator/rechecker',
  assignee_id   BIGINT       NULL COMMENT '指派人ID',
  note          VARCHAR(500) NULL COMMENT '分诊/指派备注',
  created_at    DATETIME     NULL,
  updated_at    DATETIME     NULL,
  deleted       BIGINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (triage_id),
  UNIQUE KEY uk_kind_source (kind, source_id)
) COMMENT = '预警分诊闭环覆盖表';
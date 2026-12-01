-- stageAA：上播链落点——排期与「已归档素材」的使用关联
-- 背景：审查链归档后没有任何下游消费者（material_id 仅被审查域三张表引用），
--       流程单 payload 里的 materialId/scheduleId 后端从不解析，上播链只走了状态机。
-- 本表是上播链的真实落点：PUBLISH 流程单被经理批准时写入，一场直播可用多条已审文案。
-- 纯新增表，不改任何已有表结构；回滚见 stageAA_schedule_material_rollback.sql

CREATE TABLE IF NOT EXISTS t_schedule_material (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  schedule_id   BIGINT UNSIGNED NOT NULL COMMENT '排期ID(→t_schedule)',
  material_id   BIGINT UNSIGNED NOT NULL COMMENT '素材ID(→t_material，写入时必须已归档)',
  request_id    BIGINT UNSIGNED DEFAULT NULL COMMENT '来源流程单ID(→t_workflow_request)',
  bound_by      BIGINT DEFAULT NULL COMMENT '批准人用户ID',
  bound_by_name VARCHAR(50) DEFAULT NULL COMMENT '批准人姓名',
  bound_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '批准绑定时间',
  deleted       TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (id),
  UNIQUE KEY uk_schedule_material (schedule_id, material_id),
  KEY idx_sm_material (material_id),
  KEY idx_sm_request (request_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='排期-已审素材使用关联（上播链落点）';

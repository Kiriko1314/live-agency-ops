-- stageAH 回滚：把两张上播申请单的关联素材改回原种子值（1 号面膜 / 3 号养生茶）
UPDATE t_workflow_request
SET payload = JSON_SET(payload, '$.materialId', 1), related_id = 1, updated_at = NOW()
WHERE request_id = 1;

UPDATE t_workflow_request
SET payload = JSON_SET(payload, '$.materialId', 3), related_id = 3, updated_at = NOW()
WHERE request_id = 4;

-- stageAJ 回滚：还原归档状态
USE `live_agency`;
UPDATE t_session SET archive_status='直播中' WHERE session_id=4;

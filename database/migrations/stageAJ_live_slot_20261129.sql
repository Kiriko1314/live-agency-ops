-- stageAJ 2026-11-29：把停留在 11-18 的「直播中」场次归档，使作战室默认落在最近一场已归档直播
USE `live_agency`;
UPDATE t_session SET archive_status='已归档', updated_at=now() WHERE session_id=4;

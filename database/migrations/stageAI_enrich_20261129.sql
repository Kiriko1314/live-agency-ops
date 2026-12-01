-- stageAI 演示前补数据（2026-11-29，由 _chk/gen_enrich_20261129.py 生成，勿手改）
-- 变更前快照：见脚本尾部 manifest。回滚脚本删新行 + 还原既有行。
USE `live_agency`;


-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('19', '已归档', 7, '合规复核员', '2026-11-10 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-10 11:05:00', 6, '未启用', '2026-11-10 09:40:00', '2026-11-10 11:05:00', 0, 2026112900000020001);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020001, 'AC自动机', '违禁词全量匹配', '命中 0 项', 79, '2026-11-10 10:22:00', 2026112900000030001);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020001, '变体还原', '谐音形近归一', '还原 1 处', 105, '2026-11-10 10:22:00', 2026112900000030002);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020001, 'SimHash', '库内相似度比对', '相似度 44%', 200, '2026-11-10 10:22:00', 2026112900000030003);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020001, 'BM25', '适用条款检索', '命中法条 2 条', 53, '2026-11-10 10:22:00', 2026112900000030004);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020001, '加权评分', '风险加权定级', '定级 低', 24, '2026-11-10 10:22:00', 2026112900000030005);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000001', '已归档', 7, '合规复核员', '2026-11-15 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-15 11:05:00', 21, '未启用', '2026-11-15 09:40:00', '2026-11-15 11:05:00', 0, 2026112900000020002);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020002, 'AC自动机', '违禁词全量匹配', '命中 0 项', 65, '2026-11-15 10:22:00', 2026112900000030006);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020002, '变体还原', '谐音形近归一', '还原 1 处', 135, '2026-11-15 10:22:00', 2026112900000030007);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020002, 'SimHash', '库内相似度比对', '相似度 37%', 112, '2026-11-15 10:22:00', 2026112900000030008);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020002, 'BM25', '适用条款检索', '命中法条 2 条', 161, '2026-11-15 10:22:00', 2026112900000030009);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020002, '加权评分', '风险加权定级', '定级 低', 204, '2026-11-15 10:22:00', 2026112900000030010);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000002', '已归档', 7, '合规复核员', '2026-11-12 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-12 11:05:00', 7, '未启用', '2026-11-12 09:40:00', '2026-11-12 11:05:00', 0, 2026112900000020003);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020003, 'AC自动机', '违禁词全量匹配', '命中 0 项', 116, '2026-11-12 10:22:00', 2026112900000030011);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020003, '变体还原', '谐音形近归一', '还原 1 处', 129, '2026-11-12 10:22:00', 2026112900000030012);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020003, 'SimHash', '库内相似度比对', '相似度 57%', 18, '2026-11-12 10:22:00', 2026112900000030013);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020003, 'BM25', '适用条款检索', '命中法条 4 条', 115, '2026-11-12 10:22:00', 2026112900000030014);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020003, '加权评分', '风险加权定级', '定级 低', 4, '2026-11-12 10:22:00', 2026112900000030015);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000009', '已归档', 7, '合规复核员', '2026-11-17 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-17 11:05:00', 21, '未启用', '2026-11-17 09:40:00', '2026-11-17 11:05:00', 0, 2026112900000020004);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020004, 'AC自动机', '违禁词全量匹配', '命中 0 项', 78, '2026-11-17 10:22:00', 2026112900000030016);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020004, '变体还原', '谐音形近归一', '还原 1 处', 158, '2026-11-17 10:22:00', 2026112900000030017);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020004, 'SimHash', '库内相似度比对', '相似度 41%', 14, '2026-11-17 10:22:00', 2026112900000030018);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020004, 'BM25', '适用条款检索', '命中法条 3 条', 125, '2026-11-17 10:22:00', 2026112900000030019);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020004, '加权评分', '风险加权定级', '定级 低', 157, '2026-11-17 10:22:00', 2026112900000030020);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000011', '已归档', 7, '合规复核员', '2026-11-11 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-11 11:05:00', 25, '未启用', '2026-11-11 09:40:00', '2026-11-11 11:05:00', 0, 2026112900000020005);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020005, 'AC自动机', '违禁词全量匹配', '命中 0 项', 238, '2026-11-11 10:22:00', 2026112900000030021);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020005, '变体还原', '谐音形近归一', '还原 1 处', 210, '2026-11-11 10:22:00', 2026112900000030022);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020005, 'SimHash', '库内相似度比对', '相似度 40%', 89, '2026-11-11 10:22:00', 2026112900000030023);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020005, 'BM25', '适用条款检索', '命中法条 4 条', 200, '2026-11-11 10:22:00', 2026112900000030024);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020005, '加权评分', '风险加权定级', '定级 低', 105, '2026-11-11 10:22:00', 2026112900000030025);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000016', '已归档', 7, '合规复核员', '2026-11-09 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-09 11:05:00', 14, '未启用', '2026-11-09 09:40:00', '2026-11-09 11:05:00', 0, 2026112900000020006);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020006, 'AC自动机', '违禁词全量匹配', '命中 0 项', 190, '2026-11-09 10:22:00', 2026112900000030026);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020006, '变体还原', '谐音形近归一', '还原 1 处', 228, '2026-11-09 10:22:00', 2026112900000030027);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020006, 'SimHash', '库内相似度比对', '相似度 36%', 189, '2026-11-09 10:22:00', 2026112900000030028);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020006, 'BM25', '适用条款检索', '命中法条 4 条', 38, '2026-11-09 10:22:00', 2026112900000030029);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020006, '加权评分', '风险加权定级', '定级 低', 145, '2026-11-09 10:22:00', 2026112900000030030);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000021', '已归档', 7, '合规复核员', '2026-11-07 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-07 11:05:00', 20, '未启用', '2026-11-07 09:40:00', '2026-11-07 11:05:00', 0, 2026112900000020007);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020007, 'AC自动机', '违禁词全量匹配', '命中 0 项', 85, '2026-11-07 10:22:00', 2026112900000030031);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020007, '变体还原', '谐音形近归一', '还原 1 处', 112, '2026-11-07 10:22:00', 2026112900000030032);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020007, 'SimHash', '库内相似度比对', '相似度 41%', 61, '2026-11-07 10:22:00', 2026112900000030033);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020007, 'BM25', '适用条款检索', '命中法条 3 条', 174, '2026-11-07 10:22:00', 2026112900000030034);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020007, '加权评分', '风险加权定级', '定级 低', 219, '2026-11-07 10:22:00', 2026112900000030035);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000023', '已归档', 7, '合规复核员', '2026-11-14 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-14 11:05:00', 14, '未启用', '2026-11-14 09:40:00', '2026-11-14 11:05:00', 0, 2026112900000020008);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020008, 'AC自动机', '违禁词全量匹配', '命中 0 项', 5, '2026-11-14 10:22:00', 2026112900000030036);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020008, '变体还原', '谐音形近归一', '还原 1 处', 164, '2026-11-14 10:22:00', 2026112900000030037);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020008, 'SimHash', '库内相似度比对', '相似度 42%', 65, '2026-11-14 10:22:00', 2026112900000030038);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020008, 'BM25', '适用条款检索', '命中法条 2 条', 181, '2026-11-14 10:22:00', 2026112900000030039);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020008, '加权评分', '风险加权定级', '定级 低', 147, '2026-11-14 10:22:00', 2026112900000030040);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000026', '已归档', 7, '合规复核员', '2026-11-18 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-18 11:05:00', 24, '未启用', '2026-11-18 09:40:00', '2026-11-18 11:05:00', 0, 2026112900000020009);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020009, 'AC自动机', '违禁词全量匹配', '命中 0 项', 51, '2026-11-18 10:22:00', 2026112900000030041);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020009, '变体还原', '谐音形近归一', '还原 1 处', 97, '2026-11-18 10:22:00', 2026112900000030042);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020009, 'SimHash', '库内相似度比对', '相似度 50%', 106, '2026-11-18 10:22:00', 2026112900000030043);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020009, 'BM25', '适用条款检索', '命中法条 3 条', 201, '2026-11-18 10:22:00', 2026112900000030044);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020009, '加权评分', '风险加权定级', '定级 低', 171, '2026-11-18 10:22:00', 2026112900000030045);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000029', '已归档', 7, '合规复核员', '2026-11-09 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-09 11:05:00', 16, '未启用', '2026-11-09 09:40:00', '2026-11-09 11:05:00', 0, 2026112900000020010);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020010, 'AC自动机', '违禁词全量匹配', '命中 0 项', 112, '2026-11-09 10:22:00', 2026112900000030046);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020010, '变体还原', '谐音形近归一', '还原 1 处', 178, '2026-11-09 10:22:00', 2026112900000030047);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020010, 'SimHash', '库内相似度比对', '相似度 61%', 36, '2026-11-09 10:22:00', 2026112900000030048);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020010, 'BM25', '适用条款检索', '命中法条 4 条', 195, '2026-11-09 10:22:00', 2026112900000030049);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020010, '加权评分', '风险加权定级', '定级 低', 113, '2026-11-09 10:22:00', 2026112900000030050);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000031', '已归档', 7, '合规复核员', '2026-11-16 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-16 11:05:00', 21, '未启用', '2026-11-16 09:40:00', '2026-11-16 11:05:00', 0, 2026112900000020011);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020011, 'AC自动机', '违禁词全量匹配', '命中 0 项', 37, '2026-11-16 10:22:00', 2026112900000030051);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020011, '变体还原', '谐音形近归一', '还原 1 处', 185, '2026-11-16 10:22:00', 2026112900000030052);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020011, 'SimHash', '库内相似度比对', '相似度 36%', 209, '2026-11-16 10:22:00', 2026112900000030053);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020011, 'BM25', '适用条款检索', '命中法条 3 条', 169, '2026-11-16 10:22:00', 2026112900000030054);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020011, '加权评分', '风险加权定级', '定级 低', 187, '2026-11-16 10:22:00', 2026112900000030055);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000036', '已归档', 7, '合规复核员', '2026-11-14 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-14 11:05:00', 24, '未启用', '2026-11-14 09:40:00', '2026-11-14 11:05:00', 0, 2026112900000020012);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020012, 'AC自动机', '违禁词全量匹配', '命中 0 项', 189, '2026-11-14 10:22:00', 2026112900000030056);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020012, '变体还原', '谐音形近归一', '还原 1 处', 206, '2026-11-14 10:22:00', 2026112900000030057);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020012, 'SimHash', '库内相似度比对', '相似度 53%', 69, '2026-11-14 10:22:00', 2026112900000030058);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020012, 'BM25', '适用条款检索', '命中法条 4 条', 82, '2026-11-14 10:22:00', 2026112900000030059);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020012, '加权评分', '风险加权定级', '定级 低', 194, '2026-11-14 10:22:00', 2026112900000030060);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000039', '已归档', 7, '合规复核员', '2026-11-18 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-18 11:05:00', 25, '未启用', '2026-11-18 09:40:00', '2026-11-18 11:05:00', 0, 2026112900000020013);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020013, 'AC自动机', '违禁词全量匹配', '命中 0 项', 81, '2026-11-18 10:22:00', 2026112900000030061);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020013, '变体还原', '谐音形近归一', '还原 1 处', 168, '2026-11-18 10:22:00', 2026112900000030062);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020013, 'SimHash', '库内相似度比对', '相似度 48%', 149, '2026-11-18 10:22:00', 2026112900000030063);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020013, 'BM25', '适用条款检索', '命中法条 2 条', 14, '2026-11-18 10:22:00', 2026112900000030064);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020013, '加权评分', '风险加权定级', '定级 低', 39, '2026-11-18 10:22:00', 2026112900000030065);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000042', '已归档', 7, '合规复核员', '2026-11-09 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-09 11:05:00', 20, '未启用', '2026-11-09 09:40:00', '2026-11-09 11:05:00', 0, 2026112900000020014);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020014, 'AC自动机', '违禁词全量匹配', '命中 0 项', 48, '2026-11-09 10:22:00', 2026112900000030066);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020014, '变体还原', '谐音形近归一', '还原 1 处', 115, '2026-11-09 10:22:00', 2026112900000030067);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020014, 'SimHash', '库内相似度比对', '相似度 39%', 114, '2026-11-09 10:22:00', 2026112900000030068);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020014, 'BM25', '适用条款检索', '命中法条 4 条', 112, '2026-11-09 10:22:00', 2026112900000030069);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020014, '加权评分', '风险加权定级', '定级 低', 208, '2026-11-09 10:22:00', 2026112900000030070);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000046', '已归档', 7, '合规复核员', '2026-11-10 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-10 11:05:00', 25, '未启用', '2026-11-10 09:40:00', '2026-11-10 11:05:00', 0, 2026112900000020015);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020015, 'AC自动机', '违禁词全量匹配', '命中 0 项', 5, '2026-11-10 10:22:00', 2026112900000030071);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020015, '变体还原', '谐音形近归一', '还原 1 处', 200, '2026-11-10 10:22:00', 2026112900000030072);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020015, 'SimHash', '库内相似度比对', '相似度 42%', 4, '2026-11-10 10:22:00', 2026112900000030073);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020015, 'BM25', '适用条款检索', '命中法条 2 条', 149, '2026-11-10 10:22:00', 2026112900000030074);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020015, '加权评分', '风险加权定级', '定级 低', 130, '2026-11-10 10:22:00', 2026112900000030075);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000049', '已归档', 7, '合规复核员', '2026-11-14 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-14 11:05:00', 26, '未启用', '2026-11-14 09:40:00', '2026-11-14 11:05:00', 0, 2026112900000020016);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020016, 'AC自动机', '违禁词全量匹配', '命中 0 项', 151, '2026-11-14 10:22:00', 2026112900000030076);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020016, '变体还原', '谐音形近归一', '还原 1 处', 189, '2026-11-14 10:22:00', 2026112900000030077);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020016, 'SimHash', '库内相似度比对', '相似度 35%', 157, '2026-11-14 10:22:00', 2026112900000030078);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020016, 'BM25', '适用条款检索', '命中法条 2 条', 96, '2026-11-14 10:22:00', 2026112900000030079);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020016, '加权评分', '风险加权定级', '定级 低', 34, '2026-11-14 10:22:00', 2026112900000030080);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000052', '已归档', 7, '合规复核员', '2026-11-18 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-18 11:05:00', 14, '未启用', '2026-11-18 09:40:00', '2026-11-18 11:05:00', 0, 2026112900000020017);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020017, 'AC自动机', '违禁词全量匹配', '命中 0 项', 138, '2026-11-18 10:22:00', 2026112900000030081);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020017, '变体还原', '谐音形近归一', '还原 1 处', 66, '2026-11-18 10:22:00', 2026112900000030082);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020017, 'SimHash', '库内相似度比对', '相似度 62%', 102, '2026-11-18 10:22:00', 2026112900000030083);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020017, 'BM25', '适用条款检索', '命中法条 4 条', 206, '2026-11-18 10:22:00', 2026112900000030084);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020017, '加权评分', '风险加权定级', '定级 低', 40, '2026-11-18 10:22:00', 2026112900000030085);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000056', '已归档', 7, '合规复核员', '2026-11-06 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-06 11:05:00', 25, '未启用', '2026-11-06 09:40:00', '2026-11-06 11:05:00', 0, 2026112900000020018);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020018, 'AC自动机', '违禁词全量匹配', '命中 0 项', 107, '2026-11-06 10:22:00', 2026112900000030086);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020018, '变体还原', '谐音形近归一', '还原 1 处', 201, '2026-11-06 10:22:00', 2026112900000030087);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020018, 'SimHash', '库内相似度比对', '相似度 58%', 52, '2026-11-06 10:22:00', 2026112900000030088);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020018, 'BM25', '适用条款检索', '命中法条 3 条', 145, '2026-11-06 10:22:00', 2026112900000030089);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020018, '加权评分', '风险加权定级', '定级 低', 240, '2026-11-06 10:22:00', 2026112900000030090);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000057', '已归档', 7, '合规复核员', '2026-11-16 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-16 11:05:00', 10, '未启用', '2026-11-16 09:40:00', '2026-11-16 11:05:00', 0, 2026112900000020019);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020019, 'AC自动机', '违禁词全量匹配', '命中 0 项', 185, '2026-11-16 10:22:00', 2026112900000030091);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020019, '变体还原', '谐音形近归一', '还原 1 处', 176, '2026-11-16 10:22:00', 2026112900000030092);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020019, 'SimHash', '库内相似度比对', '相似度 60%', 221, '2026-11-16 10:22:00', 2026112900000030093);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020019, 'BM25', '适用条款检索', '命中法条 2 条', 26, '2026-11-16 10:22:00', 2026112900000030094);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020019, '加权评分', '风险加权定级', '定级 低', 31, '2026-11-16 10:22:00', 2026112900000030095);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000060', '已归档', 7, '合规复核员', '2026-11-07 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-07 11:05:00', 14, '未启用', '2026-11-07 09:40:00', '2026-11-07 11:05:00', 0, 2026112900000020020);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020020, 'AC自动机', '违禁词全量匹配', '命中 0 项', 30, '2026-11-07 10:22:00', 2026112900000030096);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020020, '变体还原', '谐音形近归一', '还原 1 处', 102, '2026-11-07 10:22:00', 2026112900000030097);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020020, 'SimHash', '库内相似度比对', '相似度 54%', 104, '2026-11-07 10:22:00', 2026112900000030098);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020020, 'BM25', '适用条款检索', '命中法条 3 条', 89, '2026-11-07 10:22:00', 2026112900000030099);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020020, '加权评分', '风险加权定级', '定级 低', 16, '2026-11-07 10:22:00', 2026112900000030100);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000068', '已归档', 7, '合规复核员', '2026-11-09 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-09 11:05:00', 6, '未启用', '2026-11-09 09:40:00', '2026-11-09 11:05:00', 0, 2026112900000020021);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020021, 'AC自动机', '违禁词全量匹配', '命中 0 项', 111, '2026-11-09 10:22:00', 2026112900000030101);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020021, '变体还原', '谐音形近归一', '还原 1 处', 156, '2026-11-09 10:22:00', 2026112900000030102);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020021, 'SimHash', '库内相似度比对', '相似度 57%', 96, '2026-11-09 10:22:00', 2026112900000030103);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020021, 'BM25', '适用条款检索', '命中法条 2 条', 187, '2026-11-09 10:22:00', 2026112900000030104);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020021, '加权评分', '风险加权定级', '定级 低', 156, '2026-11-09 10:22:00', 2026112900000030105);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES ('2122700000000000072', '已归档', 7, '合规复核员', '2026-11-10 10:20:00', '通过', '口径合规，按建议措辞归档', '2026-11-10 11:05:00', 13, '未启用', '2026-11-10 09:40:00', '2026-11-10 11:05:00', 0, 2026112900000020022);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020022, 'AC自动机', '违禁词全量匹配', '命中 0 项', 6, '2026-11-10 10:22:00', 2026112900000030106);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020022, '变体还原', '谐音形近归一', '还原 1 处', 124, '2026-11-10 10:22:00', 2026112900000030107);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020022, 'SimHash', '库内相似度比对', '相似度 39%', 22, '2026-11-10 10:22:00', 2026112900000030108);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020022, 'BM25', '适用条款检索', '命中法条 2 条', 113, '2026-11-10 10:22:00', 2026112900000030109);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020022, '加权评分', '风险加权定级', '定级 低', 66, '2026-11-10 10:22:00', 2026112900000030110);

-- ---- t_rectify ----
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000002', '16', '2026-11-22', '2026-11-22 16:30:00', '已销项', '2026-11-15 17:10:00', '2026-11-22 16:30:00', 0, 2026112900000050001);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000003', '16', '2026-11-23', '2026-11-23 16:30:00', '已完成', '2026-11-15 17:10:00', '2026-11-23 16:30:00', 0, 2026112900000050002);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000009', '108', '2026-11-24', NULL, '待复审', '2026-11-15 17:10:00', '2026-11-24 16:30:00', 0, 2026112900000050003);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000012', '101', '2026-12-01', NULL, '整改中', '2026-11-15 17:10:00', '2026-12-01 16:30:00', 0, 2026112900000050004);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000014', '103', '2026-11-23', '2026-11-23 16:30:00', '已销项', '2026-11-15 17:10:00', '2026-11-23 16:30:00', 0, 2026112900000050005);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000017', '107', '2026-11-24', '2026-11-24 16:30:00', '已完成', '2026-11-15 17:10:00', '2026-11-24 16:30:00', 0, 2026112900000050006);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000018', '107', '2026-11-22', NULL, '待复审', '2026-11-15 17:10:00', '2026-11-22 16:30:00', 0, 2026112900000050007);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000020', '9', '2026-12-06', NULL, '整改中', '2026-11-15 17:10:00', '2026-12-06 16:30:00', 0, 2026112900000050008);
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES ('2122702000000000021', '9', '2026-11-24', '2026-11-24 16:30:00', '已销项', '2026-11-15 17:10:00', '2026-11-24 16:30:00', 0, 2026112900000050009);

-- ---- t_client ----
INSERT INTO `t_client` (`client_name`, `contact`, `phone`, `level`, `credit_status`, `province`, `remark`, `created_at`, `updated_at`, `deleted`, `client_id`) VALUES ('岚山食品', '采购部·岚经理', '138075779', '重点', '良好', '福建', '2026 年 Q4 新签品牌方', '2026-11-05 10:00:00', '2026-11-05 10:00:00', 0, 2026112900000210001);
INSERT INTO `t_client` (`client_name`, `contact`, `phone`, `level`, `credit_status`, `province`, `remark`, `created_at`, `updated_at`, `deleted`, `client_id`) VALUES ('初晴护肤', '采购部·初经理', '138047571', '普通', '良好', '上海', '2026 年 Q4 新签品牌方', '2026-11-05 10:00:00', '2026-11-05 10:00:00', 0, 2026112900000210002);
INSERT INTO `t_client` (`client_name`, `contact`, `phone`, `level`, `credit_status`, `province`, `remark`, `created_at`, `updated_at`, `deleted`, `client_id`) VALUES ('极目数码', '采购部·极经理', '138023069', '战略', '良好', '广东', '2026 年 Q4 新签品牌方', '2026-11-05 10:00:00', '2026-11-05 10:00:00', 0, 2026112900000210003);

-- ---- t_product ----
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('岚山每日坚果礼盒 1.2kg', '食品零食', 119.0, 65.45, 32.0, 860, '岚山食品', '低', '在库', '2026-11-09 11:00:00', 2026112900000200001);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('初晴氨基酸洁面乳', '美妆护肤', 99.0, 54.45, 24.0, 1240, '初晴护肤', '低', '在库', '2026-11-09 11:00:00', 2026112900000200002);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('初晴视黄醇晚霜', '美妆护肤', 269.0, 147.95, 22.0, 420, '初晴护肤', '中', '在库', '2026-11-09 11:00:00', 2026112900000200003);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('极目真无线耳机 Pro', '3C数码', 399.0, 219.45, 14.0, 660, '极目数码', '低', '在库', '2026-11-09 11:00:00', 2026112900000200004);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('极目氮化镓充电头 100W', '3C数码', 159.0, 87.45, 16.0, 1500, '极目数码', '低', '在库', '2026-11-09 11:00:00', 2026112900000200005);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('眠光天然乳胶枕', '家居', 189.0, 103.95, 20.0, 380, '眠光家居', '中', '在库', '2026-11-09 11:00:00', 2026112900000200006);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('轻野速干运动T恤', '运动户外', 89.0, 48.95, 26.0, 2100, '轻野运动', '低', '在库', '2026-11-09 11:00:00', 2026112900000200007);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('暖阳婴幼儿辅食机', '母婴亲子', 359.0, 197.45, 18.0, 240, '暖阳母婴', '中', '在库', '2026-11-09 11:00:00', 2026112900000200008);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('果鲜达冻干榴莲块', '食品零食', 69.0, 37.95, 28.0, 980, '果鲜达', '低', '在库', '2026-11-09 11:00:00', 2026112900000200009);
INSERT INTO `t_product` (`product_name`, `category`, `price`, `cost`, `commission_rate`, `stock`, `supplier`, `risk_level`, `status`, `created_at`, `id`) VALUES ('潮玩机械键盘 87 键', '3C数码', 429.0, 235.95, 13.0, 300, '潮玩数码', '低', '在库', '2026-11-09 11:00:00', 2026112900000200010);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-901', 2026112900000210001, '食品零食', 62000, 36000, '2026-12-11', '待评审', '2026-11-25 10:30:00', '2026-12-10 15:00:00', 0, 2026112900000100001);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100001, '岚山每日坚果礼盒 1.2kg', '食品零食', '通过', '2026-11-29 09:30:00', '2026-11-30 09:30:00', 0, 2026112900000110001);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100001, '果鲜达每日坚果', '食品零食', '通过', '2026-11-29 09:30:00', '2026-11-30 09:30:00', 0, 2026112900000110002);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100001, '果鲜达冻干草莓', '食品零食', '通过', '2026-11-29 09:30:00', '2026-11-30 09:30:00', 0, 2026112900000110003);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-902', 2026112900000210002, '美妆护肤', 74000, 41000, '2026-12-14', '预检中', '2026-11-28 10:30:00', '2026-12-13 15:00:00', 0, 2026112900000100002);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100002, '悦颜玻尿酸面膜', '美妆护肤', '通过', '2026-12-02 09:30:00', '2026-12-03 09:30:00', 0, 2026112900000110004);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100002, '初晴氨基酸洁面乳', '美妆护肤', '通过', '2026-12-02 09:30:00', '2026-12-03 09:30:00', 0, 2026112900000110005);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100002, '花语修护精华 30ml', '美妆护肤', '通过', '2026-12-02 09:30:00', '2026-12-03 09:30:00', 0, 2026112900000110006);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-903', 2026112900000210003, '3C数码', 96000, 55000, '2026-12-17', '预检通过', '2026-12-01 10:30:00', '2026-12-16 15:00:00', 0, 2026112900000100003);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100003, '潮玩蓝牙耳机', '3C数码', '通过', '2026-12-05 09:30:00', '2026-12-06 09:30:00', 0, 2026112900000110007);

-- ---- t_goods_precheck ----
INSERT INTO `t_goods_precheck` (`goods_id`, `result`, `blocker`, `checker_id`, `checked_at`, `created_at`, `updated_at`, `deleted`, `precheck_id`) VALUES (2026112900000110007, '通过', NULL, 7, '2026-12-06 09:20:00', '2026-12-06 09:20:00', '2026-12-06 09:20:00', 0, 2026112900000120001);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100003, '极目真无线耳机 Pro', '3C数码', '通过', '2026-12-05 09:30:00', '2026-12-06 09:30:00', 0, 2026112900000110008);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100003, '星辰破壁机', '3C数码', '通过', '2026-12-05 09:30:00', '2026-12-06 09:30:00', 0, 2026112900000110009);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-904', '102', '食品零食', 48000, 28000, '2026-12-05', '待排期', '2026-11-19 10:30:00', '2026-12-04 15:00:00', 0, 2026112900000100004);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100004, '果鲜达冻干榴莲块', '食品零食', '通过', '2026-11-23 09:30:00', '2026-11-24 09:30:00', 0, 2026112900000110010);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100004, '轻食工坊鸡胸肉', '食品零食', '通过', '2026-11-23 09:30:00', '2026-11-24 09:30:00', 0, 2026112900000110011);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100004, '果鲜达冻干草莓', '食品零食', '通过', '2026-11-23 09:30:00', '2026-11-24 09:30:00', 0, 2026112900000110012);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-905', '103', '服饰穿搭', 81000, 46000, '2026-12-02', '待排期', '2026-11-16 10:30:00', '2026-12-01 15:00:00', 0, 2026112900000100005);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100005, '雪梨高腰直筒裤', '服饰穿搭', '通过', '2026-11-20 09:30:00', '2026-11-21 09:30:00', 0, 2026112900000110013);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100005, '雪梨同款针织开衫', '服饰穿搭', '通过', '2026-11-20 09:30:00', '2026-11-21 09:30:00', 0, 2026112900000110014);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-906', '105', '运动户外', 39000, 24000, '2026-11-28', '已排期', '2026-11-12 10:30:00', '2026-11-27 15:00:00', 0, 2026112900000100006);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100006, '石头上山徒步鞋', '运动户外', '通过', '2026-11-16 09:30:00', '2026-11-17 09:30:00', 0, 2026112900000110015);

-- ---- t_goods_precheck ----
INSERT INTO `t_goods_precheck` (`goods_id`, `result`, `blocker`, `checker_id`, `checked_at`, `created_at`, `updated_at`, `deleted`, `precheck_id`) VALUES (2026112900000110015, '通过', NULL, 7, '2026-11-17 09:20:00', '2026-11-17 09:20:00', '2026-11-17 09:20:00', 0, 2026112900000120002);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100006, '轻野速干运动T恤', '运动户外', '通过', '2026-11-16 09:30:00', '2026-11-17 09:30:00', 0, 2026112900000110016);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100006, '石头户外冲锋衣', '运动户外', '通过', '2026-11-16 09:30:00', '2026-11-17 09:30:00', 0, 2026112900000110017);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-907', '104', '家居', 55000, 33000, '2026-11-26', '已排期', '2026-11-10 10:30:00', '2026-11-25 15:00:00', 0, 2026112900000100007);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100007, '眠光天然乳胶枕', '家居', '通过', '2026-11-14 09:30:00', '2026-11-15 09:30:00', 0, 2026112900000110018);

-- ---- t_goods_precheck ----
INSERT INTO `t_goods_precheck` (`goods_id`, `result`, `blocker`, `checker_id`, `checked_at`, `created_at`, `updated_at`, `deleted`, `precheck_id`) VALUES (2026112900000110018, '通过', NULL, 7, '2026-11-15 09:20:00', '2026-11-15 09:20:00', '2026-11-15 09:20:00', 0, 2026112900000120003);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100007, '眠光天然乳胶枕', '家居', '通过', '2026-11-14 09:30:00', '2026-11-15 09:30:00', 0, 2026112900000110019);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100007, '星辰空气炸锅 5L', '家居', '通过', '2026-11-14 09:30:00', '2026-11-15 09:30:00', 0, 2026112900000110020);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-908', '9', '食品零食', 31000, 19000, '2026-11-27', '已排期', '2026-11-11 10:30:00', '2026-11-26 15:00:00', 0, 2026112900000100008);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100008, '果鲜达冻干榴莲块', '食品零食', '通过', '2026-11-15 09:30:00', '2026-11-16 09:30:00', 0, 2026112900000110021);

-- ---- t_goods_precheck ----
INSERT INTO `t_goods_precheck` (`goods_id`, `result`, `blocker`, `checker_id`, `checked_at`, `created_at`, `updated_at`, `deleted`, `precheck_id`) VALUES (2026112900000110021, '通过', NULL, 7, '2026-11-16 09:20:00', '2026-11-16 09:20:00', '2026-11-16 09:20:00', 0, 2026112900000120004);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100008, '果鲜达每日坚果', '食品零食', '通过', '2026-11-15 09:30:00', '2026-11-16 09:30:00', 0, 2026112900000110022);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100008, '岚山每日坚果礼盒 1.2kg', '食品零食', '通过', '2026-11-15 09:30:00', '2026-11-16 09:30:00', 0, 2026112900000110023);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-909', '106', '母婴亲子', 43000, 27000, '2026-11-25', '进行中', '2026-11-09 10:30:00', '2026-11-24 15:00:00', 0, 2026112900000100009);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100009, '暖阳婴幼儿辅食机', '母婴亲子', '通过', '2026-11-13 09:30:00', '2026-11-14 09:30:00', 0, 2026112900000110024);

-- ---- t_goods_precheck ----
INSERT INTO `t_goods_precheck` (`goods_id`, `result`, `blocker`, `checker_id`, `checked_at`, `created_at`, `updated_at`, `deleted`, `precheck_id`) VALUES (2026112900000110024, '通过', NULL, 7, '2026-11-14 09:20:00', '2026-11-14 09:20:00', '2026-11-14 09:20:00', 0, 2026112900000120005);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100009, '暖阳婴儿柔纸巾', '母婴亲子', '通过', '2026-11-13 09:30:00', '2026-11-14 09:30:00', 0, 2026112900000110025);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100009, '暖阳婴幼儿辅食机', '母婴亲子', '通过', '2026-11-13 09:30:00', '2026-11-14 09:30:00', 0, 2026112900000110026);

-- ---- t_order ----
INSERT INTO `t_order` (`order_no`, `client_id`, `category`, `amount`, `cost`, `expect_start`, `status`, `created_at`, `updated_at`, `deleted`, `order_id`) VALUES ('SO-2026-910', '106', '母婴亲子', 26000, 17000, '2026-12-07', '已驳回', '2026-11-21 10:30:00', '2026-12-06 15:00:00', 0, 2026112900000100010);

-- ---- t_order_goods ----
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100010, '暖阳婴儿柔纸巾', '母婴亲子', '通过', '2026-11-25 09:30:00', '2026-11-26 09:30:00', 0, 2026112900000110027);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100010, '暖阳婴幼儿辅食机', '母婴亲子', '通过', '2026-11-25 09:30:00', '2026-11-26 09:30:00', 0, 2026112900000110028);
INSERT INTO `t_order_goods` (`order_id`, `goods_name`, `category`, `precheck_status`, `created_at`, `updated_at`, `deleted`, `goods_id`) VALUES (2026112900000100010, '暖阳婴幼儿辅食机', '母婴亲子', '通过', '2026-11-25 09:30:00', '2026-11-26 09:30:00', 0, 2026112900000110029);

-- ---- t_schedule ----
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (105, 2, 2026112900000100006, 0, '2026-11-28 19:00:00', '2026-11-28 21:30:00', '2026-11-15 10:00:00', '2026-11-15 10:00:00', 0, 2026112900000060001);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (104, 3, 2026112900000100007, 0, '2026-11-26 19:00:00', '2026-11-26 21:30:00', '2026-11-13 10:00:00', '2026-11-13 10:00:00', 0, 2026112900000060002);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (14, 1, 2026112900000100008, 0, '2026-11-27 19:00:00', '2026-11-27 21:30:00', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000060003);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (1, 2, NULL, 0, '2026-11-29 19:00:00', '2026-11-29 21:30:00', '2026-11-16 10:00:00', '2026-11-16 10:00:00', 0, 2026112900000060004);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (11, 1, NULL, 0, '2026-12-05 19:00:00', '2026-12-05 21:30:00', '2026-11-22 10:00:00', '2026-11-22 10:00:00', 0, 2026112900000060005);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (4, 10, NULL, 0, '2026-12-07 19:00:00', '2026-12-07 21:30:00', '2026-11-24 10:00:00', '2026-11-24 10:00:00', 0, 2026112900000060006);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (103, 12, NULL, 0, '2026-12-09 19:00:00', '2026-12-09 21:30:00', '2026-11-26 10:00:00', '2026-11-26 10:00:00', 0, 2026112900000060007);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (102, 3, NULL, 0, '2026-12-11 19:00:00', '2026-12-11 21:30:00', '2026-11-28 10:00:00', '2026-11-28 10:00:00', 0, 2026112900000060008);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (16, 2, NULL, 0, '2026-12-13 19:00:00', '2026-12-13 21:30:00', '2026-11-30 10:00:00', '2026-11-30 10:00:00', 0, 2026112900000060009);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (108, 3, NULL, 0, '2026-12-16 19:00:00', '2026-12-16 21:30:00', '2026-12-03 10:00:00', '2026-12-03 10:00:00', 0, 2026112900000060010);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (2119722103586426882, 11, NULL, 0, '2026-12-18 19:00:00', '2026-12-18 21:30:00', '2026-12-05 10:00:00', '2026-12-05 10:00:00', 0, 2026112900000060011);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (1, 2, NULL, 0, '2026-12-02 19:00:00', '2026-12-02 21:30:00', '2026-11-19 10:00:00', '2026-11-19 10:00:00', 0, 2026112900000060012);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (1, 1, NULL, 0, '2026-12-08 19:00:00', '2026-12-08 21:30:00', '2026-11-25 10:00:00', '2026-11-25 10:00:00', 0, 2026112900000060013);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (3, 3, NULL, 0, '2026-12-03 19:00:00', '2026-12-03 21:30:00', '2026-11-20 10:00:00', '2026-11-20 10:00:00', 0, 2026112900000060014);
INSERT INTO `t_schedule` (`anchor_id`, `studio_id`, `order_id`, `conflict_flag`, `slot_start`, `slot_end`, `created_at`, `updated_at`, `deleted`, `schedule_id`) VALUES (3, 3, NULL, 0, '2026-12-10 19:00:00', '2026-12-10 21:30:00', '2026-11-27 10:00:00', '2026-11-27 10:00:00', 0, 2026112900000060015);

-- ---- t_session ----
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('1', '1', '1', '2026-11-09 19:00:00', '2026-11-09 21:30:00', '已归档', '2026-11-09 19:00:00', '2026-11-09 21:30:00', 0, 2026112900000070001);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('1', '7', '7', '2026-11-14 15:00:00', '2026-11-14 17:30:00', '已归档', '2026-11-14 15:00:00', '2026-11-14 17:30:00', 0, 2026112900000070002);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('2119722103586426882', '18', '2119722639794638849', '2026-11-15 08:00:00', '2026-11-15 10:30:00', '已归档', '2026-11-15 08:00:00', '2026-11-15 10:30:00', 0, 2026112900000070003);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('105', '109', '109', '2026-11-19 19:00:00', '2026-11-19 21:30:00', '已归档', '2026-11-19 19:00:00', '2026-11-19 21:30:00', 0, 2026112900000070004);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('106', '110', '110', '2026-11-19 22:00:00', '2026-11-20 00:30:00', '已归档', '2026-11-19 22:00:00', '2026-11-20 00:30:00', 0, 2026112900000070005);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('103', '115', '111', '2026-11-21 19:00:00', '2026-11-21 21:30:00', '已归档', '2026-11-21 19:00:00', '2026-11-21 21:30:00', 0, 2026112900000070006);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('102', '116', '112', '2026-11-23 19:00:00', '2026-11-23 21:30:00', '已归档', '2026-11-23 19:00:00', '2026-11-23 21:30:00', 0, 2026112900000070007);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES ('101', '117', '113', '2026-11-25 20:00:00', '2026-11-25 22:30:00', '已归档', '2026-11-25 20:00:00', '2026-11-25 22:30:00', 0, 2026112900000070008);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES (105, 2026112900000100006, 2026112900000060001, '2026-11-28 19:00:00', '2026-11-28 21:30:00', '已归档', '2026-11-28 19:00:00', '2026-11-28 21:30:00', 0, 2026112900000070009);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES (104, 2026112900000100007, 2026112900000060002, '2026-11-26 19:00:00', '2026-11-26 21:30:00', '已归档', '2026-11-26 19:00:00', '2026-11-26 21:30:00', 0, 2026112900000070010);
INSERT INTO `t_session` (`anchor_id`, `order_id`, `schedule_id`, `start_time`, `end_time`, `archive_status`, `created_at`, `updated_at`, `deleted`, `session_id`) VALUES (14, 2026112900000100008, 2026112900000060003, '2026-11-27 19:00:00', '2026-11-27 21:30:00', '已归档', '2026-11-27 19:00:00', '2026-11-27 21:30:00', 0, 2026112900000070011);

-- ---- t_live_metric ----
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 19:10:00', 1662, 15756, 20.3, 9.02, 13597.14, 26, 137, '上场', '开播点名 + 今日机制', NULL, '2026-11-09 19:10:00', 2026112900000080001);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 19:20:00', 2259, 31513, 12.75, 6.41, 35401.83, 26, 159, '讲解', '第 2 件商品讲解', NULL, '2026-11-09 19:20:00', 2026112900000080002);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 19:30:00', 2884, 47270, 16.27, 7.41, 47339.85, 43, 297, NULL, NULL, NULL, '2026-11-09 19:30:00', 2026112900000080003);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 19:40:00', 3525, 63026, 15.23, 5.42, 66293.94, 46, 255, '上架', '组合优惠上架', NULL, '2026-11-09 19:40:00', 2026112900000080004);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 19:50:00', 3918, 78783, 17.67, 10.17, 80183.33, 40, 334, '讲解', '第 5 件商品讲解', NULL, '2026-11-09 19:50:00', 2026112900000080005);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:00:00', 4664, 94540, 17.94, 6.29, 97323.81, 44, 526, NULL, NULL, NULL, '2026-11-09 20:00:00', 2026112900000080006);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:10:00', 3917, 110296, 8.39, 3.94, 115123.12, 58, 276, '预警', '价格对比风险', NULL, '2026-11-09 20:10:00', 2026112900000080007);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:20:00', 3350, 126053, 8.33, 8.92, 126058.53, 52, 377, '讲解', '第 8 件商品讲解', NULL, '2026-11-09 20:20:00', 2026112900000080008);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:30:00', 2777, 141810, 18.35, 3.04, 146851.99, 55, 172, '违规', '功效暗示', NULL, '2026-11-09 20:30:00', 2026112900000080009);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:40:00', 2355, 157566, 18.5, 3.26, 168408.31, 36, 139, NULL, NULL, NULL, '2026-11-09 20:40:00', 2026112900000080010);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 20:50:00', 1748, 173323, 11.57, 9.87, 191432.27, 18, 126, '讲解', '第 11 件商品讲解', NULL, '2026-11-09 20:50:00', 2026112900000080011);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070001, '2026-11-09 21:00:00', 1093, 189080, 10.96, 10.43, 203268.01, 10, 125, '下场', '收尾预告 + 下场福利', NULL, '2026-11-09 21:00:00', 2026112900000080012);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 15:10:00', 1476, 9579, 11.48, 3.46, 10711.49, 23, 119, '上场', '开播点名 + 今日机制', NULL, '2026-11-14 15:10:00', 2026112900000080013);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 15:20:00', 2049, 19159, 9.92, 7.19, 25839.31, 20, 237, '讲解', '第 2 件商品讲解', NULL, '2026-11-14 15:20:00', 2026112900000080014);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 15:30:00', 2759, 28738, 13.03, 3.39, 40130.15, 39, 259, NULL, NULL, NULL, '2026-11-14 15:30:00', 2026112900000080015);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 15:40:00', 3199, 38318, 20.92, 6.27, 62802.32, 51, 283, '上架', '组合优惠上架', NULL, '2026-11-14 15:40:00', 2026112900000080016);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 15:50:00', 3690, 47897, 11.2, 3.89, 74438.17, 28, 251, '讲解', '第 5 件商品讲解', NULL, '2026-11-14 15:50:00', 2026112900000080017);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:00:00', 4346, 57477, 16.57, 4.56, 89251.37, 68, 516, NULL, NULL, NULL, '2026-11-14 16:00:00', 2026112900000080018);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:10:00', 3737, 67057, 18.05, 7.18, 109035.81, 29, 243, '预警', '价格对比风险', NULL, '2026-11-14 16:10:00', 2026112900000080019);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:20:00', 3270, 76636, 16.16, 5.8, 127312.59, 54, 390, '讲解', '第 8 件商品讲解', NULL, '2026-11-14 16:20:00', 2026112900000080020);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:30:00', 2583, 86216, 11.05, 6.89, 147098.88, 29, 256, NULL, NULL, NULL, '2026-11-14 16:30:00', 2026112900000080021);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:40:00', 2058, 95795, 8.38, 8.26, 167849.53, 38, 240, NULL, NULL, NULL, '2026-11-14 16:40:00', 2026112900000080022);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 16:50:00', 1648, 105375, 8.81, 6.27, 190890.02, 24, 130, '讲解', '第 11 件商品讲解', NULL, '2026-11-14 16:50:00', 2026112900000080023);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070002, '2026-11-14 17:00:00', 989, 114955, 18.55, 11.23, 207058.62, 13, 72, '下场', '收尾预告 + 下场福利', NULL, '2026-11-14 17:00:00', 2026112900000080024);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 08:10:00', 1005, 8357, 16.77, 3.56, 9730.59, 10, 117, '上场', '开播点名 + 今日机制', NULL, '2026-11-15 08:10:00', 2026112900000080025);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 08:20:00', 1405, 16714, 19.25, 3.1, 15500.56, 24, 99, '讲解', '第 2 件商品讲解', NULL, '2026-11-15 08:20:00', 2026112900000080026);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 08:30:00', 1560, 25071, 11.41, 10.82, 21081.44, 27, 176, NULL, NULL, NULL, '2026-11-15 08:30:00', 2026112900000080027);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 08:40:00', 1938, 33428, 17.08, 9.42, 31556.66, 23, 132, '上架', '组合优惠上架', NULL, '2026-11-15 08:40:00', 2026112900000080028);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 08:50:00', 2271, 41785, 18.92, 9.78, 42127.76, 18, 201, '讲解', '第 5 件商品讲解', NULL, '2026-11-15 08:50:00', 2026112900000080029);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:00:00', 2676, 50143, 10.18, 4.52, 49405.03, 38, 315, NULL, NULL, NULL, '2026-11-15 09:00:00', 2026112900000080030);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:10:00', 2205, 58500, 8.36, 6.73, 55284.0, 20, 249, '预警', '价格对比风险', NULL, '2026-11-15 09:10:00', 2026112900000080031);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:20:00', 1961, 66857, 13.86, 11.26, 62063.8, 18, 228, '讲解', '第 8 件商品讲解', NULL, '2026-11-15 09:20:00', 2026112900000080032);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:30:00', 1551, 75214, 10.17, 11.78, 68545.8, 18, 105, NULL, NULL, NULL, '2026-11-15 09:30:00', 2026112900000080033);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:40:00', 1352, 83571, 20.62, 3.71, 79231.68, 14, 110, NULL, NULL, NULL, '2026-11-15 09:40:00', 2026112900000080034);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 09:50:00', 927, 91928, 17.02, 11.43, 86261.75, 15, 95, '讲解', '第 11 件商品讲解', NULL, '2026-11-15 09:50:00', 2026112900000080035);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070003, '2026-11-15 10:00:00', 554, 100286, 11.1, 10.73, 91697.14, 6, 49, '下场', '收尾预告 + 下场福利', NULL, '2026-11-15 10:00:00', 2026112900000080036);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 19:10:00', 1778, 11164, 13.29, 9.25, 9893.91, 12, 204, '上场', '开播点名 + 今日机制', NULL, '2026-11-19 19:10:00', 2026112900000080037);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 19:20:00', 2372, 22329, 14.37, 5.7, 19816.12, 18, 208, '讲解', '第 2 件商品讲解', NULL, '2026-11-19 19:20:00', 2026112900000080038);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 19:30:00', 2746, 33494, 17.31, 6.35, 26209.53, 18, 175, NULL, NULL, NULL, '2026-11-19 19:30:00', 2026112900000080039);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 19:40:00', 3480, 44659, 16.27, 11.64, 33780.88, 68, 241, '上架', '组合优惠上架', NULL, '2026-11-19 19:40:00', 2026112900000080040);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 19:50:00', 4038, 55823, 17.74, 7.08, 39857.48, 26, 233, '讲解', '第 5 件商品讲解', NULL, '2026-11-19 19:50:00', 2026112900000080041);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:00:00', 4566, 66988, 11.43, 9.85, 50080.98, 50, 396, NULL, NULL, NULL, '2026-11-19 20:00:00', 2026112900000080042);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:10:00', 3967, 78153, 16.17, 4.9, 59301.88, 28, 351, '预警', '价格对比风险', NULL, '2026-11-19 20:10:00', 2026112900000080043);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:20:00', 3460, 89318, 19.61, 9.72, 65114.21, 49, 258, '讲解', '第 8 件商品讲解', NULL, '2026-11-19 20:20:00', 2026112900000080044);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:30:00', 2934, 100482, 18.3, 7.86, 71987.04, 36, 183, NULL, NULL, NULL, '2026-11-19 20:30:00', 2026112900000080045);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:40:00', 2246, 111647, 14.85, 11.5, 78823.76, 31, 174, NULL, NULL, NULL, '2026-11-19 20:40:00', 2026112900000080046);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 20:50:00', 1649, 122812, 14.05, 6.63, 86536.67, 19, 95, '讲解', '第 11 件商品讲解', NULL, '2026-11-19 20:50:00', 2026112900000080047);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070004, '2026-11-19 21:00:00', 1158, 133977, 19.4, 4.49, 91845.48, 16, 114, '下场', '收尾预告 + 下场福利', NULL, '2026-11-19 21:00:00', 2026112900000080048);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 22:10:00', 1390, 9850, 19.42, 9.34, 18771.12, 14, 146, '上场', '开播点名 + 今日机制', NULL, '2026-11-19 22:10:00', 2026112900000080049);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 22:20:00', 1917, 19700, 11.31, 7.91, 42501.71, 16, 150, '讲解', '第 2 件商品讲解', NULL, '2026-11-19 22:20:00', 2026112900000080050);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 22:30:00', 2183, 29551, 12.69, 3.34, 55384.34, 31, 123, NULL, NULL, NULL, '2026-11-19 22:30:00', 2026112900000080051);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 22:40:00', 2652, 39401, 11.7, 11.86, 79078.21, 22, 191, '上架', '组合优惠上架', NULL, '2026-11-19 22:40:00', 2026112900000080052);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 22:50:00', 3286, 49251, 19.99, 4.48, 100182.89, 38, 305, '讲解', '第 5 件商品讲解', NULL, '2026-11-19 22:50:00', 2026112900000080053);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:00:00', 3577, 59102, 16.16, 10.71, 118598.38, 68, 255, NULL, NULL, NULL, '2026-11-19 23:00:00', 2026112900000080054);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:10:00', 3083, 68952, 11.4, 10.27, 129814.55, 59, 199, '预警', '价格对比风险', NULL, '2026-11-19 23:10:00', 2026112900000080055);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:20:00', 2807, 78802, 20.1, 4.11, 154165.88, 22, 323, '讲解', '第 8 件商品讲解', NULL, '2026-11-19 23:20:00', 2026112900000080056);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:30:00', 2143, 88653, 16.21, 3.46, 170497.67, 25, 186, NULL, NULL, NULL, '2026-11-19 23:30:00', 2026112900000080057);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:40:00', 1737, 98503, 11.76, 6.61, 183290.28, 28, 151, NULL, NULL, NULL, '2026-11-19 23:40:00', 2026112900000080058);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-19 23:50:00', 1356, 108353, 16.09, 9.64, 204272.51, 11, 100, '讲解', '第 11 件商品讲解', NULL, '2026-11-19 23:50:00', 2026112900000080059);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070005, '2026-11-20 00:00:00', 1015, 118204, 8.86, 8.13, 219469.84, 6, 56, '下场', '收尾预告 + 下场福利', NULL, '2026-11-20 00:00:00', 2026112900000080060);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 19:10:00', 1613, 6700, 8.55, 10.27, 10138.09, 19, 142, '上场', '开播点名 + 今日机制', NULL, '2026-11-21 19:10:00', 2026112900000080061);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 19:20:00', 2252, 13401, 20.15, 3.73, 20489.47, 21, 255, '讲解', '第 2 件商品讲解', NULL, '2026-11-21 19:20:00', 2026112900000080062);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 19:30:00', 2743, 20102, 8.28, 8.28, 38996.36, 18, 185, NULL, NULL, NULL, '2026-11-21 19:30:00', 2026112900000080063);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 19:40:00', 3180, 26802, 18.11, 7.19, 51466.62, 61, 341, '上架', '组合优惠上架', NULL, '2026-11-21 19:40:00', 2026112900000080064);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 19:50:00', 3888, 33503, 11.46, 5.76, 67390.71, 34, 437, '讲解', '第 5 件商品讲解', NULL, '2026-11-21 19:50:00', 2026112900000080065);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:00:00', 4374, 40204, 16.91, 9.62, 80721.62, 80, 300, NULL, NULL, NULL, '2026-11-21 20:00:00', 2026112900000080066);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:10:00', 3858, 46904, 15.53, 10.03, 98717.48, 54, 413, '预警', '价格对比风险', NULL, '2026-11-21 20:10:00', 2026112900000080067);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:20:00', 3205, 53605, 15.72, 4.41, 106811.02, 46, 365, '讲解', '第 8 件商品讲解', NULL, '2026-11-21 20:20:00', 2026112900000080068);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:30:00', 2625, 60306, 10.67, 7.57, 116656.01, 46, 194, NULL, NULL, NULL, '2026-11-21 20:30:00', 2026112900000080069);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:40:00', 2049, 67006, 18.71, 7.79, 129244.12, 21, 180, NULL, NULL, NULL, '2026-11-21 20:40:00', 2026112900000080070);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 20:50:00', 1630, 73707, 12.41, 3.51, 140654.83, 23, 109, '讲解', '第 11 件商品讲解', NULL, '2026-11-21 20:50:00', 2026112900000080071);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070006, '2026-11-21 21:00:00', 1099, 80408, 14.26, 9.71, 152468.69, 16, 73, '下场', '收尾预告 + 下场福利', NULL, '2026-11-21 21:00:00', 2026112900000080072);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 19:10:00', 1398, 8856, 11.7, 9.62, 13469.47, 16, 80, '上场', '开播点名 + 今日机制', NULL, '2026-11-23 19:10:00', 2026112900000080073);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 19:20:00', 1913, 17713, 8.75, 6.97, 20547.8, 32, 156, '讲解', '第 2 件商品讲解', NULL, '2026-11-23 19:20:00', 2026112900000080074);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 19:30:00', 2331, 26569, 13.36, 7.75, 34505.83, 37, 251, NULL, NULL, NULL, '2026-11-23 19:30:00', 2026112900000080075);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 19:40:00', 2656, 35426, 16.35, 10.26, 49088.39, 40, 310, '上架', '组合优惠上架', NULL, '2026-11-23 19:40:00', 2026112900000080076);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 19:50:00', 3129, 44282, 12.58, 8.28, 60876.89, 60, 362, '讲解', '第 5 件商品讲解', NULL, '2026-11-23 19:50:00', 2026112900000080077);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:00:00', 3660, 53139, 19.34, 11.61, 75611.22, 66, 213, NULL, NULL, NULL, '2026-11-23 20:00:00', 2026112900000080078);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:10:00', 3143, 61996, 17.26, 6.13, 90408.64, 35, 271, '预警', '价格对比风险', NULL, '2026-11-23 20:10:00', 2026112900000080079);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:20:00', 2774, 70852, 8.96, 5.75, 97673.92, 55, 325, '讲解', '第 8 件商品讲解', NULL, '2026-11-23 20:20:00', 2026112900000080080);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:30:00', 2259, 79709, 16.18, 11.03, 110543.33, 41, 212, '违规', '功效暗示', NULL, '2026-11-23 20:30:00', 2026112900000080081);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:40:00', 1754, 88565, 20.2, 3.08, 124287.68, 11, 157, NULL, NULL, NULL, '2026-11-23 20:40:00', 2026112900000080082);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 20:50:00', 1486, 97422, 15.67, 8.58, 137791.59, 18, 131, '讲解', '第 11 件商品讲解', NULL, '2026-11-23 20:50:00', 2026112900000080083);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070007, '2026-11-23 21:00:00', 931, 106279, 19.8, 10.21, 144868.83, 12, 68, '下场', '收尾预告 + 下场福利', NULL, '2026-11-23 21:00:00', 2026112900000080084);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 20:10:00', 1280, 17039, 14.6, 9.51, 18082.96, 19, 131, '上场', '开播点名 + 今日机制', NULL, '2026-11-25 20:10:00', 2026112900000080085);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 20:20:00', 1664, 34079, 16.16, 6.85, 30471.21, 27, 125, '讲解', '第 2 件商品讲解', NULL, '2026-11-25 20:20:00', 2026112900000080086);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 20:30:00', 1982, 51119, 13.01, 3.76, 47194.17, 23, 171, NULL, NULL, NULL, '2026-11-25 20:30:00', 2026112900000080087);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 20:40:00', 2538, 68158, 13.07, 6.04, 65671.76, 43, 200, '上架', '组合优惠上架', NULL, '2026-11-25 20:40:00', 2026112900000080088);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 20:50:00', 2828, 85198, 18.34, 8.65, 80595.97, 44, 297, '讲解', '第 5 件商品讲解', NULL, '2026-11-25 20:50:00', 2026112900000080089);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:00:00', 3228, 102238, 10.49, 11.34, 99112.28, 35, 275, NULL, NULL, NULL, '2026-11-25 21:00:00', 2026112900000080090);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:10:00', 2839, 119277, 10.28, 11.46, 118993.96, 52, 162, '预警', '价格对比风险', NULL, '2026-11-25 21:10:00', 2026112900000080091);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:20:00', 2368, 136317, 9.43, 4.02, 134829.05, 15, 172, '讲解', '第 8 件商品讲解', NULL, '2026-11-25 21:20:00', 2026112900000080092);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:30:00', 1909, 153357, 16.27, 8.99, 153759.9, 19, 145, '违规', '绝对化用语命中', NULL, '2026-11-25 21:30:00', 2026112900000080093);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:40:00', 1589, 170396, 10.93, 7.16, 171415.17, 21, 127, NULL, NULL, NULL, '2026-11-25 21:40:00', 2026112900000080094);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 21:50:00', 1156, 187436, 18.43, 11.49, 184127.66, 15, 127, '讲解', '第 11 件商品讲解', NULL, '2026-11-25 21:50:00', 2026112900000080095);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070008, '2026-11-25 22:00:00', 707, 204476, 14.7, 8.55, 196365.34, 5, 76, '下场', '收尾预告 + 下场福利', NULL, '2026-11-25 22:00:00', 2026112900000080096);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 19:10:00', 1994, 10716, 19.62, 8.25, 8917.77, 30, 213, '上场', '开播点名 + 今日机制', NULL, '2026-11-28 19:10:00', 2026112900000080097);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 19:20:00', 2486, 21433, 16.75, 6.05, 16221.36, 34, 185, '讲解', '第 2 件商品讲解', NULL, '2026-11-28 19:20:00', 2026112900000080098);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 19:30:00', 3093, 32149, 12.6, 3.72, 26734.76, 44, 331, NULL, NULL, NULL, '2026-11-28 19:30:00', 2026112900000080099);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 19:40:00', 3806, 42866, 15.5, 7.56, 34447.52, 74, 312, '上架', '组合优惠上架', NULL, '2026-11-28 19:40:00', 2026112900000080100);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 19:50:00', 4474, 53582, 18.26, 11.6, 39768.19, 89, 387, '讲解', '第 5 件商品讲解', NULL, '2026-11-28 19:50:00', 2026112900000080101);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:00:00', 5131, 64299, 19.2, 9.43, 50814.62, 102, 384, NULL, NULL, NULL, '2026-11-28 20:00:00', 2026112900000080102);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:10:00', 4455, 75015, 17.22, 9.73, 58738.38, 80, 402, '预警', '价格对比风险', NULL, '2026-11-28 20:10:00', 2026112900000080103);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:20:00', 3737, 85732, 10.0, 8.98, 64531.14, 36, 360, '讲解', '第 8 件商品讲解', NULL, '2026-11-28 20:20:00', 2026112900000080104);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:30:00', 3203, 96448, 8.38, 10.54, 75534.04, 50, 250, '违规', '功效暗示', NULL, '2026-11-28 20:30:00', 2026112900000080105);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:40:00', 2499, 107165, 11.6, 11.0, 85825.3, 21, 221, NULL, NULL, NULL, '2026-11-28 20:40:00', 2026112900000080106);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 20:50:00', 1873, 117881, 8.2, 9.21, 95849.55, 30, 104, '讲解', '第 11 件商品讲解', NULL, '2026-11-28 20:50:00', 2026112900000080107);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070009, '2026-11-28 21:00:00', 1311, 128598, 13.62, 7.27, 101108.89, 25, 91, '下场', '收尾预告 + 下场福利', NULL, '2026-11-28 21:00:00', 2026112900000080108);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 19:10:00', 1665, 9516, 10.24, 6.53, 10344.04, 10, 126, '上场', '开播点名 + 今日机制', NULL, '2026-11-26 19:10:00', 2026112900000080109);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 19:20:00', 2375, 19032, 16.24, 5.76, 19631.98, 37, 190, '讲解', '第 2 件商品讲解', NULL, '2026-11-26 19:20:00', 2026112900000080110);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 19:30:00', 2844, 28549, 17.51, 8.5, 30758.22, 37, 320, NULL, NULL, NULL, '2026-11-26 19:30:00', 2026112900000080111);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 19:40:00', 3275, 38065, 12.11, 6.54, 42413.1, 62, 243, '上架', '组合优惠上架', NULL, '2026-11-26 19:40:00', 2026112900000080112);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 19:50:00', 4015, 47581, 17.13, 10.6, 52571.48, 34, 331, '讲解', '第 5 件商品讲解', NULL, '2026-11-26 19:50:00', 2026112900000080113);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:00:00', 4545, 57098, 17.97, 10.35, 61178.11, 61, 544, NULL, NULL, NULL, '2026-11-26 20:00:00', 2026112900000080114);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:10:00', 3870, 66614, 19.67, 3.98, 67592.82, 48, 221, '预警', '价格对比风险', NULL, '2026-11-26 20:10:00', 2026112900000080115);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:20:00', 3500, 76130, 17.55, 8.65, 80590.64, 50, 217, '讲解', '第 8 件商品讲解', NULL, '2026-11-26 20:20:00', 2026112900000080116);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:30:00', 2758, 85647, 11.61, 10.72, 92127.22, 38, 266, '违规', '限时用语不规范', NULL, '2026-11-26 20:30:00', 2026112900000080117);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:40:00', 2236, 95163, 17.19, 4.69, 105904.08, 24, 232, NULL, NULL, NULL, '2026-11-26 20:40:00', 2026112900000080118);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 20:50:00', 1744, 104679, 17.87, 4.81, 116647.73, 17, 191, '讲解', '第 11 件商品讲解', NULL, '2026-11-26 20:50:00', 2026112900000080119);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070010, '2026-11-26 21:00:00', 1033, 114196, 12.9, 4.6, 124544.98, 12, 111, '下场', '收尾预告 + 下场福利', NULL, '2026-11-26 21:00:00', 2026112900000080120);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 19:10:00', 1938, 15247, 19.18, 4.18, 11957.55, 34, 159, '上场', '开播点名 + 今日机制', NULL, '2026-11-27 19:10:00', 2026112900000080121);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 19:20:00', 2424, 30495, 12.37, 4.73, 23282.68, 40, 167, '讲解', '第 2 件商品讲解', NULL, '2026-11-27 19:20:00', 2026112900000080122);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 19:30:00', 3094, 45742, 12.03, 10.33, 38164.69, 27, 180, NULL, NULL, NULL, '2026-11-27 19:30:00', 2026112900000080123);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 19:40:00', 3702, 60990, 16.99, 9.66, 47695.66, 43, 226, '上架', '组合优惠上架', NULL, '2026-11-27 19:40:00', 2026112900000080124);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 19:50:00', 4398, 76237, 11.7, 6.34, 60207.31, 70, 399, '讲解', '第 5 件商品讲解', NULL, '2026-11-27 19:50:00', 2026112900000080125);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:00:00', 5088, 91485, 14.51, 5.28, 71484.56, 86, 598, NULL, NULL, NULL, '2026-11-27 20:00:00', 2026112900000080126);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:10:00', 4269, 106732, 10.42, 7.82, 80143.68, 58, 429, '预警', '价格对比风险', NULL, '2026-11-27 20:10:00', 2026112900000080127);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:20:00', 3721, 121980, 12.37, 8.38, 90355.66, 54, 351, '讲解', '第 8 件商品讲解', NULL, '2026-11-27 20:20:00', 2026112900000080128);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:30:00', 3166, 137227, 17.96, 10.41, 104506.71, 59, 255, NULL, NULL, NULL, '2026-11-27 20:30:00', 2026112900000080129);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:40:00', 2582, 152475, 8.32, 3.5, 111154.22, 43, 265, NULL, NULL, NULL, '2026-11-27 20:40:00', 2026112900000080130);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 20:50:00', 1759, 167722, 14.49, 10.57, 120296.66, 13, 169, '讲解', '第 11 件商品讲解', NULL, '2026-11-27 20:50:00', 2026112900000080131);
INSERT INTO `t_live_metric` (`session_id`, `stat_time`, `online`, `viewers`, `enter_rate`, `click_rate`, `gmv`, `comments`, `likes`, `event_type`, `event_label`, `event_ref_id`, `created_at`, `id`) VALUES (2026112900000070011, '2026-11-27 21:00:00', 1259, 182970, 15.61, 8.53, 132289.28, 15, 138, '下场', '收尾预告 + 下场福利', NULL, '2026-11-27 21:00:00', 2026112900000080132);

-- ---- t_schedule_material ----
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('1', '2122512457163358210', NULL, 6, '运营经理', '2026-11-09 12:00:00', 0, 2026112900000090001);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('1', '2122700000000000001', NULL, 6, '运营经理', '2026-11-09 12:00:00', 0, 2026112900000090002);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('7', '2122612346891370497', NULL, 6, '运营经理', '2026-11-14 12:00:00', 0, 2026112900000090003);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('7', '2121163187835490305', NULL, 6, '运营经理', '2026-11-14 12:00:00', 0, 2026112900000090004);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('2119722639794638849', '2122700000000000056', NULL, 6, '运营经理', '2026-11-15 12:00:00', 0, 2026112900000090005);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('2119722639794638849', '2122700000000000052', NULL, 6, '运营经理', '2026-11-15 12:00:00', 0, 2026112900000090006);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('109', '2122700000000000068', NULL, 6, '运营经理', '2026-11-19 12:00:00', 0, 2026112900000090007);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('109', '2122700000000000072', NULL, 6, '运营经理', '2026-11-19 12:00:00', 0, 2026112900000090008);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('110', '110', NULL, 6, '运营经理', '2026-11-19 12:00:00', 0, 2026112900000090009);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('110', '106', NULL, 6, '运营经理', '2026-11-19 12:00:00', 0, 2026112900000090010);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('111', '102', NULL, 6, '运营经理', '2026-11-21 12:00:00', 0, 2026112900000090011);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('112', '103', NULL, 6, '运营经理', '2026-11-23 12:00:00', 0, 2026112900000090012);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('112', '2122257509775413250', NULL, 6, '运营经理', '2026-11-23 12:00:00', 0, 2026112900000090013);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('113', '101', NULL, 6, '运营经理', '2026-11-25 12:00:00', 0, 2026112900000090014);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES ('113', '2122700000000000031', NULL, 6, '运营经理', '2026-11-25 12:00:00', 0, 2026112900000090015);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES (2026112900000060001, '2122700000000000068', NULL, 6, '运营经理', '2026-11-28 12:00:00', 0, 2026112900000090016);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES (2026112900000060001, '2122700000000000072', NULL, 6, '运营经理', '2026-11-28 12:00:00', 0, 2026112900000090017);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES (2026112900000060002, '104', NULL, 6, '运营经理', '2026-11-26 12:00:00', 0, 2026112900000090018);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES (2026112900000060002, '2122700000000000060', NULL, 6, '运营经理', '2026-11-26 12:00:00', 0, 2026112900000090019);
INSERT INTO `t_schedule_material` (`schedule_id`, `material_id`, `request_id`, `bound_by`, `bound_by_name`, `bound_at`, `deleted`, `id`) VALUES (2026112900000060003, '2122700000000000018', NULL, 6, '运营经理', '2026-11-27 12:00:00', 0, 2026112900000090020);

-- ---- t_settlement ----
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('1', '1', 50000.0, 1500.0, 10000.0, 30400.0, 8100.0, '已结算', '2026-11-24', '2026-11-24 16:40:00', '2026-11-09 23:30:00', 2026112900000130001);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('7', '1', 52000.0, 1560.0, 10400.0, 33904.0, 6136.0, '待结算', '2026-11-29', NULL, '2026-11-14 23:30:00', 2026112900000130002);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('18', '2119722103586426882', 33000.0, 990.0, 6600.0, 21516.0, 3894.0, '待结算', '2026-11-30', NULL, '2026-11-15 23:30:00', 2026112900000130003);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('109', '105', 62000.0, 1860.0, 9300.0, 41788.0, 9052.0, '待结算', '2026-12-04', NULL, '2026-11-19 23:30:00', 2026112900000130004);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('110', '106', 38000.0, 1140.0, 3800.0, 19760.0, 13300.0, '待结算', '2026-12-04', NULL, '2026-11-19 23:30:00', 2026112900000130005);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('115', '103', 74000.0, 2220.0, 14800.0, 53132.0, 3848.0, '待结算', '2026-12-06', NULL, '2026-11-21 23:30:00', 2026112900000130006);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('116', '102', 52000.0, 1560.0, 5200.0, 29328.0, 15912.0, '待结算', '2026-12-08', NULL, '2026-11-23 23:30:00', 2026112900000130007);
INSERT INTO `t_settlement` (`order_id`, `anchor_id`, `settle_amount`, `platform_fee`, `anchor_share`, `cost`, `gross_profit`, `status`, `due_date`, `settled_at`, `created_at`, `id`) VALUES ('117', '101', 68000.0, 2040.0, 10200.0, 44336.0, 11424.0, '待结算', '2026-12-10', NULL, '2026-11-25 23:30:00', 2026112900000130008);

-- ---- t_selection_plan ----
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070001, 2026112900000200003, 1, 10, '卖点拆解 + 场景演示', '已讲', '2026-11-09 12:00:00', 2026112900000190001);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070001, 11, 2, 10, '用户见证 + 售后承诺', '已讲', '2026-11-09 12:00:00', 2026112900000190002);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070001, 1, 3, 8, '规格对比 + 适用人群', '已讲', '2026-11-09 12:00:00', 2026112900000190003);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070001, 2026112900000200002, 4, 10, '价格锚点 + 组合优惠', '已讲', '2026-11-09 12:00:00', 2026112900000190004);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070001, 2, 5, 12, '答疑互动 + 复购引导', '跳过', '2026-11-09 12:00:00', 2026112900000190005);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070002, 2026112900000200002, 1, 12, '卖点拆解 + 场景演示', '已讲', '2026-11-14 12:00:00', 2026112900000190006);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070002, 2, 2, 10, '用户见证 + 售后承诺', '已讲', '2026-11-14 12:00:00', 2026112900000190007);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070002, 11, 3, 8, '用户见证 + 售后承诺', '已讲', '2026-11-14 12:00:00', 2026112900000190008);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070002, 2026112900000200003, 4, 12, '卖点拆解 + 场景演示', '已讲', '2026-11-14 12:00:00', 2026112900000190009);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070002, 1, 5, 8, '卖点拆解 + 场景演示', '跳过', '2026-11-14 12:00:00', 2026112900000190010);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070003, 7, 1, 12, '库存播报 + 催单话术', '已讲', '2026-11-15 12:00:00', 2026112900000190011);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070003, 15, 2, 12, '用户见证 + 售后承诺', '已讲', '2026-11-15 12:00:00', 2026112900000190012);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070004, 2026112900000200007, 1, 12, '规格对比 + 适用人群', '已讲', '2026-11-19 12:00:00', 2026112900000190013);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070004, 22, 2, 12, '规格对比 + 适用人群', '已讲', '2026-11-19 12:00:00', 2026112900000190014);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070004, 21, 3, 12, '价格锚点 + 组合优惠', '已讲', '2026-11-19 12:00:00', 2026112900000190015);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070005, 2026112900000200003, 1, 12, '库存播报 + 催单话术', '已讲', '2026-11-19 12:00:00', 2026112900000190016);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070005, 11, 2, 10, '卖点拆解 + 场景演示', '已讲', '2026-11-19 12:00:00', 2026112900000190017);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070005, 2026112900000200002, 3, 8, '用户见证 + 售后承诺', '已讲', '2026-11-19 12:00:00', 2026112900000190018);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070005, 2, 4, 10, '规格对比 + 适用人群', '已讲', '2026-11-19 12:00:00', 2026112900000190019);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070005, 1, 5, 8, '价格锚点 + 组合优惠', '跳过', '2026-11-19 12:00:00', 2026112900000190020);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070006, 20, 1, 8, '库存播报 + 催单话术', '已讲', '2026-11-21 12:00:00', 2026112900000190021);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070006, 19, 2, 12, '用户见证 + 售后承诺', '已讲', '2026-11-21 12:00:00', 2026112900000190022);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070007, 6, 1, 12, '卖点拆解 + 场景演示', '已讲', '2026-11-23 12:00:00', 2026112900000190023);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070007, 17, 2, 10, '答疑互动 + 复购引导', '已讲', '2026-11-23 12:00:00', 2026112900000190024);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070007, 7, 3, 10, '答疑互动 + 复购引导', '已讲', '2026-11-23 12:00:00', 2026112900000190025);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070007, 2026112900000200001, 4, 12, '规格对比 + 适用人群', '已讲', '2026-11-23 12:00:00', 2026112900000190026);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070007, 2026112900000200009, 5, 8, '答疑互动 + 复购引导', '跳过', '2026-11-23 12:00:00', 2026112900000190027);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 2026112900000200005, 1, 8, '卖点拆解 + 场景演示', '已讲', '2026-11-25 12:00:00', 2026112900000190028);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 2026112900000200010, 2, 8, '用户见证 + 售后承诺', '已讲', '2026-11-25 12:00:00', 2026112900000190029);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 14, 3, 10, '价格锚点 + 组合优惠', '已讲', '2026-11-25 12:00:00', 2026112900000190030);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 10, 4, 10, '答疑互动 + 复购引导', '已讲', '2026-11-25 12:00:00', 2026112900000190031);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 2026112900000200004, 5, 10, '库存播报 + 催单话术', '跳过', '2026-11-25 12:00:00', 2026112900000190032);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070008, 13, 6, 10, '规格对比 + 适用人群', '跳过', '2026-11-25 12:00:00', 2026112900000190033);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070009, 22, 1, 10, '答疑互动 + 复购引导', '已讲', '2026-11-28 12:00:00', 2026112900000190034);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070009, 21, 2, 10, '答疑互动 + 复购引导', '已讲', '2026-11-28 12:00:00', 2026112900000190035);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070009, 2026112900000200007, 3, 8, '答疑互动 + 复购引导', '已讲', '2026-11-28 12:00:00', 2026112900000190036);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070010, 2026112900000200006, 1, 8, '价格锚点 + 组合优惠', '已讲', '2026-11-26 12:00:00', 2026112900000190037);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070010, 9, 2, 10, '答疑互动 + 复购引导', '已讲', '2026-11-26 12:00:00', 2026112900000190038);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070010, 2026112900000200006, 3, 8, '答疑互动 + 复购引导', '已讲', '2026-11-26 12:00:00', 2026112900000190039);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070011, 17, 1, 10, '价格锚点 + 组合优惠', '已讲', '2026-11-27 12:00:00', 2026112900000190040);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070011, 2026112900000200009, 2, 10, '库存播报 + 催单话术', '已讲', '2026-11-27 12:00:00', 2026112900000190041);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070011, 7, 3, 10, '卖点拆解 + 场景演示', '已讲', '2026-11-27 12:00:00', 2026112900000190042);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070011, 2026112900000200001, 4, 10, '规格对比 + 适用人群', '已讲', '2026-11-27 12:00:00', 2026112900000190043);
INSERT INTO `t_selection_plan` (`session_id`, `product_id`, `seq`, `slot_minutes`, `script_text`, `status`, `created_at`, `id`) VALUES (2026112900000070011, 6, 5, 8, '用户见证 + 售后承诺', '跳过', '2026-11-27 12:00:00', 2026112900000190044);

-- ---- t_contract ----
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (8, 'HT-2026-208', '2026-01-01', '2026-12-10', 18.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140001);
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (9, 'HT-2026-209', '2026-01-01', '2027-01-10', 22.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140002);
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (10, 'HT-2026-210', '2026-01-01', '2027-02-28', 15.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140003);
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (11, 'HT-2026-211', '2026-01-01', '2027-03-20', 24.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140004);
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (13, 'HT-2026-213', '2026-01-01', '2026-12-18', 12.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140005);
INSERT INTO `t_contract` (`anchor_id`, `contract_no`, `start_date`, `end_date`, `commission_rate`, `status`, `created_at`, `updated_at`, `deleted`, `contract_id`) VALUES (16, 'HT-2026-216', '2026-01-01', '2027-05-30', 16.0, '履约中', '2026-08-01 10:00:00', '2026-08-01 10:00:00', 0, 2026112900000140006);

-- ---- t_contract_renewal ----
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('2', '续约', '25.00', '25.00', '2026-10-16', '2027-02-28', 6, '续约登记生效，到期日已回写合同本体', '2026-10-16 14:20:00', '2026-10-16 14:20:00', 0, 2026112900000150001);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('3', '续约', '18.00', '18.00', '2026-11-09', '2027-05-31', 6, '续约登记生效，到期日已回写合同本体', '2026-11-09 14:20:00', '2026-11-09 14:20:00', 0, 2026112900000150002);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('5', '续约', '20.00', '20.00', '2026-11-14', '2027-08-31', 6, '续约登记生效，到期日已回写合同本体', '2026-11-14 14:20:00', '2026-11-14 14:20:00', 0, 2026112900000150003);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('10002', '变更', '10.00', 13.0, '2026-10-19', NULL, 6, '佣金率上调，结算毛利口径随合同生效', '2026-10-19 14:20:00', '2026-10-19 14:20:00', 0, 2026112900000150004);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('10005', '续约', '15.00', '15.00', '2026-11-21', '2027-12-15', 6, '续约登记生效，到期日已回写合同本体', '2026-11-21 14:20:00', '2026-11-21 14:20:00', 0, 2026112900000150005);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('4', '续约', '22.00', '22.00', '2026-11-06', '2027-12-17', 6, '续约登记生效，到期日已回写合同本体', '2026-11-06 14:20:00', '2026-11-06 14:20:00', 0, 2026112900000150006);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('1', '续约', '20.00', '20.00', '2026-10-22', '2027-12-31', 6, '续约登记生效，到期日已回写合同本体', '2026-10-22 14:20:00', '2026-10-22 14:20:00', 0, 2026112900000150007);
INSERT INTO `t_contract_renewal` (`contract_id`, `change_type`, `before_rate`, `after_rate`, `effective_date`, `new_end_date`, `operator_id`, `remark`, `created_at`, `updated_at`, `deleted`, `renewal_id`) VALUES ('10006', '终止', '10.00', '10.00', '2026-11-16', NULL, 6, '双方确认不再续约，合同转已终止', '2026-11-16 14:20:00', '2026-11-16 14:20:00', 0, 2026112900000150008);

-- ---- t_anchor_cert ----
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (101, '行业资质', 'ZY-行-89986', '2026-12-12', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160001);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (9, '健康证', 'ZY-健-22266', '2026-12-25', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160002);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (11, '平台认证', 'ZY-平-99168', '2027-02-11', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160003);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (108, '行业资质', 'ZY-行-78067', '2027-01-19', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160004);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (5, '实名备案', 'ZY-实-08375', '2026-12-30', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160005);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (104, '健康证', 'ZY-健-56719', '2027-04-08', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160006);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (2119722103586426882, '平台认证', 'ZY-平-83992', '2027-03-15', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160007);
INSERT INTO `t_anchor_cert` (`anchor_id`, `cert_type`, `cert_no`, `expire_date`, `created_at`, `updated_at`, `deleted`, `cert_id`) VALUES (103, '行业资质', 'ZY-行-85718', '2027-05-20', '2026-09-20 10:00:00', '2026-09-20 10:00:00', 0, 2026112900000160008);

-- ---- t_alert_triage ----
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('cert', 2026112900000160001, 'new', 'manager', 6, '待分诊，先确认责任人是否在约', '2026-11-28 09:30:00', '2026-11-29 15:00:00', 0, 2026112900000170001);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('cert', 2026112900000160002, 'triaged', 'manager', 6, '已分诊：属正常临期，走续约流程', '2026-11-27 09:30:00', '2026-11-28 15:00:00', 0, 2026112900000170002);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('cert', 2026112900000160004, 'assigned', 'manager', 6, '已指派运营经理办理', '2026-11-26 09:30:00', '2026-11-27 15:00:00', 0, 2026112900000170003);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('cert', 2026112900000160005, 'closed', 'manager', 6, '已闭环：续约登记完成并已回写到期日', '2026-11-25 09:30:00', '2026-11-26 15:00:00', 0, 2026112900000170004);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('contract', '10005', 'new', 'manager', 6, '待分诊，先确认责任人是否在约', '2026-11-24 09:30:00', '2026-11-25 15:00:00', 0, 2026112900000170005);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('contract', '4', 'triaged', 'manager', 6, '已分诊：属正常临期，走续约流程', '2026-11-23 09:30:00', '2026-11-24 15:00:00', 0, 2026112900000170006);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('contract', '1', 'assigned', 'manager', 6, '已指派运营经理办理', '2026-11-22 09:30:00', '2026-11-23 15:00:00', 0, 2026112900000170007);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('contract', '10006', 'closed', 'manager', 6, '已闭环：续约登记完成并已回写到期日', '2026-11-21 09:30:00', '2026-11-22 15:00:00', 0, 2026112900000170008);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('rectify', '9', 'new', 'operator', 6, '待分诊，先确认责任人是否在约', '2026-11-20 09:30:00', '2026-11-21 15:00:00', 0, 2026112900000170009);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('rectify', '2', 'triaged', 'operator', 6, '已分诊：属正常临期，走续约流程', '2026-11-19 09:30:00', '2026-11-20 15:00:00', 0, 2026112900000170010);
INSERT INTO `t_alert_triage` (`kind`, `source_id`, `status`, `assignee_role`, `assignee_id`, `note`, `created_at`, `updated_at`, `deleted`, `triage_id`) VALUES ('rectify', '102', 'assigned', 'operator', 6, '已指派运营经理办理', '2026-11-18 09:30:00', '2026-11-19 15:00:00', 0, 2026112900000170011);

-- ---- t_notice ----
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('合规预警：绝对化用语命中（阿凯）', '合规预警：绝对化用语命中（阿凯），详见对应业务页面。', '预警', '紧急', 'rechecker', '2026-11-29 10:53:00', 2026112900000180001);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('今日 19:00 林小满美妆专场开播提醒', '今日 19:00 林小满美妆专场开播提醒，详见对应业务页面。', '系统', '普通', 'operator', '2026-11-29 14:12:00', 2026112900000180002);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('12 月大促排期已确认 7 场', '12 月大促排期已确认 7 场，详见对应业务页面。', '系统', '普通', 'manager', '2026-11-28 19:36:00', 2026112900000180003);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('结算单待确认（岚山食品 11 月）', '结算单待确认（岚山食品 11 月），详见对应业务页面。', '审批', '普通', 'manager', '2026-11-28 19:37:00', 2026112900000180004);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('主播证照临期提醒（苏晴 健康证）', '主播证照临期提醒（苏晴 健康证），详见对应业务页面。', '预警', '重要', 'manager', '2026-11-28 19:07:00', 2026112900000180005);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('整改任务即将逾期（小北 3C 专场）', '整改任务即将逾期（小北 3C 专场），详见对应业务页面。', '预警', '紧急', 'operator', '2026-11-27 09:41:00', 2026112900000180006);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('规则库新增 12 条违禁词已发布', '规则库新增 12 条违禁词已发布，详见对应业务页面。', '系统', '重要', 'rechecker', '2026-11-27 19:37:00', 2026112900000180007);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('上播申请待审批：坚果礼盒专场', '上播申请待审批：坚果礼盒专场，详见对应业务页面。', '审批', '重要', 'manager', '2026-11-26 14:28:00', 2026112900000180008);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('复核驳回原因已回传操作员', '复核驳回原因已回传操作员，详见对应业务页面。', '审批', '普通', 'operator', '2026-11-26 10:15:00', 2026112900000180009);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('商单预检结果更新（初晴护肤）', '商单预检结果更新（初晴护肤），详见对应业务页面。', '预警', '重要', 'manager', '2026-11-25 10:36:00', 2026112900000180010);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('场次复盘数据已归档 3 场', '场次复盘数据已归档 3 场，详见对应业务页面。', '系统', '普通', 'all', '2026-11-24 16:14:00', 2026112900000180011);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('合规培训开课：食品类目宣称红线', '合规培训开课：食品类目宣称红线，详见对应业务页面。', '系统', '普通', 'operator', '2026-11-23 16:42:00', 2026112900000180012);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('合同续约登记生效（眠光家居）', '合同续约登记生效（眠光家居），详见对应业务页面。', '审批', '重要', 'manager', '2026-11-21 10:32:00', 2026112900000180013);
INSERT INTO `t_notice` (`title`, `content`, `type`, `level`, `target_role`, `created_at`, `id`) VALUES ('变体词库新增谐音样本 10 条', '变体词库新增谐音样本 10 条，详见对应业务页面。', '系统', '普通', 'rechecker', '2026-11-20 10:41:00', 2026112900000180014);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (102, '话术', '家人们，这款精华质地清爽，早晚都能用，敏感肌建议先做耳后测试，效果因人而异。', 1, 395176811852416113, '未提交', NULL, '2026-11-16 10:50:00', '2026-11-16 15:02:00', 0, 2026112900000010001);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (8, '话术', '这件外套版型偏宽松，秋冬通勤都能穿，尺码表和实物颜色以商品页为准。', 2, 261344192557451217, '未提交', '自检通过：未命中违禁/绝对化用语', '2026-11-26 10:13:00', '2026-11-26 15:21:00', 0, 2026112900000010002);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (5, '口播脚本', '坚果是独立小包装，日常囤货方便，配料表我念一下，大家按自己口味选。', 1, 135864708758385806, '未提交', NULL, '2026-11-19 10:21:00', '2026-11-19 15:25:00', 0, 2026112900000010003);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (108, '口播脚本', '空气炸锅做薯条不用放油，具体口感看个人习惯，容量 5L 三口之家够用。', 3, 379229753859692610, '未提交', '自检通过：未命中违禁/绝对化用语', '2026-11-19 10:49:00', '2026-11-19 15:01:00', 0, 2026112900000010004);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (4, '口播脚本', '这款面膜主打补水，用完是即时感受，长期效果还得看坚持，价格以直播间公示为准。', 2, 276785716747544772, '未提交', NULL, '2026-11-28 10:44:00', '2026-11-28 15:35:00', 0, 2026112900000010005);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (103, '话术', '蓝牙耳机续航标称 24 小时，通勤够用，参数在详情页，咱不吹参数。', 3, 62442177111875801, '未提交', NULL, '2026-11-16 10:29:00', '2026-11-16 15:30:00', 0, 2026112900000010006);
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (101, '文案', '婴儿纸巾是纯水配方，手口都能擦，家人们按宝宝情况选用就行。', 2, 133240449332789899, '审查中', '自检通过：未命中违禁/绝对化用语', '2026-11-21 10:06:00', '2026-11-21 15:31:00', 0, 2026112900000010007);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010007, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 26, '未启用', '2026-11-21 11:05:00', '2026-11-21 16:25:00', 0, 2026112900000020023);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020023, 'AC自动机', '违禁词全量匹配', '命中 0 项', 153, '2026-11-21 11:12:00', 2026112900000030111);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020023, '变体还原', '谐音形近归一', '无变体', 201, '2026-11-21 11:12:00', 2026112900000030112);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020023, 'SimHash', '库内相似度比对', '相似度 41%', 152, '2026-11-21 11:12:00', 2026112900000030113);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020023, 'BM25', '适用条款检索', '命中法条 2 条', 137, '2026-11-21 11:12:00', 2026112900000030114);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020023, '加权评分', '风险加权定级', '定级 低', 222, '2026-11-21 11:12:00', 2026112900000030115);

-- ---- t_violation ----
INSERT INTO `t_violation` (`task_id`, `snippet`, `type`, `severity`, `human_result`, `human_note`, `reviewed_at`, `clause_id`, `simhash`, `created_at`, `updated_at`, `deleted`, `violation_id`) VALUES (2026112900000020023, '比专柜便宜一半', '误导对比', '中', '待确认', NULL, NULL, 10, 8550629301660258, '2026-11-21 11:13:00', '2026-11-21 11:13:00', 0, 2026112900000040001);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (7, '文案', '冲锋衣防风防泼水，不是防水到能下水，户外强度不同的朋友注意区分。', 1, 151724294160849346, '审查中', NULL, '2026-11-25 10:33:00', '2026-11-25 15:29:00', 0, 2026112900000010008);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010008, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 30, '未启用', '2026-11-25 11:05:00', '2026-11-25 16:25:00', 0, 2026112900000020024);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020024, 'AC自动机', '违禁词全量匹配', '命中 0 项', 184, '2026-11-25 11:12:00', 2026112900000030116);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020024, '变体还原', '谐音形近归一', '无变体', 148, '2026-11-25 11:12:00', 2026112900000030117);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020024, 'SimHash', '库内相似度比对', '相似度 64%', 172, '2026-11-25 11:12:00', 2026112900000030118);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020024, 'BM25', '适用条款检索', '命中法条 3 条', 113, '2026-11-25 11:12:00', 2026112900000030119);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020024, '加权评分', '风险加权定级', '定级 低', 160, '2026-11-25 11:12:00', 2026112900000030120);

-- ---- t_violation ----
INSERT INTO `t_violation` (`task_id`, `snippet`, `type`, `severity`, `human_result`, `human_note`, `reviewed_at`, `clause_id`, `simhash`, `created_at`, `updated_at`, `deleted`, `violation_id`) VALUES (2026112900000020024, '全网最低', '绝对化用语', '高', '待确认', NULL, NULL, 13, 315986822622719491, '2026-11-25 11:13:00', '2026-11-25 11:13:00', 0, 2026112900000040002);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (16, '口播脚本', '这款鸡胸肉低温熟制，开袋即食，减脂期当作蛋白质来源，不是吃了就瘦。', 3, 247562211502884981, '审查中', NULL, '2026-11-17 10:23:00', '2026-11-17 15:15:00', 0, 2026112900000010009);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010009, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 7, '未启用', '2026-11-17 11:05:00', '2026-11-17 16:25:00', 0, 2026112900000020025);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020025, 'AC自动机', '违禁词全量匹配', '命中 0 项', 166, '2026-11-17 11:12:00', 2026112900000030121);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020025, '变体还原', '谐音形近归一', '无变体', 109, '2026-11-17 11:12:00', 2026112900000030122);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020025, 'SimHash', '库内相似度比对', '相似度 37%', 99, '2026-11-17 11:12:00', 2026112900000030123);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020025, 'BM25', '适用条款检索', '命中法条 5 条', 143, '2026-11-17 11:12:00', 2026112900000030124);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020025, '加权评分', '风险加权定级', '定级 低', 203, '2026-11-17 11:12:00', 2026112900000030125);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (110, '话术', '针织开衫含羊毛，贴身穿建议加件打底，洗护方式看洗涤标。', 3, 351002294546123075, '审查中', '自检通过：未命中违禁/绝对化用语', '2026-11-18 10:02:00', '2026-11-18 15:24:00', 0, 2026112900000010010);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010010, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 22, '未启用', '2026-11-18 11:05:00', '2026-11-18 16:25:00', 0, 2026112900000020026);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020026, 'AC自动机', '违禁词全量匹配', '命中 0 项', 102, '2026-11-18 11:12:00', 2026112900000030126);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020026, '变体还原', '谐音形近归一', '无变体', 146, '2026-11-18 11:12:00', 2026112900000030127);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020026, 'SimHash', '库内相似度比对', '相似度 64%', 91, '2026-11-18 11:12:00', 2026112900000030128);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020026, 'BM25', '适用条款检索', '命中法条 4 条', 175, '2026-11-18 11:12:00', 2026112900000030129);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020026, '加权评分', '风险加权定级', '定级 低', 177, '2026-11-18 11:12:00', 2026112900000030130);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (104, '口播脚本', '乳胶枕支撑颈部，睡感因人而异，以个人真实体验为准。', 3, 254379838831933565, '待复核', '自检通过：未命中违禁/绝对化用语', '2026-11-20 10:10:00', '2026-11-20 15:34:00', 0, 2026112900000010011);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010011, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 18, '未启用', '2026-11-20 11:05:00', '2026-11-20 16:25:00', 0, 2026112900000020027);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020027, 'AC自动机', '违禁词全量匹配', '命中 0 项', 167, '2026-11-20 11:12:00', 2026112900000030131);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020027, '变体还原', '谐音形近归一', '无变体', 138, '2026-11-20 11:12:00', 2026112900000030132);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020027, 'SimHash', '库内相似度比对', '相似度 51%', 40, '2026-11-20 11:12:00', 2026112900000030133);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020027, 'BM25', '适用条款检索', '命中法条 3 条', 71, '2026-11-20 11:12:00', 2026112900000030134);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020027, '加权评分', '风险加权定级', '定级 低', 132, '2026-11-20 11:12:00', 2026112900000030135);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (102, '口播脚本', '徒步鞋抓地力不错，山路湿滑还是要自己留意，安全第一。', 2, 162776589132816460, '待复核', NULL, '2026-11-28 10:03:00', '2026-11-28 15:06:00', 0, 2026112900000010012);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010012, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 17, '未启用', '2026-11-28 11:05:00', '2026-11-28 16:25:00', 0, 2026112900000020028);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020028, 'AC自动机', '违禁词全量匹配', '命中 0 项', 73, '2026-11-28 11:12:00', 2026112900000030136);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020028, '变体还原', '谐音形近归一', '无变体', 58, '2026-11-28 11:12:00', 2026112900000030137);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020028, 'SimHash', '库内相似度比对', '相似度 48%', 5, '2026-11-28 11:12:00', 2026112900000030138);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020028, 'BM25', '适用条款检索', '命中法条 4 条', 118, '2026-11-28 11:12:00', 2026112900000030139);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020028, '加权评分', '风险加权定级', '定级 低', 139, '2026-11-28 11:12:00', 2026112900000030140);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (105, '文案', '破壁机静音做早餐饮品，刀头可拆洗，噪音分贝以检测报告为准。', 3, 399395348486324413, '待复核', NULL, '2026-11-28 10:33:00', '2026-11-28 15:14:00', 0, 2026112900000010013);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010013, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 9, '未启用', '2026-11-28 11:05:00', '2026-11-28 16:25:00', 0, 2026112900000020029);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020029, 'AC自动机', '违禁词全量匹配', '命中 0 项', 153, '2026-11-28 11:12:00', 2026112900000030141);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020029, '变体还原', '谐音形近归一', '无变体', 30, '2026-11-28 11:12:00', 2026112900000030142);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020029, 'SimHash', '库内相似度比对', '相似度 68%', 150, '2026-11-28 11:12:00', 2026112900000030143);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020029, 'BM25', '适用条款检索', '命中法条 5 条', 42, '2026-11-28 11:12:00', 2026112900000030144);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020029, '加权评分', '风险加权定级', '定级 低', 88, '2026-11-28 11:12:00', 2026112900000030145);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (14, '口播脚本', '每日坚果一小袋 25 克，控制量很方便，对坚果过敏的家人别拍。', 2, 222393541380881986, '待复核', '自检通过：未命中违禁/绝对化用语', '2026-11-25 10:11:00', '2026-11-25 15:24:00', 0, 2026112900000010014);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010014, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 18, '未启用', '2026-11-25 11:05:00', '2026-11-25 16:25:00', 0, 2026112900000020030);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020030, 'AC自动机', '违禁词全量匹配', '命中 0 项', 19, '2026-11-25 11:12:00', 2026112900000030146);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020030, '变体还原', '谐音形近归一', '无变体', 171, '2026-11-25 11:12:00', 2026112900000030147);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020030, 'SimHash', '库内相似度比对', '相似度 64%', 154, '2026-11-25 11:12:00', 2026112900000030148);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020030, 'BM25', '适用条款检索', '命中法条 2 条', 39, '2026-11-25 11:12:00', 2026112900000030149);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020030, '加权评分', '风险加权定级', '定级 低', 30, '2026-11-25 11:12:00', 2026112900000030150);

-- ---- t_violation ----
INSERT INTO `t_violation` (`task_id`, `snippet`, `type`, `severity`, `human_result`, `human_note`, `reviewed_at`, `clause_id`, `simhash`, `created_at`, `updated_at`, `deleted`, `violation_id`) VALUES (2026112900000020030, '全网最低', '绝对化用语', '高', '待确认', NULL, NULL, 13, 207150792183150906, '2026-11-25 11:13:00', '2026-11-25 11:13:00', 0, 2026112900000040003);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (4, '文案', '冻干草莓是配料表只有草莓这一种，甜度是水果本身的，没额外加糖。', 1, 122531789474467286, '待复核', NULL, '2026-11-21 10:03:00', '2026-11-21 15:22:00', 0, 2026112900000010015);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010015, '待复核', NULL, NULL, NULL, NULL, NULL, NULL, 22, '未启用', '2026-11-21 11:05:00', '2026-11-21 16:25:00', 0, 2026112900000020031);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020031, 'AC自动机', '违禁词全量匹配', '命中 0 项', 156, '2026-11-21 11:12:00', 2026112900000030151);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020031, '变体还原', '谐音形近归一', '无变体', 219, '2026-11-21 11:12:00', 2026112900000030152);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020031, 'SimHash', '库内相似度比对', '相似度 63%', 197, '2026-11-21 11:12:00', 2026112900000030153);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020031, 'BM25', '适用条款检索', '命中法条 3 条', 33, '2026-11-21 11:12:00', 2026112900000030154);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020031, '加权评分', '风险加权定级', '定级 低', 15, '2026-11-21 11:12:00', 2026112900000030155);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (110, '口播脚本', '氨基酸洁面洗完不紧绷，干皮冬天用建议后续叠一层保湿。', 1, 199654146663162732, '已归档', '自检通过：未命中违禁/绝对化用语', '2026-11-19 10:20:00', '2026-11-19 15:29:00', 0, 2026112900000010016);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010016, '已归档', 7, '合规复核员', '2026-11-19 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-19 16:20:00', 25, '未启用', '2026-11-19 11:05:00', '2026-11-19 16:25:00', 0, 2026112900000020032);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020032, 'AC自动机', '违禁词全量匹配', '命中 0 项', 129, '2026-11-19 11:12:00', 2026112900000030156);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020032, '变体还原', '谐音形近归一', '无变体', 143, '2026-11-19 11:12:00', 2026112900000030157);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020032, 'SimHash', '库内相似度比对', '相似度 39%', 171, '2026-11-19 11:12:00', 2026112900000030158);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020032, 'BM25', '适用条款检索', '命中法条 2 条', 208, '2026-11-19 11:12:00', 2026112900000030159);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020032, '加权评分', '风险加权定级', '定级 低', 127, '2026-11-19 11:12:00', 2026112900000030160);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (1, '口播脚本', '面霜含视黄醇，孕哺期和敏感期先咨询医生，晚上用记得防晒。', 1, 78300571527429778, '已归档', NULL, '2026-11-25 10:46:00', '2026-11-25 15:32:00', 0, 2026112900000010017);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010017, '已归档', 7, '合规复核员', '2026-11-25 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-25 16:20:00', 30, '未启用', '2026-11-25 11:05:00', '2026-11-25 16:25:00', 0, 2026112900000020033);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020033, 'AC自动机', '违禁词全量匹配', '命中 0 项', 216, '2026-11-25 11:12:00', 2026112900000030161);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020033, '变体还原', '谐音形近归一', '无变体', 123, '2026-11-25 11:12:00', 2026112900000030162);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020033, 'SimHash', '库内相似度比对', '相似度 62%', 120, '2026-11-25 11:12:00', 2026112900000030163);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020033, 'BM25', '适用条款检索', '命中法条 2 条', 156, '2026-11-25 11:12:00', 2026112900000030164);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020033, '加权评分', '风险加权定级', '定级 低', 11, '2026-11-25 11:12:00', 2026112900000030165);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (12, '口播脚本', '机械键盘是 87 键布局，桌面小的可以选，轴体手感因人而异。', 3, 240897234564777059, '已归档', NULL, '2026-11-27 10:26:00', '2026-11-27 15:28:00', 0, 2026112900000010018);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010018, '已归档', 7, '合规复核员', '2026-11-27 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-27 16:20:00', 9, '未启用', '2026-11-27 11:05:00', '2026-11-27 16:25:00', 0, 2026112900000020034);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020034, 'AC自动机', '违禁词全量匹配', '命中 0 项', 148, '2026-11-27 11:12:00', 2026112900000030166);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020034, '变体还原', '谐音形近归一', '无变体', 169, '2026-11-27 11:12:00', 2026112900000030167);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020034, 'SimHash', '库内相似度比对', '相似度 39%', 114, '2026-11-27 11:12:00', 2026112900000030168);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020034, 'BM25', '适用条款检索', '命中法条 5 条', 146, '2026-11-27 11:12:00', 2026112900000030169);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020034, '加权评分', '风险加权定级', '定级 低', 134, '2026-11-27 11:12:00', 2026112900000030170);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (110, '口播脚本', '恒温睡袋分厚度，室内温度不同选的码数不一样，看温度标。', 3, 168575283160501088, '已归档', NULL, '2026-11-20 10:22:00', '2026-11-20 15:01:00', 0, 2026112900000010019);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010019, '已归档', 7, '合规复核员', '2026-11-20 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-20 16:20:00', 18, '未启用', '2026-11-20 11:05:00', '2026-11-20 16:25:00', 0, 2026112900000020035);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020035, 'AC自动机', '违禁词全量匹配', '命中 0 项', 83, '2026-11-20 11:12:00', 2026112900000030171);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020035, '变体还原', '谐音形近归一', '无变体', 179, '2026-11-20 11:12:00', 2026112900000030172);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020035, 'SimHash', '库内相似度比对', '相似度 66%', 189, '2026-11-20 11:12:00', 2026112900000030173);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020035, 'BM25', '适用条款检索', '命中法条 5 条', 188, '2026-11-20 11:12:00', 2026112900000030174);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020035, '加权评分', '风险加权定级', '定级 低', 165, '2026-11-20 11:12:00', 2026112900000030175);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (102, '文案', '益生菌冻干粉是普通食品，不是药，冲泡水温别超 40 度。', 2, 229932638185848470, '已归档', NULL, '2026-11-23 10:09:00', '2026-11-23 15:38:00', 0, 2026112900000010020);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010020, '已归档', 7, '合规复核员', '2026-11-23 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-23 16:20:00', 16, '未启用', '2026-11-23 11:05:00', '2026-11-23 16:25:00', 0, 2026112900000020036);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020036, 'AC自动机', '违禁词全量匹配', '命中 0 项', 168, '2026-11-23 11:12:00', 2026112900000030176);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020036, '变体还原', '谐音形近归一', '无变体', 22, '2026-11-23 11:12:00', 2026112900000030177);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020036, 'SimHash', '库内相似度比对', '相似度 52%', 157, '2026-11-23 11:12:00', 2026112900000030178);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020036, 'BM25', '适用条款检索', '命中法条 4 条', 135, '2026-11-23 11:12:00', 2026112900000030179);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020036, '加权评分', '风险加权定级', '定级 低', 79, '2026-11-23 11:12:00', 2026112900000030180);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (10, '话术', '颈椎按摩仪是放松用途，不能替代治疗，皮肤破损处别用。', 1, 90732592583193116, '已归档', NULL, '2026-11-22 10:10:00', '2026-11-22 15:10:00', 0, 2026112900000010021);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010021, '已归档', 7, '合规复核员', '2026-11-22 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-22 16:20:00', 11, '未启用', '2026-11-22 11:05:00', '2026-11-22 16:25:00', 0, 2026112900000020037);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020037, 'AC自动机', '违禁词全量匹配', '命中 0 项', 109, '2026-11-22 11:12:00', 2026112900000030181);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020037, '变体还原', '谐音形近归一', '无变体', 111, '2026-11-22 11:12:00', 2026112900000030182);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020037, 'SimHash', '库内相似度比对', '相似度 68%', 152, '2026-11-22 11:12:00', 2026112900000030183);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020037, 'BM25', '适用条款检索', '命中法条 5 条', 49, '2026-11-22 11:12:00', 2026112900000030184);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020037, '加权评分', '风险加权定级', '定级 低', 45, '2026-11-22 11:12:00', 2026112900000030185);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (13, '口播脚本', '低糖饼干只是比传统配方减了糖，不是无糖，热量还是要看营养表。', 3, 384790645187741484, '已归档', NULL, '2026-11-17 10:03:00', '2026-11-17 15:34:00', 0, 2026112900000010022);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010022, '已归档', 7, '合规复核员', '2026-11-17 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-17 16:20:00', 18, '未启用', '2026-11-17 11:05:00', '2026-11-17 16:25:00', 0, 2026112900000020038);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020038, 'AC自动机', '违禁词全量匹配', '命中 0 项', 39, '2026-11-17 11:12:00', 2026112900000030186);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020038, '变体还原', '谐音形近归一', '无变体', 10, '2026-11-17 11:12:00', 2026112900000030187);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020038, 'SimHash', '库内相似度比对', '相似度 69%', 194, '2026-11-17 11:12:00', 2026112900000030188);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020038, 'BM25', '适用条款检索', '命中法条 2 条', 194, '2026-11-17 11:12:00', 2026112900000030189);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020038, '加权评分', '风险加权定级', '定级 低', 16, '2026-11-17 11:12:00', 2026112900000030190);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (3, '文案', '全麦欧包常温放两天，冷冻可以存更久，切片复烤口感更好。', 3, 274871653568340620, '已归档', '自检通过：未命中违禁/绝对化用语', '2026-11-23 10:09:00', '2026-11-23 15:19:00', 0, 2026112900000010023);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010023, '已归档', 7, '合规复核员', '2026-11-23 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-23 16:20:00', 13, '未启用', '2026-11-23 11:05:00', '2026-11-23 16:25:00', 0, 2026112900000020039);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020039, 'AC自动机', '违禁词全量匹配', '命中 0 项', 99, '2026-11-23 11:12:00', 2026112900000030191);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020039, '变体还原', '谐音形近归一', '无变体', 160, '2026-11-23 11:12:00', 2026112900000030192);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020039, 'SimHash', '库内相似度比对', '相似度 66%', 107, '2026-11-23 11:12:00', 2026112900000030193);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020039, 'BM25', '适用条款检索', '命中法条 3 条', 171, '2026-11-23 11:12:00', 2026112900000030194);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020039, '加权评分', '风险加权定级', '定级 低', 71, '2026-11-23 11:12:00', 2026112900000030195);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (108, '口播脚本', '直筒裤腰头是松紧加抽绳，模特身材仅供参考，看平铺尺寸更准。', 1, 151158115480873964, '已归档', NULL, '2026-11-28 10:43:00', '2026-11-28 15:33:00', 0, 2026112900000010024);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010024, '已归档', 7, '合规复核员', '2026-11-28 11:10:00', '通过', '口径合规，按建议措辞归档', '2026-11-28 16:20:00', 8, '未启用', '2026-11-28 11:05:00', '2026-11-28 16:25:00', 0, 2026112900000020040);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020040, 'AC自动机', '违禁词全量匹配', '命中 0 项', 181, '2026-11-28 11:12:00', 2026112900000030196);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020040, '变体还原', '谐音形近归一', '无变体', 179, '2026-11-28 11:12:00', 2026112900000030197);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020040, 'SimHash', '库内相似度比对', '相似度 61%', 73, '2026-11-28 11:12:00', 2026112900000030198);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020040, 'BM25', '适用条款检索', '命中法条 2 条', 113, '2026-11-28 11:12:00', 2026112900000030199);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020040, '加权评分', '风险加权定级', '定级 低', 128, '2026-11-28 11:12:00', 2026112900000030200);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (7, '文案', '家人们这款素颜霜遮瑕又养肤，敏感肌闭眼入，效果最快最明显。', 1, 264960524004476812, '已驳回', '自检提示：命中「效果最快」，建议修改后再送审', '2026-11-23 10:50:00', '2026-11-23 15:23:00', 0, 2026112900000010025);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010025, '已驳回', 7, '合规复核员', '2026-11-23 11:10:00', '驳回', '命中绝对化/功效表述，退回改写', '2026-11-23 16:20:00', 37, '未启用', '2026-11-23 11:05:00', '2026-11-23 16:25:00', 0, 2026112900000020041);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020041, 'AC自动机', '违禁词全量匹配', '命中 1 项', 36, '2026-11-23 11:12:00', 2026112900000030201);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020041, '变体还原', '谐音形近归一', '还原 2 处', 91, '2026-11-23 11:12:00', 2026112900000030202);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020041, 'SimHash', '库内相似度比对', '相似度 59%', 190, '2026-11-23 11:12:00', 2026112900000030203);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020041, 'BM25', '适用条款检索', '命中法条 4 条', 26, '2026-11-23 11:12:00', 2026112900000030204);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020041, '加权评分', '风险加权定级', '定级 中', 88, '2026-11-23 11:12:00', 2026112900000030205);

-- ---- t_violation ----
INSERT INTO `t_violation` (`task_id`, `snippet`, `type`, `severity`, `human_result`, `human_note`, `reviewed_at`, `clause_id`, `simhash`, `created_at`, `updated_at`, `deleted`, `violation_id`) VALUES (2026112900000020041, '效果最快', '绝对化用语', '高', '确认', '复核确认为违规表述', '2026-11-23 16:20:00', 13, 203515438169647917, '2026-11-23 11:13:00', '2026-11-23 16:20:00', 0, 2026112900000040004);

-- ---- t_rectify ----
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES (2026112900000040004, 7, '2026-12-06', NULL, '整改中', '2026-11-23 17:00:00', '2026-11-23 17:00:00', 0, 2026112900000050010);

-- ---- t_material ----
INSERT INTO `t_material` (`owner_id`, `type`, `content`, `version`, `simhash`, `review_status`, `self_check_result`, `created_at`, `updated_at`, `deleted`, `material_id`) VALUES (108, '口播脚本', '这个价格全网最低，比专柜便宜一半，今天不买就没了。', 1, 372356857647386733, '已驳回', '自检提示：命中「全网最低」，建议修改后再送审', '2026-11-17 10:28:00', '2026-11-17 15:03:00', 0, 2026112900000010026);

-- ---- t_review_task ----
INSERT INTO `t_review_task` (`material_id`, `status`, `assignee_id`, `assignee_name`, `claimed_at`, `conclusion`, `review_comment`, `reviewed_at`, `risk_score`, `ai_assist_status`, `created_at`, `updated_at`, `deleted`, `task_id`) VALUES (2026112900000010026, '已驳回', 7, '合规复核员', '2026-11-17 11:10:00', '驳回', '命中绝对化/功效表述，退回改写', '2026-11-17 16:20:00', 44, '未启用', '2026-11-17 11:05:00', '2026-11-17 16:25:00', 0, 2026112900000020042);

-- ---- t_review_trace ----
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020042, 'AC自动机', '违禁词全量匹配', '命中 1 项', 112, '2026-11-17 11:12:00', 2026112900000030206);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020042, '变体还原', '谐音形近归一', '还原 2 处', 55, '2026-11-17 11:12:00', 2026112900000030207);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020042, 'SimHash', '库内相似度比对', '相似度 38%', 111, '2026-11-17 11:12:00', 2026112900000030208);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020042, 'BM25', '适用条款检索', '命中法条 3 条', 194, '2026-11-17 11:12:00', 2026112900000030209);
INSERT INTO `t_review_trace` (`task_id`, `step`, `input_digest`, `output_digest`, `elapsed_ms`, `created_at`, `trace_id`) VALUES (2026112900000020042, '加权评分', '风险加权定级', '定级 中', 45, '2026-11-17 11:12:00', 2026112900000030210);

-- ---- t_violation ----
INSERT INTO `t_violation` (`task_id`, `snippet`, `type`, `severity`, `human_result`, `human_note`, `reviewed_at`, `clause_id`, `simhash`, `created_at`, `updated_at`, `deleted`, `violation_id`) VALUES (2026112900000020042, '全网最低', '绝对化用语', '高', '确认', '复核确认为违规表述', '2026-11-17 16:20:00', 13, 108466452691888007, '2026-11-17 11:13:00', '2026-11-17 16:20:00', 0, 2026112900000040005);

-- ---- t_rectify ----
INSERT INTO `t_rectify` (`violation_id`, `owner_id`, `deadline`, `done_at`, `status`, `created_at`, `updated_at`, `deleted`, `rectify_id`) VALUES (2026112900000040005, 108, '2026-12-04', NULL, '整改中', '2026-11-17 17:00:00', '2026-11-17 17:00:00', 0, 2026112900000050011);

-- ---- t_recheck_mark ----
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122619609886588931', '2122619609987252227', '确认', 7, 1, '2026-11-28 18:05:00', 2026112900000280001);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122701000000000020', '2122702000000000009', '推翻', 7, 0, '2026-11-19 18:31:00', 2026112900000280002);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122701000000000018', '2123609041582256131', '改判', 7, 0, '2026-11-15 17:51:00', 2026112900000280003);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122257509775413251', '2122269408550293506', '确认', 7, 0, '2026-11-24 10:23:00', 2026112900000280004);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122575059637882882', '2122579959293673474', '推翻', 7, 0, '2026-11-29 11:14:00', 2026112900000280005);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122501183465668610', '2122501183658606595', '改判', 7, 1, '2026-11-23 16:35:00', 2026112900000280006);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122701000000000033', '2122702000000000011', '确认', 7, 0, '2026-11-19 15:55:00', 2026112900000280007);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122512032724959233', '2122512033186332674', '推翻', 7, 0, '2026-11-20 13:46:00', 2026112900000280008);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('103', '2122264273245802497', '改判', 7, 0, '2026-11-20 15:20:00', 2026112900000280009);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122268190394388481', '2122268303661568002', '确认', 7, 0, '2026-11-16 12:04:00', 2026112900000280010);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122612346950090754', '2125428045980459009', '推翻', 7, 1, '2026-11-29 17:19:00', 2026112900000280011);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122264164370059266', '2122264166530125825', '改判', 7, 0, '2026-11-24 13:12:00', 2026112900000280012);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122497031347982337', '2122497031427674113', '确认', 7, 0, '2026-11-27 11:12:00', 2026112900000280013);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122508631744303106', '2122509112478650370', '推翻', 7, 0, '2026-11-21 18:21:00', 2026112900000280014);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122575276433068033', '2124014282731528193', '改判', 7, 0, '2026-11-20 16:29:00', 2026112900000280015);
INSERT INTO `t_recheck_mark` (`task_id`, `violation_id`, `verdict`, `marker_id`, `in_eval_set`, `created_at`, `mark_id`) VALUES ('2122628728009887746', '2122628728286711811', '确认', 7, 1, '2026-11-29 15:33:00', 2026112900000280016);

-- ---- t_law_clause ----
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('中华人民共和国广告法', '第十九条', '互联网信息服务提供者不得以介绍健康、养生知识等形式变相发布医疗、药品、医疗器械、保健食品、婴幼儿配方乳粉广告。', '广告', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240001);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('中华人民共和国广告法', '第五十七条', '违反本法第十九条、第二十五条规定的，由市场监督管理部门责令停止发布广告并处罚款；情节严重的，吊销营业执照。', '广告', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240002);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('中华人民共和国反不正当竞争法', '第二十条', '经营者对其商品作虚假或者引人误解的商业宣传的，由监督检查部门责令停止违法行为，处以罚款；情节严重的加重处罚。', '竞争', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240003);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('中华人民共和国消费者权益保护法', '第四十五条', '消费者因经营者利用虚假广告或者其他虚假宣传方式提供商品或服务受损的，可以向经营者要求赔偿。', '消费者', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240004);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('食品标识监督管理办法', '第三十二条', '食品标识不得标注涉及疾病预防、治疗功能的内容，不得使用“特效”“根治”等误导性表述。', '食品', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240005);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('化妆品监督管理条例', '第三十五条', '化妆品广告不得宣称医疗作用，不得使用易使消费者产生医疗器械联想的表述。', '美妆', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240006);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('网络直播营销管理办法（试行）', '第十九条', '直播间运营者、直播营销人员不得以虚构或篡改交易信息、评价信息等方式误导用户、欺骗消费者。', '直播', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240007);
INSERT INTO `t_law_clause` (`law_name`, `article_no`, `full_text`, `category`, `created_at`, `updated_at`, `deleted`, `clause_id`) VALUES ('中华人民共和国电子商务法', '第十七条', '电子商务经营者不得以虚构交易、编造用户评价等方式进行虚假或者引人误解的商业宣传。', '电商', '2026-10-30 10:00:00', '2026-10-30 10:00:00', 0, 2026112900000240008);

-- ---- t_law_case ----
INSERT INTO `t_law_case` (`clause_id`, `authority`, `penalty_doc_no`, `summary`, `publish_date`, `created_at`, `updated_at`, `deleted`, `case_id`) VALUES (2026112900000240001, '市市场监督管理局', '市监广罚〔2026〕0388号', '某主播带货面霜时宣称“七天见效、无效退款”，构成虚假宣传，罚款 6.8 万元并责令改正。', '2026-11-04', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000250001);
INSERT INTO `t_law_case` (`clause_id`, `authority`, `penalty_doc_no`, `summary`, `publish_date`, `created_at`, `updated_at`, `deleted`, `case_id`) VALUES (2026112900000240005, '市市场监督管理局', '市监广罚〔2026〕0411号', '食品直播间以养生科普形式变相宣称益生菌可治疗便秘，罚款 9.5 万元。', '2026-09-29', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000250002);
INSERT INTO `t_law_case` (`clause_id`, `authority`, `penalty_doc_no`, `summary`, `publish_date`, `created_at`, `updated_at`, `deleted`, `case_id`) VALUES (2026112900000240006, '省药品监督管理局', '药监妆罚〔2026〕0455号', '代播化妆品宣称“修复屏障、治疗痤疮”，属宣称医疗作用，罚款 15 万元。', '2026-09-27', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000250003);
INSERT INTO `t_law_case` (`clause_id`, `authority`, `penalty_doc_no`, `summary`, `publish_date`, `created_at`, `updated_at`, `deleted`, `case_id`) VALUES (2026112900000240008, '区市场监督管理局', '市监电罚〔2026〕0502号', '直播间刷单虚构成交量误导消费者，依据电子商务法处以罚款并公示。', '2026-09-30', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000250004);
INSERT INTO `t_law_case` (`clause_id`, `authority`, `penalty_doc_no`, `summary`, `publish_date`, `created_at`, `updated_at`, `deleted`, `case_id`) VALUES (2026112900000240004, '区市场监督管理局', '市监价罚〔2026〕0539号', '所谓“原价”无成交记录，构成价格欺诈，责令退还差价并罚款 4.2 万元。', '2026-11-12', '2026-11-14 10:00:00', '2026-11-14 10:00:00', 0, 2026112900000250005);

-- ---- t_variant_map ----
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('蕞低', '最低', '形近', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260001);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('第一明', '第一名', '形近', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260002);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('医辽', '医疗', '谐音', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260003);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('保键', '保健', '谐音', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260004);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('立杆见影', '立竿见影', '形近', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260005);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('无副做用', '无副作用', '谐音', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260006);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('瘦身', '瘦身', '谐音', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260007);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('退偿', '退尝', '形近', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260008);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('特效要', '特效药', '谐音', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260009);
INSERT INTO `t_variant_map` (`variant_form`, `standard_form`, `kind`, `created_at`, `updated_at`, `deleted`, `map_id`) VALUES ('屏敝', '屏蔽', '形近', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 0, 2026112900000260010);

-- ---- t_rule ----
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (1, '国家级', '绝对化用语', '高', 8, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270001);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (1, '最便宜', '绝对化用语', '高', 9, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270002);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (1, '第一名', '绝对化用语', '中', 6, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270003);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (2, '无效退款', '虚假承诺', '中', 7, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270004);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (2, '永久质保', '虚假承诺', '中', 6, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270005);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (2, '立竿见影', '虚假承诺', '中', 6, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270006);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (3, '零风险', '虚假承诺', '中', 5, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270007);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (4, '治疗', '医疗功效', '高', 9, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270008);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (4, '特效药', '医疗功效', '高', 9, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270009);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (4, '消炎', '医疗功效', '中', 6, 0, 'draft', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270010);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (5, '燃脂', '健康宣称', '中', 6, 1, 'published', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270011);
INSERT INTO `t_rule` (`pack_id`, `pattern`, `type`, `severity`, `weight`, `enabled`, `pub_status`, `version`, `created_at`, `updated_at`, `deleted`, `rule_id`) VALUES (5, '瘦身', '健康宣称', '低', 3, 0, 'draft', 'v1.0', '2026-11-07 11:00:00', '2026-11-11 11:00:00', 0, 2026112900000270012);

-- ---- t_course ----
INSERT INTO `t_course` (`title`, `type`, `duration_min`, `required`, `pass_score`, `description`, `created_at`, `id`) VALUES ('食品类目宣称红线', '必修', 40, 1, 80, '普通食品、保健食品、特殊膳食的宣称边界与治疗用语禁区', '2026-11-10 10:00:00', 2026112900000230001);
INSERT INTO `t_course` (`title`, `type`, `duration_min`, `required`, `pass_score`, `description`, `created_at`, `id`) VALUES ('价格与促销话术合规', '必修', 35, 1, 80, '原价口径、划线价、限时与库存表述的证据要求', '2026-11-10 10:00:00', 2026112900000230002);
INSERT INTO `t_course` (`title`, `type`, `duration_min`, `required`, `pass_score`, `description`, `created_at`, `id`) VALUES ('母婴类目安全表述', '选修', 45, 0, 60, '婴幼儿用品的安全性表述边界与禁用暗示', '2026-11-10 10:00:00', 2026112900000230003);
INSERT INTO `t_course` (`title`, `type`, `duration_min`, `required`, `pass_score`, `description`, `created_at`, `id`) VALUES ('直播突发状况处置', '选修', 30, 0, 60, '口误、错报价、违规弹窗的当场处置与留痕要求', '2026-11-10 10:00:00', 2026112900000230004);

-- ---- t_studio ----
INSERT INTO `t_studio` (`studio_name`, `type`, `status`, `remark`, `created_at`, `updated_at`, `deleted`, `studio_id`) VALUES ('E厅 · 轻奢间', '直播间', '可用', '美妆/服饰专场，双机位加柔光', '2026-10-15 10:00:00', '2026-10-15 10:00:00', 0, 2026112900000220001);
INSERT INTO `t_studio` (`studio_name`, `type`, `status`, `remark`, `created_at`, `updated_at`, `deleted`, `studio_id`) VALUES ('F厅 · 食品间2', '直播间', '可用', '食品类目，带试吃台与冷藏柜', '2026-10-15 10:00:00', '2026-10-15 10:00:00', 0, 2026112900000220002);
INSERT INTO `t_studio` (`studio_name`, `type`, `status`, `remark`, `created_at`, `updated_at`, `deleted`, `studio_id`) VALUES ('外景基地·江畔', '外景', '可用', '户外直播，需提前报备与用电确认', '2026-10-15 10:00:00', '2026-10-15 10:00:00', 0, 2026112900000220003);

-- ---- t_anchor_training ----
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (104, '食品类目宣称红线', '2026-11-18', '外部讲师·李倩', NULL, NULL, NULL, '进行中', '2026-11-16 10:00:00', '2026-11-18 18:00:00', 0, 2026112900000290001);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (103, '食品类目宣称红线', '2026-11-24', '外部讲师·李倩', NULL, '待排班', NULL, '已报名', '2026-11-22 10:00:00', '2026-11-24 18:00:00', 0, 2026112900000290002);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (12, '直播突发状况处置', '2026-11-23', '合规组·周敏', NULL, NULL, NULL, '进行中', '2026-11-21 10:00:00', '2026-11-23 18:00:00', 0, 2026112900000290003);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (16, '直播话术合规必修课', '2026-11-18', '外部讲师·李倩', NULL, NULL, NULL, '进行中', '2026-11-16 10:00:00', '2026-11-18 18:00:00', 0, 2026112900000290004);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (11, '高转化排品策略', '2026-11-20', '外部讲师·李倩', NULL, '待排班', NULL, '已报名', '2026-11-18 10:00:00', '2026-11-20 18:00:00', 0, 2026112900000290005);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (7, '食品类目宣称红线', '2026-11-26', '合规组·周敏', NULL, NULL, NULL, '进行中', '2026-11-24 10:00:00', '2026-11-26 18:00:00', 0, 2026112900000290006);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (13, '直播话术合规必修课', '2026-11-20', '合规组·周敏', '合格', NULL, 87, '已完成', '2026-11-18 10:00:00', '2026-11-20 18:00:00', 0, 2026112900000290007);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (2, '高转化排品策略', '2026-11-20', '外部讲师·李倩', '合格', NULL, 98, '已完成', '2026-11-18 10:00:00', '2026-11-20 18:00:00', 0, 2026112900000290008);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (106, '价格与促销话术合规', '2026-11-24', '运营组·何俊', NULL, NULL, NULL, '进行中', '2026-11-22 10:00:00', '2026-11-24 18:00:00', 0, 2026112900000290009);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (16, '直播话术合规必修课', '2026-11-21', '合规组·周敏', NULL, '待排班', NULL, '已报名', '2026-11-19 10:00:00', '2026-11-21 18:00:00', 0, 2026112900000290010);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (107, '违禁词速查与改写', '2026-11-23', '外部讲师·李倩', '合格', NULL, 80, '已完成', '2026-11-21 10:00:00', '2026-11-23 18:00:00', 0, 2026112900000290011);
INSERT INTO `t_anchor_training` (`anchor_id`, `theme`, `train_date`, `trainer`, `result`, `remark`, `score`, `status`, `created_at`, `updated_at`, `deleted`, `training_id`) VALUES (109, '高转化排品策略', '2026-11-21', '外部讲师·李倩', '合格', NULL, 89, '已完成', '2026-11-19 10:00:00', '2026-11-21 18:00:00', 0, 2026112900000290012);

-- ---- 既有行修正（预检撤换 / 逾期整改结项 / 续约台账回写合同本体）----
UPDATE t_order_goods SET deleted = 1 WHERE goods_id IN (105,107);
UPDATE t_goods_precheck SET deleted = 1 WHERE goods_id IN (105,107);
UPDATE t_rectify SET status='已完成', done_at=concat(date_format(deadline,'%Y-%m-%d'),' 16:30:00') WHERE rectify_id=101;
UPDATE t_rectify SET status='已完成', done_at=concat(date_format(deadline,'%Y-%m-%d'),' 16:30:00') WHERE rectify_id=102;
UPDATE t_contract SET end_date='2027-02-28', status='履约中' WHERE contract_id=2;
UPDATE t_contract SET end_date='2027-05-31', status='履约中' WHERE contract_id=3;
UPDATE t_contract SET end_date='2027-08-31', status='履约中' WHERE contract_id=5;
UPDATE t_contract SET commission_rate=13.0 WHERE contract_id=10002;
UPDATE t_contract SET end_date='2027-12-15', status='履约中' WHERE contract_id=10005;
UPDATE t_contract SET end_date='2027-12-17', status='履约中' WHERE contract_id=4;
UPDATE t_contract SET end_date='2027-12-31', status='履约中' WHERE contract_id=1;
UPDATE t_contract SET status='已终止' WHERE contract_id=10006;

-- ---- 画像两维按系统内同一口径全量刷新（等价 ProfileDimService.recalc）----
UPDATE t_profile p JOIN v_profile_dims d ON d.anchor_id = p.anchor_id SET p.dim_rectify = d.dim_rectify, p.dim_overturn = d.dim_overturn, p.updated_at = now();

-- manifest: t_review_task=42, t_review_trace=210, t_rectify=11, t_client=3, t_product=10, t_order=10, t_order_goods=29, t_goods_precheck=5, t_schedule=15, t_session=11, t_live_metric=132, t_schedule_material=20, t_settlement=8, t_selection_plan=44, t_contract=6, t_contract_renewal=8, t_anchor_cert=8, t_alert_triage=11, t_notice=14, t_material=26, t_violation=5, t_recheck_mark=16, t_law_clause=8, t_law_case=5, t_variant_map=10, t_rule=12, t_course=4, t_studio=3, t_anchor_training=12
-- manifest: 既有行修正 12 条

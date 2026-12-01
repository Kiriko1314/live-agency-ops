-- R 数据扩容（gen_stageR_seed.py 生成，seed=2026）
SET NAMES utf8mb4;

DELETE FROM t_anchor WHERE anchor_id BETWEEN 101 AND 110;
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (101,'小北',2,'13801170011','抖音','3C数码','银牌','已签约',74,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (102,'芒果',2,'13801170012','快手','食品零食','铜牌','已签约',69,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (103,'阿澄',2,'13801170013','淘宝','服饰穿搭','金牌','已签约',88,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (104,'叶子',2,'13801170014','视频号','家居','银牌','已签约',81,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (105,'大麦',1,'13801170015','抖音','运动户外','银牌','已签约',76,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (106,'阿岚',2,'13801170016','小红书','美妆护肤','铜牌','已签约',72,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (107,'栗子',2,'13801170017','抖音','母婴亲子','普通','已签约',85,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (108,'可可',2,'13801170018','快手','零食','铜牌','已签约',66,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (109,'阿真',1,'13801170019','B站','数码','银牌','已签约',79,NOW(),NOW(),0);
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES (110,'壹壹',2,'13801170020','抖音','服饰','普通','已解约',58,NOW(),NOW(),0);
DELETE FROM t_profile WHERE anchor_id BETWEEN 101 AND 110 OR anchor_id=2119722103586426882;
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (101,74,62,78,76,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (102,69,58,72,70,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (103,88,82,90,88,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (104,81,74,84,82,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (105,76,68,80,78,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (106,72,60,75,73,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (107,85,86,84,86,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (108,66,55,70,68,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (109,79,70,82,80,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (110,58,48,60,58,NOW());
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES (2119722103586426882,100,100,100,100,NOW());
DELETE FROM t_anchor_cert WHERE cert_id BETWEEN 10001 AND 10020;
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10001,101,'身份证','410***********011','2023-11-20','2033-11-20',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10002,101,'行业资质','ZY-3C-10241','2025-05-10','2026-12-05',1,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10003,102,'身份证','410***********012','2022-03-15','2032-03-15',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10004,102,'行业资质','ZY-FD-20118','2024-08-01','2027-08-01',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10005,103,'身份证','330***********013','2021-09-02','2031-09-02',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10006,103,'平台认证','PT-TB-88213','2025-01-08','2027-01-08',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10007,104,'身份证','440***********014','2020-12-01','2030-12-01',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10008,104,'行业资质','ZY-JJ-33027','2025-06-12','2026-11-28',1,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10009,105,'身份证','320***********015','2022-07-19','2032-07-19',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10010,105,'平台认证','PT-DY-51209','2024-10-05','2027-10-05',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10011,106,'身份证','510***********016','2023-02-14','2033-02-14',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10012,106,'行业资质','ZY-MZ-40911','2025-03-22','2028-03-22',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10013,107,'身份证','350***********017','2021-11-30','2031-11-30',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10014,107,'行业资质','ZY-MY-60715','2024-12-16','2026-12-20',1,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10015,108,'身份证','370***********018','2022-06-08','2032-06-08',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10016,108,'平台认证','PT-KS-73442','2025-02-27','2028-02-27',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10017,109,'身份证','420***********019','2020-04-21','2030-04-21',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10018,109,'行业资质','ZY-SM-28730','2025-09-09','2027-09-09',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10019,110,'身份证','610***********020','2019-08-13','2029-08-13',0,NOW(),NOW(),0);
INSERT INTO t_anchor_cert (cert_id,anchor_id,cert_type,cert_no,issue_date,expire_date,remind_flag,created_at,updated_at,deleted) VALUES (10020,110,'行业资质','ZY-FS-90381','2024-04-02','2026-12-01',1,NOW(),NOW(),0);
DELETE FROM t_contract WHERE contract_id BETWEEN 10001 AND 10010;
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10001,101,'HT-2026-101','2026-01-01','2027-12-31',15,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10002,102,'HT-2026-102','2025-12-01','2026-11-30',10,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10003,103,'HT-2026-103','2026-02-01','2028-01-31',20,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10004,104,'HT-2026-104','2026-03-15','2027-03-14',15,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10005,105,'HT-2026-105','2025-10-01','2026-12-15',15,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10006,106,'HT-2026-106','2026-01-10','2026-12-31',10,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10007,107,'HT-2026-107','2026-05-01','2027-04-30',8,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10008,108,'HT-2026-108','2025-11-20','2026-11-19',10,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10009,109,'HT-2026-109','2026-04-01','2027-03-31',15,'履约中',NOW(),NOW(),0);
INSERT INTO t_contract (contract_id,anchor_id,contract_no,start_date,end_date,commission_rate,status,created_at,updated_at,deleted) VALUES (10010,110,'HT-2026-110','2025-06-01','2026-06-01',8,'已终止',NOW(),NOW(),0);
DELETE FROM t_anchor_training WHERE training_id BETWEEN 1001 AND 1100;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1001,101,title,'2026-10-24','外部讲师·李倩','合格',1,92,'已完成',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1002,101,title,'2026-10-26','合规组·周敏',NULL,2,NULL,'进行中',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1003,101,title,'2026-08-29','运营组·何俊','合格',6,97,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1004,101,title,'2026-09-13','外部讲师·李倩','合格',3,95,'已完成',NOW(),0 FROM t_course WHERE id=3;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1005,102,title,'2026-10-29','合规组·周敏','补考',1,79,'已完成',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1006,102,title,'2026-09-12','运营组·何俊','合格',2,97,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1007,102,title,'2026-09-07','外部讲师·李倩','合格',6,79,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1008,102,title,'2026-09-19','合规组·周敏','合格',7,88,'已完成',NOW(),0 FROM t_course WHERE id=7;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1009,103,title,'2026-09-21','运营组·何俊',NULL,1,NULL,'已报名',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1010,103,title,'2026-09-04','外部讲师·李倩','合格',2,99,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1011,103,title,'2026-09-26','合规组·周敏','合格',6,84,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1012,103,title,'2026-10-03','运营组·何俊','合格',5,97,'已完成',NOW(),0 FROM t_course WHERE id=5;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1013,104,title,'2026-09-30','外部讲师·李倩','合格',1,98,'已完成',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1014,104,title,'2026-09-22','合规组·周敏','合格',2,89,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1015,104,title,'2026-10-28','运营组·何俊','合格',6,97,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1016,104,title,'2026-10-25','外部讲师·李倩','合格',3,94,'已完成',NOW(),0 FROM t_course WHERE id=3;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1017,105,title,'2026-09-07','合规组·周敏','合格',1,92,'已完成',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1018,105,title,'2026-10-06','运营组·何俊',NULL,2,NULL,'进行中',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1019,105,title,'2026-08-28','外部讲师·李倩',NULL,6,NULL,'已报名',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1020,105,title,'2026-09-08','合规组·周敏','补考',5,57,'已完成',NOW(),0 FROM t_course WHERE id=5;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1021,106,title,'2026-10-11','运营组·何俊',NULL,1,NULL,'进行中',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1022,106,title,'2026-11-02','外部讲师·李倩',NULL,2,NULL,'已报名',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1023,106,title,'2026-09-03','合规组·周敏',NULL,6,NULL,'进行中',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1024,106,title,'2026-10-26','运营组·何俊','合格',8,93,'已完成',NOW(),0 FROM t_course WHERE id=8;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1025,107,title,'2026-09-09','外部讲师·李倩','合格',1,83,'已完成',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1026,107,title,'2026-10-24','合规组·周敏','合格',2,90,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1027,107,title,'2026-09-09','运营组·何俊','合格',6,82,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1028,107,title,'2026-08-29','外部讲师·李倩','合格',5,75,'已完成',NOW(),0 FROM t_course WHERE id=5;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1029,108,title,'2026-08-30','合规组·周敏',NULL,1,NULL,'进行中',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1030,108,title,'2026-09-05','运营组·何俊','合格',2,88,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1031,108,title,'2026-09-14','外部讲师·李倩','合格',6,83,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1032,108,title,'2026-11-07','合规组·周敏','合格',7,95,'已完成',NOW(),0 FROM t_course WHERE id=7;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1033,109,title,'2026-09-03','运营组·何俊',NULL,1,NULL,'已报名',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1034,109,title,'2026-09-23','外部讲师·李倩',NULL,2,NULL,'已报名',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1035,109,title,'2026-10-06','合规组·周敏','合格',6,95,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1036,109,title,'2026-09-04','运营组·何俊',NULL,3,NULL,'进行中',NOW(),0 FROM t_course WHERE id=3;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1037,110,title,'2026-09-06','外部讲师·李倩',NULL,1,NULL,'进行中',NOW(),0 FROM t_course WHERE id=1;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1038,110,title,'2026-08-29','合规组·周敏','补考',2,77,'已完成',NOW(),0 FROM t_course WHERE id=2;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1039,110,title,'2026-10-02','运营组·何俊','合格',6,72,'已完成',NOW(),0 FROM t_course WHERE id=6;
INSERT INTO t_anchor_training (training_id,anchor_id,theme,train_date,trainer,result,course_id,score,status,created_at,deleted) SELECT 1040,110,title,'2026-09-13','外部讲师·李倩','合格',5,88,'已完成',NOW(),0 FROM t_course WHERE id=5;
DELETE FROM t_score_detail WHERE anchor_id BETWEEN 101 AND 110 AND source_id BETWEEN 101 AND 104;
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (101,'审查违规扣分',-4,102,'2026-11-13 10:20:00');
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (102,'审查违规扣分',-5,102,'2026-11-14 10:20:00');
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (103,'审查违规扣分',-4,102,'2026-11-10 10:20:00');
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (104,'审查违规扣分',-2,101,'2026-11-09 10:20:00');
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (106,'审查违规扣分',-3,102,'2026-11-15 10:20:00');
INSERT INTO t_score_detail (anchor_id,event_type,delta,source_id,created_at) VALUES (108,'审查违规扣分',-2,101,'2026-11-08 10:20:00');
DELETE FROM t_studio WHERE studio_id BETWEEN 10 AND 12;
INSERT INTO t_studio (studio_id,studio_name,type,status,remark,created_at,updated_at,deleted) VALUES (10,'云栖直播间','直播间','可用','绿幕 + 双机位，适合美妆/服饰',NOW(),NOW(),0);
INSERT INTO t_studio (studio_id,studio_name,type,status,remark,created_at,updated_at,deleted) VALUES (11,'星港演播厅','演播厅','可用','大屏舞台，适合品牌专场',NOW(),NOW(),0);
INSERT INTO t_studio (studio_id,studio_name,type,status,remark,created_at,updated_at,deleted) VALUES (12,'外景基地·竹里','外景','维修','外景实拍，灯架检修中',NOW(),NOW(),0);
DELETE FROM t_client WHERE client_id BETWEEN 101 AND 107;
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (101,'岚图数码','周岚','13901171001','重点','良好','广东','3C 品牌直营，季度框架合作',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (102,'稻香食品','陈稻','13901171002','战略','良好','浙江','零食全渠道，双十一主推',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (103,'衣品仓','林衣','13901171003','重点','待核实','江苏','服饰尾货专场，结算需对账',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (104,'眠光家居','何眠','13901171004','普通','良好','四川','家居新品牌，试水直播',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (105,'轻野运动','孙野','13901171005','重点','良好','湖北','户外装备，合作稳定',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (106,'暖阳母婴','顾暖','13901171006','普通','风险','福建','母婴用品，客诉率偏高',NOW(),NOW(),0);
INSERT INTO t_client (client_id,client_name,contact,phone,level,credit_status,province,remark,created_at,updated_at,deleted) VALUES (107,'森野生活','秦森','13901171007','普通','待核实','山东','日用杂货，账期偏长',NOW(),NOW(),0);
DELETE FROM t_order WHERE order_id BETWEEN 101 AND 118;
DELETE FROM t_order_goods WHERE goods_id BETWEEN 10001 AND 10060;
DELETE FROM t_schedule WHERE schedule_id BETWEEN 101 AND 114;
DELETE FROM t_settlement WHERE order_id BETWEEN 101 AND 108;
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (101,'SO-2026-101',101,'3C数码',68000,40800,'2026-11-05 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (102,'SO-2026-102',102,'食品零食',52000,31200,'2026-11-07 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (103,'SO-2026-103',103,'服饰穿搭',76000,45600,'2026-11-09 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (104,'SO-2026-104',104,'家居',45000,27000,'2026-11-11 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (105,'SO-2026-105',101,'3C数码',72000,43200,'2026-10-22 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (106,'SO-2026-106',102,'食品零食',56000,33600,'2026-10-23 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (107,'SO-2026-107',103,'服饰穿搭',88000,52800,'2026-10-24 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (108,'SO-2026-108',104,'家居',41000,24600,'2026-10-26 10:00:00','已完播',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (109,'SO-2026-109',101,'3C数码',62000,37200,'2026-11-19 10:00:00','待评审',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (110,'SO-2026-110',105,'运动户外',38000,22800,'2026-11-19 10:00:00','待评审',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (111,'SO-2026-111',106,'母婴亲子',95000,57000,'2026-12-08 10:00:00','待评审',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (112,'SO-2026-112',107,'家居',47000,28200,'2026-11-26 10:00:00','预检中',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (113,'SO-2026-113',104,'家居',58000,34800,'2026-12-02 10:00:00','预检通过',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (114,'SO-2026-114',106,'母婴亲子',36000,21600,'2026-11-30 10:00:00','预检通过',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (115,'SO-2026-115',103,'服饰穿搭',74000,44400,'2026-11-21 10:00:00','已排期',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (116,'SO-2026-116',102,'食品零食',52000,31200,'2026-11-23 10:00:00','已排期',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (117,'SO-2026-117',101,'3C数码',68000,40800,'2026-11-25 10:00:00','已排期',NOW(),NOW(),0);
INSERT INTO t_order (order_id,order_no,client_id,category,amount,cost,expect_start,status,created_at,updated_at,deleted) VALUES (118,'SO-2026-118',106,'母婴亲子',29000,17400,'2026-11-28 10:00:00','已驳回',NOW(),NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10001,101,'声浪降噪耳机','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10002,101,'声浪快充头','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10003,102,'果鲜达海苔脆','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10004,102,'稻香坚果礼盒','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10005,102,'轻食工坊全麦欧包','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10006,103,'衣品仓羊毛大衣','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10007,103,'衣品仓针织半裙','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10008,104,'眠光乳胶枕','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10009,104,'森野保温杯','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10010,105,'声浪降噪耳机','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10011,105,'声浪快充头','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10012,105,'潮玩机械键盘','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10013,106,'果鲜达海苔脆','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10014,106,'稻香坚果礼盒','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10015,107,'衣品仓羊毛大衣','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10016,107,'衣品仓针织半裙','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10017,108,'眠光乳胶枕','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10018,108,'森野保温杯','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10019,108,'眠光四件套','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10020,109,'声浪降噪耳机','3C数码','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10021,109,'声浪快充头','3C数码','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10022,110,'轻野跑步腰包','运动户外','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10023,110,'轻野速干T恤','运动户外','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10024,111,'暖阳辅食碗','母婴亲子','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10025,111,'暖阳婴儿柔纸巾','母婴亲子','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10026,111,'暖阳恒温睡袋','母婴亲子','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10027,112,'眠光乳胶枕','家居','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10028,112,'森野保温杯','家居','待预检',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10029,113,'眠光乳胶枕','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10030,113,'森野保温杯','家居','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10031,114,'暖阳辅食碗','母婴亲子','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10032,114,'暖阳婴儿柔纸巾','母婴亲子','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10033,114,'暖阳恒温睡袋','母婴亲子','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10034,115,'衣品仓羊毛大衣','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10035,115,'衣品仓针织半裙','服饰穿搭','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10036,116,'果鲜达海苔脆','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10037,116,'稻香坚果礼盒','食品零食','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10038,117,'声浪降噪耳机','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10039,117,'声浪快充头','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10040,117,'潮玩机械键盘','3C数码','通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10041,118,'暖阳辅食碗','母婴亲子','不通过',NOW(),0);
INSERT INTO t_order_goods (goods_id,order_id,goods_name,category,precheck_status,created_at,deleted) VALUES (10042,118,'暖阳婴儿柔纸巾','母婴亲子','不通过',NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (101,101,10,101,'2026-11-05 19:00:00','2026-11-05 21:30:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (102,102,11,102,'2026-11-07 19:00:00','2026-11-07 21:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (103,103,12,103,'2026-11-09 19:00:00','2026-11-09 21:30:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (104,104,10,104,'2026-11-11 20:00:00','2026-11-11 22:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (105,101,11,105,'2026-10-22 19:00:00','2026-10-22 21:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (106,102,10,106,'2026-10-23 19:00:00','2026-10-23 21:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (107,103,12,107,'2026-10-24 19:00:00','2026-10-24 21:30:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (108,104,11,108,'2026-10-26 20:00:00','2026-10-26 22:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (109,105,10,109,'2026-11-19 19:00:00','2026-11-19 21:00:00',1,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (110,106,10,110,'2026-11-19 20:00:00','2026-11-19 22:00:00',1,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (111,103,12,115,'2026-11-21 19:00:00','2026-11-21 21:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (112,102,1,116,'2026-11-23 19:00:00','2026-11-23 21:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (113,101,2,117,'2026-11-25 20:00:00','2026-11-25 22:00:00',0,NOW(),NOW(),0);
INSERT INTO t_schedule (schedule_id,anchor_id,studio_id,order_id,slot_start,slot_end,conflict_flag,created_at,updated_at,deleted) VALUES (114,104,3,113,'2026-12-02 19:00:00','2026-12-02 21:00:00',0,NOW(),NOW(),0);
DELETE FROM t_live_metric WHERE session_id BETWEEN 201 AND 208;
DELETE FROM t_session WHERE session_id BETWEEN 201 AND 208;
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (201,101,101,101,'2026-11-05 19:00:00','2026-11-05 21:30:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (202,101,105,105,'2026-10-22 19:00:00','2026-10-22 21:00:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (203,102,102,102,'2026-11-07 19:00:00','2026-11-07 21:00:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (204,102,106,106,'2026-10-23 19:00:00','2026-10-23 21:00:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (205,103,103,103,'2026-11-09 19:00:00','2026-11-09 21:30:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (206,103,107,107,'2026-10-24 19:00:00','2026-10-24 21:30:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (207,104,104,104,'2026-11-11 20:00:00','2026-11-11 22:00:00','已归档',NOW(),NOW(),0);
INSERT INTO t_session (session_id,anchor_id,order_id,schedule_id,start_time,end_time,archive_status,created_at,updated_at,deleted) VALUES (208,104,108,108,'2026-10-26 20:00:00','2026-10-26 22:00:00','已归档',NOW(),NOW(),0);
INSERT INTO t_live_metric (session_id,stat_time,online,viewers,enter_rate,click_rate,gmv,comments,likes,event_type,event_label,event_ref_id) VALUES
(201,'2026-11-05 19:00:00',864,640,7.03,4.04,1904.48,74,120,NULL,NULL,NULL),
(201,'2026-11-05 19:01:00',901,1437,7.24,4.47,3723.82,79,122,NULL,NULL,NULL),
(201,'2026-11-05 19:02:00',977,2291,7.50,4.38,5726.88,89,208,NULL,NULL,NULL),
(201,'2026-11-05 19:03:00',943,3125,7.64,4.75,7781.51,75,121,NULL,NULL,NULL),
(201,'2026-11-05 19:04:00',1077,4012,7.06,4.65,9659.74,86,171,NULL,NULL,NULL),
(201,'2026-11-05 19:05:00',1075,4608,7.28,4.28,11219.68,111,134,NULL,NULL,NULL),
(201,'2026-11-05 19:06:00',1176,5643,7.40,4.73,12759.42,92,221,'讲解','第 1 件商品讲解',NULL),
(201,'2026-11-05 19:07:00',1191,6693,7.47,4.35,14746.71,117,161,NULL,NULL,NULL),
(201,'2026-11-05 19:08:00',1220,7559,6.94,4.52,16521.12,113,213,NULL,NULL,NULL),
(201,'2026-11-05 19:09:00',1248,8265,7.73,4.15,18567.65,125,206,NULL,NULL,NULL),
(201,'2026-11-05 19:10:00',1364,9339,7.87,4.72,20262.13,121,193,NULL,NULL,NULL),
(201,'2026-11-05 19:11:00',1336,10148,7.36,4.06,22611.03,98,217,NULL,NULL,NULL),
(201,'2026-11-05 19:12:00',1402,11010,7.80,4.23,24498.95,109,308,NULL,NULL,NULL),
(201,'2026-11-05 19:13:00',1427,11957,7.78,4.65,26655.21,81,284,NULL,NULL,NULL),
(201,'2026-11-05 19:14:00',1473,12886,7.35,4.63,29202.23,151,271,NULL,NULL,NULL),
(201,'2026-11-05 19:15:00',1568,13848,7.66,4.63,31095.84,158,243,NULL,NULL,NULL),
(201,'2026-11-05 19:16:00',1546,14757,7.14,4.24,33541.88,128,273,NULL,NULL,NULL),
(201,'2026-11-05 19:17:00',1585,16000,7.38,4.08,35590.16,153,205,NULL,NULL,NULL),
(201,'2026-11-05 19:18:00',1589,17296,7.46,4.22,38116.32,97,290,'讲解','耳机降噪实测',NULL),
(201,'2026-11-05 19:19:00',1617,18350,7.35,4.72,40375.26,106,204,'讲解','第 2 件商品讲解',NULL),
(201,'2026-11-05 19:20:00',1733,19459,7.24,4.08,43157.05,92,248,NULL,NULL,NULL),
(201,'2026-11-05 19:21:00',1726,20756,7.57,4.52,45953.51,122,341,NULL,NULL,NULL),
(201,'2026-11-05 19:22:00',1752,21742,7.37,4.54,48389.00,151,314,NULL,NULL,NULL),
(201,'2026-11-05 19:23:00',1706,23090,7.33,4.76,51201.64,155,362,NULL,NULL,NULL),
(201,'2026-11-05 19:24:00',1749,24087,7.26,4.58,53940.60,179,259,NULL,NULL,NULL),
(201,'2026-11-05 19:25:00',1813,25591,7.89,4.43,56271.93,174,275,NULL,NULL,NULL),
(201,'2026-11-05 19:26:00',1766,26684,7.03,4.03,58588.46,193,240,NULL,NULL,NULL),
(201,'2026-11-05 19:27:00',1794,27893,7.54,4.28,61381.01,160,220,NULL,NULL,NULL),
(201,'2026-11-05 19:28:00',1781,29107,7.10,4.02,64303.38,159,351,NULL,NULL,NULL),
(201,'2026-11-05 19:29:00',1823,30706,7.06,4.02,67189.69,134,265,NULL,NULL,NULL),
(201,'2026-11-05 19:30:00',1766,32011,7.59,4.07,69910.25,189,236,NULL,NULL,NULL),
(201,'2026-11-05 19:31:00',1750,33312,7.19,4.51,72836.57,188,299,NULL,NULL,NULL),
(201,'2026-11-05 19:32:00',1819,34785,7.17,4.05,75351.18,182,332,'讲解','第 3 件商品讲解',NULL),
(201,'2026-11-05 19:33:00',1744,36158,7.34,4.78,78498.74,184,367,NULL,NULL,NULL),
(201,'2026-11-05 19:34:00',1737,37454,7.41,4.37,81239.21,176,273,NULL,NULL,NULL),
(201,'2026-11-05 19:35:00',1759,38973,7.35,4.39,84306.75,120,238,NULL,NULL,NULL),
(201,'2026-11-05 19:36:00',1689,40463,7.77,4.51,87508.68,169,321,NULL,NULL,NULL),
(201,'2026-11-05 19:37:00',1688,41568,7.01,4.72,90540.26,111,323,NULL,NULL,NULL),
(201,'2026-11-05 19:38:00',1734,42653,7.95,4.30,93825.75,147,307,NULL,NULL,NULL),
(201,'2026-11-05 19:39:00',1720,44087,7.06,4.31,96999.49,185,224,NULL,NULL,NULL),
(201,'2026-11-05 19:40:00',1712,45185,7.08,4.23,99737.38,146,340,NULL,NULL,NULL),
(201,'2026-11-05 19:41:00',1700,46289,7.59,4.68,102570.87,124,369,NULL,NULL,NULL),
(201,'2026-11-05 19:42:00',1701,47510,7.98,4.80,105645.84,167,357,NULL,NULL,NULL),
(201,'2026-11-05 19:43:00',1629,48817,6.93,4.09,108452.56,112,219,NULL,NULL,NULL),
(201,'2026-11-05 19:44:00',1683,50262,7.30,4.17,111742.31,84,264,NULL,NULL,NULL),
(201,'2026-11-05 19:45:00',1608,51483,7.02,4.67,114760.91,90,245,'讲解','第 4 件商品讲解',NULL),
(201,'2026-11-05 19:46:00',1590,52569,7.90,4.10,118078.18,141,246,NULL,NULL,NULL),
(201,'2026-11-05 19:47:00',1640,53612,7.28,4.06,121225.20,162,347,NULL,NULL,NULL),
(201,'2026-11-05 19:48:00',1580,54928,7.09,4.35,124707.19,104,294,NULL,NULL,NULL),
(201,'2026-11-05 19:49:00',1636,56017,7.34,4.14,128306.79,152,336,NULL,NULL,NULL),
(201,'2026-11-05 19:50:00',1622,57034,7.35,4.64,131764.13,115,322,NULL,NULL,NULL),
(201,'2026-11-05 19:51:00',1611,58040,7.37,4.26,135056.42,135,311,NULL,NULL,NULL),
(201,'2026-11-05 19:52:00',1580,59085,7.59,4.19,138666.02,121,212,'上架','耳机组合链接',NULL),
(201,'2026-11-05 19:53:00',1587,60269,7.34,4.02,141757.80,107,263,NULL,NULL,NULL),
(201,'2026-11-05 19:54:00',1666,61377,7.44,4.54,145080.95,92,327,NULL,NULL,NULL),
(201,'2026-11-05 19:55:00',1664,62847,7.29,4.26,148613.45,137,234,NULL,NULL,NULL),
(201,'2026-11-05 19:56:00',1645,64168,7.27,4.52,151671.28,137,238,NULL,NULL,NULL),
(201,'2026-11-05 19:57:00',1659,65564,6.91,4.61,155335.34,167,279,NULL,NULL,NULL),
(201,'2026-11-05 19:58:00',1702,66572,7.13,4.37,159051.00,112,207,'讲解','第 5 件商品讲解',NULL),
(201,'2026-11-05 19:59:00',1673,67856,7.75,4.79,162420.05,139,232,NULL,NULL,NULL),
(201,'2026-11-05 20:00:00',1676,68971,7.09,4.25,165689.90,130,302,NULL,NULL,NULL),
(201,'2026-11-05 20:01:00',1750,70188,6.93,4.75,169197.57,149,233,NULL,NULL,NULL),
(201,'2026-11-05 20:02:00',1706,71236,7.90,4.53,172875.08,186,373,NULL,NULL,NULL),
(201,'2026-11-05 20:03:00',1768,72420,7.26,4.20,176252.06,139,298,NULL,NULL,NULL),
(201,'2026-11-05 20:04:00',1833,73742,7.73,4.16,179417.59,180,266,NULL,NULL,NULL),
(201,'2026-11-05 20:05:00',1814,75064,7.80,4.69,183122.30,123,323,NULL,NULL,NULL),
(201,'2026-11-05 20:06:00',1900,76589,7.23,4.39,186781.96,172,373,NULL,NULL,NULL),
(201,'2026-11-05 20:07:00',1849,78158,7.63,4.29,190682.67,158,312,NULL,NULL,NULL),
(201,'2026-11-05 20:08:00',1878,79840,7.94,4.70,194506.82,113,273,NULL,NULL,NULL),
(201,'2026-11-05 20:09:00',1967,81519,6.93,4.19,198162.48,207,428,NULL,NULL,NULL),
(201,'2026-11-05 20:10:00',1988,82965,7.20,4.70,201745.14,160,395,NULL,NULL,NULL),
(201,'2026-11-05 20:11:00',2028,84177,7.62,4.43,205445.01,205,317,'讲解','第 6 件商品讲解',NULL),
(201,'2026-11-05 20:12:00',2091,85721,7.70,4.11,208754.71,173,455,NULL,NULL,NULL),
(201,'2026-11-05 20:13:00',2115,87308,7.23,4.66,212551.74,215,313,NULL,NULL,NULL),
(201,'2026-11-05 20:14:00',2081,88647,7.11,4.04,216154.76,148,344,NULL,NULL,NULL),
(201,'2026-11-05 20:15:00',2118,90315,7.95,4.24,219663.82,185,447,NULL,NULL,NULL),
(201,'2026-11-05 20:16:00',2190,91798,7.07,4.26,223268.65,170,426,NULL,NULL,NULL),
(201,'2026-11-05 20:17:00',2246,93432,7.83,4.56,226818.52,120,348,NULL,NULL,NULL),
(201,'2026-11-05 20:18:00',2215,94905,7.00,4.53,230035.71,177,458,NULL,NULL,NULL),
(201,'2026-11-05 20:19:00',2234,96785,7.13,4.13,233356.41,141,484,NULL,NULL,NULL),
(201,'2026-11-05 20:20:00',2287,98620,7.24,4.59,236888.90,164,322,NULL,NULL,NULL),
(201,'2026-11-05 20:21:00',2326,100393,7.03,4.06,240142.27,241,451,NULL,NULL,NULL),
(201,'2026-11-05 20:22:00',2366,102256,7.38,4.72,243835.32,134,332,NULL,NULL,NULL),
(201,'2026-11-05 20:23:00',2346,103571,7.77,4.23,247733.44,208,495,NULL,NULL,NULL),
(201,'2026-11-05 20:24:00',2353,105193,7.29,4.79,251255.27,182,346,'讲解','第 7 件商品讲解',NULL),
(201,'2026-11-05 20:25:00',2332,107123,7.57,4.47,254831.18,252,386,NULL,NULL,NULL),
(201,'2026-11-05 20:26:00',2416,109018,7.41,4.28,258224.06,157,454,'预警','对比用语风险',NULL),
(201,'2026-11-05 20:27:00',2400,111027,6.99,4.03,262070.39,237,359,NULL,NULL,NULL),
(201,'2026-11-05 20:28:00',2402,113123,7.53,4.37,265621.06,175,443,NULL,NULL,NULL),
(201,'2026-11-05 20:29:00',2394,114892,7.33,4.13,268853.43,165,293,NULL,NULL,NULL),
(201,'2026-11-05 20:30:00',2360,116205,7.47,4.59,271993.95,255,460,NULL,NULL,NULL),
(201,'2026-11-05 20:31:00',2362,118097,7.89,4.55,275316.40,184,359,NULL,NULL,NULL),
(201,'2026-11-05 20:32:00',2359,119591,7.17,4.15,279039.00,162,292,NULL,NULL,NULL),
(201,'2026-11-05 20:33:00',2316,121487,6.92,4.76,282543.49,197,389,NULL,NULL,NULL),
(201,'2026-11-05 20:34:00',2321,123356,7.85,4.25,285988.86,225,346,NULL,NULL,NULL),
(201,'2026-11-05 20:35:00',2347,125001,7.47,4.76,289571.86,121,422,NULL,NULL,NULL),
(201,'2026-11-05 20:36:00',2237,126671,7.40,4.65,293190.82,190,392,NULL,NULL,NULL),
(201,'2026-11-05 20:37:00',2205,128505,6.96,4.60,296501.14,239,318,'讲解','第 8 件商品讲解',NULL),
(201,'2026-11-05 20:38:00',2179,130103,7.90,4.17,300163.74,120,298,NULL,NULL,NULL),
(201,'2026-11-05 20:39:00',2201,131932,6.94,4.77,303546.13,228,385,NULL,NULL,NULL),
(201,'2026-11-05 20:40:00',2168,133478,7.92,4.69,307197.67,190,267,NULL,NULL,NULL),
(201,'2026-11-05 20:41:00',2060,135079,7.62,4.22,310845.00,108,265,NULL,NULL,NULL),
(201,'2026-11-05 20:42:00',1990,136373,7.87,4.58,314228.71,155,290,NULL,NULL,NULL),
(201,'2026-11-05 20:43:00',1961,137827,6.96,4.28,317493.72,161,332,NULL,NULL,NULL),
(201,'2026-11-05 20:44:00',1957,139172,7.51,4.35,320000.00,101,315,NULL,NULL,NULL),
(201,'2026-11-05 20:45:00',1913,140343,7.27,4.22,320000.00,159,326,NULL,NULL,NULL),
(201,'2026-11-05 20:46:00',1860,141792,7.73,4.78,320000.00,95,237,NULL,NULL,NULL),
(201,'2026-11-05 20:47:00',1792,143318,7.66,4.55,320000.00,178,300,NULL,NULL,NULL),
(201,'2026-11-05 20:48:00',1701,144358,7.00,4.56,320000.00,99,342,NULL,NULL,NULL),
(201,'2026-11-05 20:49:00',1679,145527,7.72,4.47,320000.00,135,261,NULL,NULL,NULL),
(201,'2026-11-05 20:50:00',1620,146561,7.55,4.46,320000.00,166,347,'讲解','第 9 件商品讲解',NULL),
(201,'2026-11-05 20:51:00',1546,147508,7.91,4.14,320000.00,78,189,NULL,NULL,NULL),
(201,'2026-11-05 20:52:00',1469,148619,7.57,4.40,320000.00,115,314,'讲解','快充头场景演示',NULL),
(201,'2026-11-05 20:53:00',1431,149645,7.06,4.75,320000.00,71,247,NULL,NULL,NULL),
(201,'2026-11-05 20:54:00',1285,150551,6.91,4.47,320000.00,75,235,NULL,NULL,NULL),
(201,'2026-11-05 20:55:00',1232,151326,7.95,4.35,320000.00,121,252,NULL,NULL,NULL),
(201,'2026-11-05 20:56:00',1214,152302,7.35,4.24,320000.00,78,235,NULL,NULL,NULL),
(201,'2026-11-05 20:57:00',1136,153252,7.99,4.24,320000.00,94,159,NULL,NULL,NULL),
(201,'2026-11-05 20:58:00',1133,154269,7.78,4.18,320000.00,103,172,NULL,NULL,NULL),
(201,'2026-11-05 20:59:00',993,155024,7.23,4.43,320000.00,73,180,NULL,NULL,NULL),
(201,'2026-11-05 21:00:00',968,155791,7.46,4.03,320000.00,101,139,NULL,NULL,NULL),
(201,'2026-11-05 21:01:00',944,156582,7.04,4.79,320000.00,95,176,NULL,NULL,NULL),
(201,'2026-11-05 21:02:00',893,157228,7.56,4.27,320000.00,61,110,NULL,NULL,NULL),
(201,'2026-11-05 21:03:00',800,157902,7.87,4.76,320000.00,73,166,'讲解','第 10 件商品讲解',NULL),
(201,'2026-11-05 21:04:00',780,158408,7.81,4.28,320000.00,83,133,NULL,NULL,NULL),
(201,'2026-11-05 21:05:00',719,158935,7.88,4.29,320000.00,58,114,NULL,NULL,NULL),
(201,'2026-11-05 21:06:00',660,159427,6.93,4.19,320000.00,67,136,NULL,NULL,NULL),
(201,'2026-11-05 21:07:00',613,159869,7.46,4.30,320000.00,67,83,NULL,NULL,NULL),
(201,'2026-11-05 21:08:00',625,160231,7.56,4.51,320000.00,39,82,NULL,NULL,NULL),
(201,'2026-11-05 21:09:00',605,160584,7.88,4.61,320000.00,41,72,NULL,NULL,NULL),
(201,'2026-11-05 21:10:00',582,160934,7.80,4.70,320000.00,32,75,NULL,NULL,NULL),
(201,'2026-11-05 21:11:00',545,161397,7.16,4.35,320000.00,33,70,NULL,NULL,NULL),
(201,'2026-11-05 21:12:00',468,161804,7.04,4.02,320000.00,50,91,NULL,NULL,NULL),
(201,'2026-11-05 21:13:00',499,162152,7.42,4.60,320000.00,38,62,NULL,NULL,NULL),
(201,'2026-11-05 21:14:00',435,162453,7.48,4.34,320000.00,23,83,NULL,NULL,NULL),
(201,'2026-11-05 21:15:00',466,162864,7.24,4.62,320000.00,27,84,NULL,NULL,NULL),
(201,'2026-11-05 21:16:00',475,163255,7.35,4.51,320000.00,34,92,'讲解','第 11 件商品讲解',NULL),
(201,'2026-11-05 21:17:00',496,163661,7.54,4.19,320000.00,37,90,NULL,NULL,NULL),
(201,'2026-11-05 21:18:00',507,164032,7.18,4.37,320000.00,33,89,NULL,NULL,NULL),
(201,'2026-11-05 21:19:00',497,164433,7.70,4.35,320000.00,31,105,NULL,NULL,NULL),
(201,'2026-11-05 21:20:00',513,164861,7.57,4.00,320000.00,33,67,NULL,NULL,NULL),
(201,'2026-11-05 21:21:00',519,165255,7.60,4.53,320000.00,35,110,NULL,NULL,NULL),
(201,'2026-11-05 21:22:00',572,165699,7.97,4.70,320000.00,49,107,NULL,NULL,NULL),
(201,'2026-11-05 21:23:00',605,166191,6.92,4.28,320000.00,42,95,NULL,NULL,NULL),
(201,'2026-11-05 21:24:00',675,166645,7.41,4.48,320000.00,53,105,NULL,NULL,NULL),
(201,'2026-11-05 21:25:00',704,167104,7.26,4.21,320000.00,68,92,NULL,NULL,NULL),
(201,'2026-11-05 21:26:00',685,167699,6.96,4.18,320000.00,44,96,NULL,NULL,NULL),
(201,'2026-11-05 21:27:00',688,168248,7.01,4.49,320000.00,74,119,NULL,NULL,NULL),
(201,'2026-11-05 21:28:00',783,168852,7.15,4.56,320000.00,45,162,NULL,NULL,NULL),
(201,'2026-11-05 21:29:00',761,169512,7.71,4.31,320000.00,41,136,'讲解','第 12 件商品讲解',NULL),
(201,'2026-11-05 21:30:00',806,170079,7.85,4.33,320000.00,75,157,NULL,NULL,NULL),
(202,'2026-10-22 19:00:00',732,545,6.66,3.72,1932.93,55,155,NULL,NULL,NULL),
(202,'2026-10-22 19:01:00',813,1256,6.28,4.37,3690.58,70,155,NULL,NULL,NULL),
(202,'2026-10-22 19:02:00',836,1956,6.52,4.22,5427.13,73,165,NULL,NULL,NULL),
(202,'2026-10-22 19:03:00',854,2554,6.37,3.86,7084.68,80,147,NULL,NULL,NULL),
(202,'2026-10-22 19:04:00',990,3376,6.62,3.89,8812.30,102,137,NULL,NULL,NULL),
(202,'2026-10-22 19:05:00',957,4189,6.81,3.76,10374.43,80,123,NULL,NULL,NULL),
(202,'2026-10-22 19:06:00',1034,4791,6.96,3.97,12388.27,58,180,'讲解','第 1 件商品讲解',NULL),
(202,'2026-10-22 19:07:00',1100,5698,6.48,3.70,14702.95,66,153,NULL,NULL,NULL),
(202,'2026-10-22 19:08:00',1140,6559,7.23,3.98,16765.47,70,223,NULL,NULL,NULL),
(202,'2026-10-22 19:09:00',1239,7498,6.79,4.39,18993.29,83,270,NULL,NULL,NULL),
(202,'2026-10-22 19:10:00',1249,8555,6.24,3.84,20969.62,83,229,NULL,NULL,NULL),
(202,'2026-10-22 19:11:00',1284,9465,6.43,3.70,23497.92,137,245,NULL,NULL,NULL),
(202,'2026-10-22 19:12:00',1378,10619,7.27,4.16,25454.99,95,206,NULL,NULL,NULL),
(202,'2026-10-22 19:13:00',1336,11786,6.92,4.35,27626.65,101,277,NULL,NULL,NULL),
(202,'2026-10-22 19:14:00',1366,12551,6.30,4.00,29864.47,70,278,NULL,NULL,NULL),
(202,'2026-10-22 19:15:00',1462,13784,6.25,4.27,32428.66,120,265,NULL,NULL,NULL),
(202,'2026-10-22 19:16:00',1496,14982,6.89,3.87,35231.96,118,243,NULL,NULL,NULL),
(202,'2026-10-22 19:17:00',1492,15908,7.08,4.03,38082.54,124,257,NULL,NULL,NULL),
(202,'2026-10-22 19:18:00',1563,16811,6.71,4.15,40758.98,149,190,NULL,NULL,NULL),
(202,'2026-10-22 19:19:00',1564,17998,6.33,4.33,43347.69,159,261,'讲解','第 2 件商品讲解',NULL),
(202,'2026-10-22 19:20:00',1539,19360,6.43,4.39,45823.05,99,219,'讲解','键盘轴体对比',NULL),
(202,'2026-10-22 19:21:00',1561,20740,6.72,3.74,48148.71,81,338,NULL,NULL,NULL),
(202,'2026-10-22 19:22:00',1590,21688,7.03,3.83,50661.61,136,219,NULL,NULL,NULL),
(202,'2026-10-22 19:23:00',1565,22853,7.16,4.09,53218.47,115,320,NULL,NULL,NULL),
(202,'2026-10-22 19:24:00',1602,24068,6.55,4.17,56246.86,172,234,NULL,NULL,NULL),
(202,'2026-10-22 19:25:00',1598,25443,7.14,4.19,59295.39,155,279,NULL,NULL,NULL),
(202,'2026-10-22 19:26:00',1521,26321,6.54,3.93,61955.89,141,216,NULL,NULL,NULL),
(202,'2026-10-22 19:27:00',1548,27195,6.52,3.67,64730.20,166,322,NULL,NULL,NULL),
(202,'2026-10-22 19:28:00',1485,28155,6.27,3.91,68009.48,115,281,NULL,NULL,NULL),
(202,'2026-10-22 19:29:00',1536,29274,6.95,3.70,71216.53,115,202,NULL,NULL,NULL),
(202,'2026-10-22 19:30:00',1464,30346,7.21,4.36,73993.60,156,294,NULL,NULL,NULL),
(202,'2026-10-22 19:31:00',1477,31475,6.82,3.82,76912.97,134,311,NULL,NULL,NULL),
(202,'2026-10-22 19:32:00',1492,32441,6.28,4.04,80408.24,141,327,'讲解','第 3 件商品讲解',NULL),
(202,'2026-10-22 19:33:00',1452,33648,6.88,3.92,83492.58,88,314,NULL,NULL,NULL),
(202,'2026-10-22 19:34:00',1477,34817,6.22,4.17,86868.15,73,185,NULL,NULL,NULL),
(202,'2026-10-22 19:35:00',1474,35789,6.22,4.36,89814.58,75,184,NULL,NULL,NULL),
(202,'2026-10-22 19:36:00',1440,36967,6.42,3.78,92842.88,141,195,NULL,NULL,NULL),
(202,'2026-10-22 19:37:00',1422,37974,6.73,4.16,95901.16,97,310,NULL,NULL,NULL),
(202,'2026-10-22 19:38:00',1456,39166,6.29,3.68,99516.34,157,232,NULL,NULL,NULL),
(202,'2026-10-22 19:39:00',1415,40062,6.76,4.36,102542.40,71,173,NULL,NULL,NULL),
(202,'2026-10-22 19:40:00',1367,41220,6.54,3.91,105535.40,85,293,NULL,NULL,NULL),
(202,'2026-10-22 19:41:00',1457,42247,7.20,3.74,108614.65,110,189,NULL,NULL,NULL),
(202,'2026-10-22 19:42:00',1439,43161,6.68,4.01,111686.16,148,192,NULL,NULL,NULL),
(202,'2026-10-22 19:43:00',1381,44298,6.22,3.87,115334.74,140,227,NULL,NULL,NULL),
(202,'2026-10-22 19:44:00',1442,45395,6.85,4.01,118547.56,133,197,NULL,NULL,NULL),
(202,'2026-10-22 19:45:00',1485,46667,7.29,4.15,121793.41,118,302,'讲解','第 4 件商品讲解',NULL),
(202,'2026-10-22 19:46:00',1417,47700,7.09,4.29,125007.17,118,187,NULL,NULL,NULL),
(202,'2026-10-22 19:47:00',1499,48838,6.93,3.98,128839.20,163,318,NULL,NULL,NULL),
(202,'2026-10-22 19:48:00',1486,49818,7.26,3.78,132406.97,102,241,NULL,NULL,NULL),
(202,'2026-10-22 19:49:00',1509,50698,7.29,4.25,135954.57,146,259,NULL,NULL,NULL),
(202,'2026-10-22 19:50:00',1566,51813,6.33,4.32,139331.35,146,209,NULL,NULL,NULL),
(202,'2026-10-22 19:51:00',1607,53253,7.29,4.40,143063.04,116,228,NULL,NULL,NULL),
(202,'2026-10-22 19:52:00',1600,54585,6.93,4.09,146662.43,96,195,NULL,NULL,NULL),
(202,'2026-10-22 19:53:00',1604,55475,6.99,3.72,150433.92,149,213,NULL,NULL,NULL),
(202,'2026-10-22 19:54:00',1635,56389,7.24,4.15,153882.93,121,281,NULL,NULL,NULL),
(202,'2026-10-22 19:55:00',1653,57751,6.25,3.65,157633.96,141,313,NULL,NULL,NULL),
(202,'2026-10-22 19:56:00',1768,58797,6.21,3.70,161620.80,150,310,NULL,NULL,NULL),
(202,'2026-10-22 19:57:00',1736,60032,7.02,3.71,165271.23,172,248,NULL,NULL,NULL),
(202,'2026-10-22 19:58:00',1779,61249,6.41,4.12,168794.96,168,343,'讲解','第 5 件商品讲解',NULL),
(202,'2026-10-22 19:59:00',1859,62883,6.24,4.01,172654.05,195,296,NULL,NULL,NULL),
(202,'2026-10-22 20:00:00',1839,64337,6.41,4.37,176350.06,161,252,NULL,NULL,NULL),
(202,'2026-10-22 20:01:00',1911,65428,6.65,4.21,179631.13,114,270,NULL,NULL,NULL),
(202,'2026-10-22 20:02:00',1965,66778,6.74,4.22,183561.96,122,279,NULL,NULL,NULL),
(202,'2026-10-22 20:03:00',1961,68446,6.60,3.64,186831.73,121,420,NULL,NULL,NULL),
(202,'2026-10-22 20:04:00',2038,70266,6.73,3.66,190111.09,125,424,'上架','以旧换新',NULL),
(202,'2026-10-22 20:05:00',2063,72063,6.39,4.33,193923.81,112,380,NULL,NULL,NULL),
(202,'2026-10-22 20:06:00',2026,73337,6.60,4.08,197627.46,110,311,NULL,NULL,NULL),
(202,'2026-10-22 20:07:00',2080,74958,6.48,3.69,201588.53,105,271,NULL,NULL,NULL),
(202,'2026-10-22 20:08:00',2032,76105,6.59,3.73,205492.23,215,273,NULL,NULL,NULL),
(202,'2026-10-22 20:09:00',2077,77859,6.50,4.32,208689.76,225,273,NULL,NULL,NULL),
(202,'2026-10-22 20:10:00',2112,79502,6.52,4.05,212496.01,207,461,NULL,NULL,NULL),
(202,'2026-10-22 20:11:00',2103,80756,6.27,3.78,215828.10,169,407,'讲解','第 6 件商品讲解',NULL),
(202,'2026-10-22 20:12:00',2047,82406,6.44,4.25,219668.50,118,281,NULL,NULL,NULL),
(202,'2026-10-22 20:13:00',2087,84200,7.23,4.03,223331.45,129,415,NULL,NULL,NULL),
(202,'2026-10-22 20:14:00',2068,85623,6.39,4.27,226671.17,104,311,NULL,NULL,NULL),
(202,'2026-10-22 20:15:00',2052,87245,6.69,3.82,229990.29,121,275,NULL,NULL,NULL),
(202,'2026-10-22 20:16:00',1971,88767,7.17,3.85,233190.47,194,403,NULL,NULL,NULL),
(202,'2026-10-22 20:17:00',2025,90329,7.21,3.97,236556.81,106,411,NULL,NULL,NULL),
(202,'2026-10-22 20:18:00',1925,91800,6.22,4.06,239890.99,102,300,NULL,NULL,NULL),
(202,'2026-10-22 20:19:00',1904,93479,6.49,3.78,242912.83,142,292,NULL,NULL,NULL),
(202,'2026-10-22 20:20:00',1840,94818,6.63,4.28,246604.18,185,331,NULL,NULL,NULL),
(202,'2026-10-22 20:21:00',1825,95891,6.48,3.92,250039.91,192,292,NULL,NULL,NULL),
(202,'2026-10-22 20:22:00',1789,97066,6.23,3.93,253593.93,183,296,NULL,NULL,NULL),
(202,'2026-10-22 20:23:00',1689,98479,6.95,3.60,257197.27,168,268,NULL,NULL,NULL),
(202,'2026-10-22 20:24:00',1642,99605,7.00,4.04,260000.00,119,210,'讲解','第 7 件商品讲解',NULL),
(202,'2026-10-22 20:25:00',1600,100799,6.83,3.74,260000.00,143,334,NULL,NULL,NULL),
(202,'2026-10-22 20:26:00',1496,101639,6.57,4.18,260000.00,154,240,NULL,NULL,NULL),
(202,'2026-10-22 20:27:00',1497,102785,6.77,4.23,260000.00,75,296,NULL,NULL,NULL),
(202,'2026-10-22 20:28:00',1391,103875,6.38,3.61,260000.00,132,279,NULL,NULL,NULL),
(202,'2026-10-22 20:29:00',1333,104616,6.88,4.39,260000.00,140,216,NULL,NULL,NULL),
(202,'2026-10-22 20:30:00',1266,105428,6.97,4.19,260000.00,101,170,NULL,NULL,NULL),
(202,'2026-10-22 20:31:00',1150,106171,6.68,3.94,260000.00,61,191,NULL,NULL,NULL),
(202,'2026-10-22 20:32:00',1110,106886,6.72,3.95,260000.00,69,181,NULL,NULL,NULL),
(202,'2026-10-22 20:33:00',1069,107533,6.44,4.40,260000.00,98,217,NULL,NULL,NULL),
(202,'2026-10-22 20:34:00',963,108163,6.68,4.11,260000.00,83,178,NULL,NULL,NULL),
(202,'2026-10-22 20:35:00',883,108668,6.44,3.66,260000.00,74,176,NULL,NULL,NULL),
(202,'2026-10-22 20:36:00',892,109293,7.27,3.73,260000.00,66,159,'讲解','桌搭配件',NULL),
(202,'2026-10-22 20:37:00',750,109763,6.82,4.19,260000.00,72,102,'讲解','第 8 件商品讲解',NULL),
(202,'2026-10-22 20:38:00',744,110195,6.90,4.21,260000.00,77,139,NULL,NULL,NULL),
(202,'2026-10-22 20:39:00',676,110602,6.62,3.86,260000.00,53,92,NULL,NULL,NULL),
(202,'2026-10-22 20:40:00',652,111074,6.53,3.72,260000.00,51,104,NULL,NULL,NULL),
(202,'2026-10-22 20:41:00',539,111503,7.14,3.66,260000.00,35,64,NULL,NULL,NULL),
(202,'2026-10-22 20:42:00',542,111917,6.83,4.37,260000.00,40,109,NULL,NULL,NULL),
(202,'2026-10-22 20:43:00',541,112315,6.70,3.81,260000.00,51,67,NULL,NULL,NULL),
(202,'2026-10-22 20:44:00',496,112643,6.32,4.24,260000.00,40,107,NULL,NULL,NULL),
(202,'2026-10-22 20:45:00',413,112985,6.23,4.17,260000.00,21,81,NULL,NULL,NULL),
(202,'2026-10-22 20:46:00',410,113339,7.11,4.22,260000.00,42,74,NULL,NULL,NULL),
(202,'2026-10-22 20:47:00',450,113652,6.83,4.37,260000.00,22,56,NULL,NULL,NULL),
(202,'2026-10-22 20:48:00',406,113976,6.27,3.68,260000.00,43,61,NULL,NULL,NULL),
(202,'2026-10-22 20:49:00',406,114332,6.90,4.21,260000.00,36,73,NULL,NULL,NULL),
(202,'2026-10-22 20:50:00',372,114623,7.14,4.09,260000.00,31,72,'讲解','第 9 件商品讲解',NULL),
(202,'2026-10-22 20:51:00',400,114975,7.11,4.19,260000.00,33,68,NULL,NULL,NULL),
(202,'2026-10-22 20:52:00',440,115307,6.40,3.99,260000.00,45,87,NULL,NULL,NULL),
(202,'2026-10-22 20:53:00',461,115595,6.55,4.40,260000.00,38,75,NULL,NULL,NULL),
(202,'2026-10-22 20:54:00',515,115972,6.53,4.32,260000.00,34,75,NULL,NULL,NULL),
(202,'2026-10-22 20:55:00',561,116282,7.01,3.90,260000.00,61,95,NULL,NULL,NULL),
(202,'2026-10-22 20:56:00',597,116787,7.03,3.75,260000.00,56,117,NULL,NULL,NULL),
(202,'2026-10-22 20:57:00',602,117186,7.27,4.16,260000.00,32,103,NULL,NULL,NULL),
(202,'2026-10-22 20:58:00',639,117543,7.07,3.62,260000.00,35,100,NULL,NULL,NULL),
(202,'2026-10-22 20:59:00',719,118114,6.79,3.70,260000.00,63,132,NULL,NULL,NULL),
(202,'2026-10-22 21:00:00',723,118677,6.29,3.82,260000.00,56,155,NULL,NULL,NULL),
(203,'2026-11-07 19:00:00',668,374,6.74,4.03,1420.66,51,105,NULL,NULL,NULL),
(203,'2026-11-07 19:01:00',686,905,6.82,4.09,3160.40,37,83,NULL,NULL,NULL),
(203,'2026-11-07 19:02:00',699,1307,6.72,3.92,4789.58,37,141,NULL,NULL,NULL),
(203,'2026-11-07 19:03:00',716,1946,7.04,3.48,6753.53,62,108,NULL,NULL,NULL),
(203,'2026-11-07 19:04:00',792,2433,6.30,3.72,8587.46,80,123,NULL,NULL,NULL),
(203,'2026-11-07 19:05:00',902,2964,6.42,3.83,10095.54,69,177,NULL,NULL,NULL),
(203,'2026-11-07 19:06:00',915,3513,6.09,4.09,12100.97,84,146,'讲解','第 1 件商品讲解',NULL),
(203,'2026-11-07 19:07:00',899,4065,7.08,4.06,14257.89,74,119,NULL,NULL,NULL),
(203,'2026-11-07 19:08:00',944,4851,6.68,3.94,16346.99,97,157,NULL,NULL,NULL),
(203,'2026-11-07 19:09:00',1053,5453,6.28,3.86,18348.46,85,178,NULL,NULL,NULL),
(203,'2026-11-07 19:10:00',1077,6336,6.99,3.68,20134.84,92,187,NULL,NULL,NULL),
(203,'2026-11-07 19:11:00',1126,7088,6.84,3.91,22188.21,106,175,NULL,NULL,NULL),
(203,'2026-11-07 19:12:00',1124,8064,6.78,3.96,24500.07,101,211,NULL,NULL,NULL),
(203,'2026-11-07 19:13:00',1185,8918,6.21,3.71,26724.81,110,201,NULL,NULL,NULL),
(203,'2026-11-07 19:14:00',1185,9678,6.50,3.82,28825.60,96,150,NULL,NULL,NULL),
(203,'2026-11-07 19:15:00',1214,10518,6.08,3.47,30952.76,120,162,NULL,NULL,NULL),
(203,'2026-11-07 19:16:00',1234,11556,6.37,3.65,33366.08,76,188,NULL,NULL,NULL),
(203,'2026-11-07 19:17:00',1238,12442,6.37,3.64,35733.47,99,271,NULL,NULL,NULL),
(203,'2026-11-07 19:18:00',1309,13430,6.64,3.86,37813.64,142,269,NULL,NULL,NULL),
(203,'2026-11-07 19:19:00',1341,14267,6.10,3.79,40440.95,109,179,'讲解','第 2 件商品讲解',NULL),
(203,'2026-11-07 19:20:00',1308,15130,6.95,3.49,42673.28,122,184,NULL,NULL,NULL),
(203,'2026-11-07 19:21:00',1354,15973,6.53,4.04,45312.04,104,217,NULL,NULL,NULL),
(203,'2026-11-07 19:22:00',1374,17203,6.15,3.47,47882.94,93,229,'讲解','坚果礼盒开箱',NULL),
(203,'2026-11-07 19:23:00',1383,18094,6.61,4.13,50245.83,150,272,NULL,NULL,NULL),
(203,'2026-11-07 19:24:00',1347,18889,6.95,3.41,52674.94,103,195,NULL,NULL,NULL),
(203,'2026-11-07 19:25:00',1311,19988,6.18,4.17,55426.83,98,179,NULL,NULL,NULL),
(203,'2026-11-07 19:26:00',1303,21083,6.63,4.10,58491.73,130,182,NULL,NULL,NULL),
(203,'2026-11-07 19:27:00',1335,22237,6.77,4.17,61057.83,107,245,NULL,NULL,NULL),
(203,'2026-11-07 19:28:00',1322,23094,6.36,3.83,64050.83,89,261,NULL,NULL,NULL),
(203,'2026-11-07 19:29:00',1302,23887,6.76,3.52,67005.50,70,173,NULL,NULL,NULL),
(203,'2026-11-07 19:30:00',1333,24951,6.09,3.94,69983.64,98,278,NULL,NULL,NULL),
(203,'2026-11-07 19:31:00',1330,26094,7.08,3.67,72818.60,97,268,NULL,NULL,NULL),
(203,'2026-11-07 19:32:00',1249,26937,6.52,3.46,76074.13,108,157,'讲解','第 3 件商品讲解',NULL),
(203,'2026-11-07 19:33:00',1299,27815,6.64,3.74,79081.63,125,201,NULL,NULL,NULL),
(203,'2026-11-07 19:34:00',1239,28646,6.02,4.08,82429.33,108,176,NULL,NULL,NULL),
(203,'2026-11-07 19:35:00',1192,29490,7.06,3.76,85335.15,87,246,NULL,NULL,NULL),
(203,'2026-11-07 19:36:00',1201,30445,7.03,3.44,88193.59,79,208,NULL,NULL,NULL),
(203,'2026-11-07 19:37:00',1267,31217,6.04,3.87,91218.74,89,229,NULL,NULL,NULL),
(203,'2026-11-07 19:38:00',1187,31961,7.09,4.08,94343.95,78,142,NULL,NULL,NULL),
(203,'2026-11-07 19:39:00',1237,32952,6.14,4.05,97137.80,93,260,NULL,NULL,NULL),
(203,'2026-11-07 19:40:00',1207,33753,6.87,3.63,100578.33,82,245,NULL,NULL,NULL),
(203,'2026-11-07 19:41:00',1194,34538,6.35,4.15,103668.23,102,250,NULL,NULL,NULL),
(203,'2026-11-07 19:42:00',1255,35611,6.18,4.12,106974.04,77,226,NULL,NULL,NULL),
(203,'2026-11-07 19:43:00',1236,36328,6.10,3.55,109889.98,116,236,NULL,NULL,NULL),
(203,'2026-11-07 19:44:00',1246,37206,6.95,3.73,112801.56,80,194,NULL,NULL,NULL),
(203,'2026-11-07 19:45:00',1185,37988,6.83,4.18,116097.05,88,181,'讲解','第 4 件商品讲解',NULL),
(203,'2026-11-07 19:46:00',1279,38939,6.13,3.67,119591.25,130,214,NULL,NULL,NULL),
(203,'2026-11-07 19:47:00',1286,40009,6.52,3.95,123126.58,119,256,NULL,NULL,NULL),
(203,'2026-11-07 19:48:00',1288,40733,6.63,3.83,126626.69,79,219,NULL,NULL,NULL),
(203,'2026-11-07 19:49:00',1270,41629,6.36,3.79,129775.20,95,256,NULL,NULL,NULL),
(203,'2026-11-07 19:50:00',1300,42535,6.05,3.95,133169.18,65,182,NULL,NULL,NULL),
(203,'2026-11-07 19:51:00',1309,43479,6.18,4.16,136470.53,87,246,NULL,NULL,NULL),
(203,'2026-11-07 19:52:00',1335,44663,6.37,3.72,139600.17,72,292,NULL,NULL,NULL),
(203,'2026-11-07 19:53:00',1443,45857,6.02,3.85,143104.24,141,311,NULL,NULL,NULL),
(203,'2026-11-07 19:54:00',1469,46710,6.63,3.56,146812.37,138,255,NULL,NULL,NULL),
(203,'2026-11-07 19:55:00',1435,47910,6.49,3.43,150279.16,135,311,NULL,NULL,NULL),
(203,'2026-11-07 19:56:00',1450,48821,7.08,3.71,153393.01,102,178,NULL,NULL,NULL),
(203,'2026-11-07 19:57:00',1483,49841,7.00,4.14,156720.19,117,235,NULL,NULL,NULL),
(203,'2026-11-07 19:58:00',1575,50957,6.73,4.14,160145.49,125,268,'讲解','第 5 件商品讲解',NULL),
(203,'2026-11-07 19:59:00',1588,52239,6.32,3.50,163713.03,146,220,NULL,NULL,NULL),
(203,'2026-11-07 20:00:00',1608,53300,6.05,3.75,167279.99,120,305,NULL,NULL,NULL),
(203,'2026-11-07 20:01:00',1657,54354,6.11,4.19,170655.39,109,274,NULL,NULL,NULL),
(203,'2026-11-07 20:02:00',1677,55555,6.84,4.01,173849.45,147,278,NULL,NULL,NULL),
(203,'2026-11-07 20:03:00',1693,57051,6.90,3.64,177184.38,168,205,NULL,NULL,NULL),
(203,'2026-11-07 20:04:00',1712,58049,6.91,3.57,180900.32,97,292,NULL,NULL,NULL),
(203,'2026-11-07 20:05:00',1743,59334,6.82,3.91,184592.59,120,210,NULL,NULL,NULL),
(203,'2026-11-07 20:06:00',1773,60378,6.53,3.77,187787.46,99,331,NULL,NULL,NULL),
(203,'2026-11-07 20:07:00',1805,61848,6.90,3.99,191006.53,193,252,NULL,NULL,NULL),
(203,'2026-11-07 20:08:00',1784,62973,6.97,4.16,194569.31,126,356,NULL,NULL,NULL),
(203,'2026-11-07 20:09:00',1821,64075,6.47,3.49,197831.01,126,396,NULL,NULL,NULL),
(203,'2026-11-07 20:10:00',1777,65520,7.04,3.51,200922.89,133,220,'违规','绝对化用语命中',NULL),
(203,'2026-11-07 20:11:00',1822,67044,6.51,3.73,204187.64,194,299,'讲解','第 6 件商品讲解',NULL),
(203,'2026-11-07 20:12:00',1818,68315,6.42,3.93,207804.08,157,231,NULL,NULL,NULL),
(203,'2026-11-07 20:13:00',1822,69442,6.62,3.94,211067.93,150,362,NULL,NULL,NULL),
(203,'2026-11-07 20:14:00',1716,70757,6.52,3.95,214435.06,169,366,NULL,NULL,NULL),
(203,'2026-11-07 20:15:00',1754,71899,6.81,3.90,217625.87,104,263,NULL,NULL,NULL),
(203,'2026-11-07 20:16:00',1679,72971,6.93,4.15,220610.99,162,253,NULL,NULL,NULL),
(203,'2026-11-07 20:17:00',1652,74166,6.38,3.69,223887.69,123,359,NULL,NULL,NULL),
(203,'2026-11-07 20:18:00',1623,75231,6.95,3.64,227176.89,167,355,NULL,NULL,NULL),
(203,'2026-11-07 20:19:00',1604,76309,7.03,3.83,230087.91,120,269,NULL,NULL,NULL),
(203,'2026-11-07 20:20:00',1601,77365,6.32,3.44,233153.05,146,332,NULL,NULL,NULL),
(203,'2026-11-07 20:21:00',1563,78757,6.05,4.17,236532.12,146,262,NULL,NULL,NULL),
(203,'2026-11-07 20:22:00',1537,79961,6.19,3.93,239646.86,153,200,NULL,NULL,NULL),
(203,'2026-11-07 20:23:00',1463,81124,6.86,3.42,242591.54,89,272,NULL,NULL,NULL),
(203,'2026-11-07 20:24:00',1433,82358,6.63,4.07,245000.00,97,278,'讲解','第 7 件商品讲解',NULL),
(203,'2026-11-07 20:25:00',1380,83436,6.76,3.50,245000.00,142,286,NULL,NULL,NULL),
(203,'2026-11-07 20:26:00',1276,84576,6.26,3.66,245000.00,65,185,NULL,NULL,NULL),
(203,'2026-11-07 20:27:00',1271,85470,6.61,4.05,245000.00,84,188,NULL,NULL,NULL),
(203,'2026-11-07 20:28:00',1159,86429,6.86,3.71,245000.00,95,208,NULL,NULL,NULL),
(203,'2026-11-07 20:29:00',1093,87317,6.02,3.81,245000.00,118,139,NULL,NULL,NULL),
(203,'2026-11-07 20:30:00',1028,87967,6.50,3.56,245000.00,62,172,NULL,NULL,NULL),
(203,'2026-11-07 20:31:00',966,88617,6.69,4.05,245000.00,88,163,NULL,NULL,NULL),
(203,'2026-11-07 20:32:00',961,89455,6.60,3.43,245000.00,65,166,NULL,NULL,NULL),
(203,'2026-11-07 20:33:00',853,89927,6.03,4.15,245000.00,49,119,NULL,NULL,NULL),
(203,'2026-11-07 20:34:00',813,90391,6.96,3.80,245000.00,53,173,NULL,NULL,NULL),
(203,'2026-11-07 20:35:00',747,91034,7.04,3.97,245000.00,56,155,NULL,NULL,NULL),
(203,'2026-11-07 20:36:00',759,91697,6.91,3.56,245000.00,69,117,NULL,NULL,NULL),
(203,'2026-11-07 20:37:00',634,92134,6.34,3.56,245000.00,35,125,'讲解','第 8 件商品讲解',NULL),
(203,'2026-11-07 20:38:00',634,92571,6.18,3.55,245000.00,32,81,NULL,NULL,NULL),
(203,'2026-11-07 20:39:00',612,92918,6.92,3.92,245000.00,63,80,NULL,NULL,NULL),
(203,'2026-11-07 20:40:00',532,93381,6.60,3.66,245000.00,53,101,NULL,NULL,NULL),
(203,'2026-11-07 20:41:00',454,93709,6.40,3.73,245000.00,24,65,NULL,NULL,NULL),
(203,'2026-11-07 20:42:00',433,94092,6.10,3.93,245000.00,39,62,NULL,NULL,NULL),
(203,'2026-11-07 20:43:00',457,94359,6.99,4.01,245000.00,50,72,NULL,NULL,NULL),
(203,'2026-11-07 20:44:00',366,94586,6.56,3.83,245000.00,25,67,'上架','海苔脆秒杀',NULL),
(203,'2026-11-07 20:45:00',422,94838,6.21,4.08,245000.00,46,82,NULL,NULL,NULL),
(203,'2026-11-07 20:46:00',340,95088,6.32,3.89,245000.00,36,46,NULL,NULL,NULL),
(203,'2026-11-07 20:47:00',347,95315,6.87,3.65,245000.00,35,50,NULL,NULL,NULL),
(203,'2026-11-07 20:48:00',364,95608,7.05,3.60,245000.00,18,72,NULL,NULL,NULL),
(203,'2026-11-07 20:49:00',394,95933,6.65,4.09,245000.00,37,77,NULL,NULL,NULL),
(203,'2026-11-07 20:50:00',322,96219,6.94,3.69,245000.00,22,40,'讲解','第 9 件商品讲解',NULL),
(203,'2026-11-07 20:51:00',333,96504,6.56,3.95,245000.00,18,43,NULL,NULL,NULL),
(203,'2026-11-07 20:52:00',409,96819,6.45,3.55,245000.00,23,62,NULL,NULL,NULL),
(203,'2026-11-07 20:53:00',417,97173,7.05,3.98,245000.00,42,78,NULL,NULL,NULL),
(203,'2026-11-07 20:54:00',439,97499,6.77,3.60,245000.00,31,80,NULL,NULL,NULL),
(203,'2026-11-07 20:55:00',426,97826,6.91,3.89,245000.00,34,59,NULL,NULL,NULL),
(203,'2026-11-07 20:56:00',476,98212,6.70,3.87,245000.00,51,71,NULL,NULL,NULL),
(203,'2026-11-07 20:57:00',558,98531,6.03,4.06,245000.00,31,67,NULL,NULL,NULL),
(203,'2026-11-07 20:58:00',573,98955,7.04,3.63,245000.00,48,76,NULL,NULL,NULL),
(203,'2026-11-07 20:59:00',549,99404,6.58,3.68,245000.00,51,69,NULL,NULL,NULL),
(203,'2026-11-07 21:00:00',608,99810,6.64,3.71,245000.00,32,79,NULL,NULL,NULL),
(204,'2026-10-23 19:00:00',650,370,6.47,4.23,1476.01,43,112,NULL,NULL,NULL),
(204,'2026-10-23 19:01:00',715,771,6.63,3.88,3162.93,48,111,NULL,NULL,NULL),
(204,'2026-10-23 19:02:00',782,1207,7.36,4.11,4727.75,57,123,NULL,NULL,NULL),
(204,'2026-10-23 19:03:00',781,1652,6.66,3.68,6918.16,39,160,NULL,NULL,NULL),
(204,'2026-10-23 19:04:00',888,2433,7.01,3.78,8979.64,86,170,NULL,NULL,NULL),
(204,'2026-10-23 19:05:00',904,3087,6.80,4.22,11173.02,93,109,NULL,NULL,NULL),
(204,'2026-10-23 19:06:00',942,3852,6.94,3.96,12892.63,64,143,'讲解','第 1 件商品讲解',NULL),
(204,'2026-10-23 19:07:00',1049,4749,6.57,3.57,14577.57,75,185,NULL,NULL,NULL),
(204,'2026-10-23 19:08:00',1049,5359,7.09,3.84,16702.26,54,198,NULL,NULL,NULL),
(204,'2026-10-23 19:09:00',1164,6108,6.66,3.67,18918.94,66,188,NULL,NULL,NULL),
(204,'2026-10-23 19:10:00',1120,7080,6.49,3.71,21355.92,107,147,NULL,NULL,NULL),
(204,'2026-10-23 19:11:00',1249,8178,6.76,4.04,23481.18,89,236,NULL,NULL,NULL),
(204,'2026-10-23 19:12:00',1258,9122,6.77,3.69,25639.66,70,222,NULL,NULL,NULL),
(204,'2026-10-23 19:13:00',1247,9856,6.44,4.17,27605.91,123,270,NULL,NULL,NULL),
(204,'2026-10-23 19:14:00',1326,10735,6.34,4.11,29864.30,120,238,NULL,NULL,NULL),
(204,'2026-10-23 19:15:00',1323,11479,6.66,3.99,32056.46,95,234,NULL,NULL,NULL),
(204,'2026-10-23 19:16:00',1375,12713,6.95,3.72,34165.61,107,191,NULL,NULL,NULL),
(204,'2026-10-23 19:17:00',1342,13620,6.94,3.72,36512.77,84,174,NULL,NULL,NULL),
(204,'2026-10-23 19:18:00',1447,14790,6.34,3.77,38707.73,135,315,'讲解','零食组合装',NULL),
(204,'2026-10-23 19:19:00',1393,15630,6.67,4.19,41584.24,123,240,'讲解','第 2 件商品讲解',NULL),
(204,'2026-10-23 19:20:00',1464,16815,6.56,4.17,44482.63,93,231,NULL,NULL,NULL),
(204,'2026-10-23 19:21:00',1429,17816,6.67,4.27,46896.87,106,307,NULL,NULL,NULL),
(204,'2026-10-23 19:22:00',1487,18872,7.17,4.02,49323.09,79,194,NULL,NULL,NULL),
(204,'2026-10-23 19:23:00',1412,19849,6.46,3.76,51993.81,99,217,NULL,NULL,NULL),
(204,'2026-10-23 19:24:00',1408,20991,6.93,3.98,54462.29,90,258,NULL,NULL,NULL),
(204,'2026-10-23 19:25:00',1444,21965,6.82,3.84,57320.54,99,192,NULL,NULL,NULL),
(204,'2026-10-23 19:26:00',1430,23161,7.20,3.77,60385.05,89,292,NULL,NULL,NULL),
(204,'2026-10-23 19:27:00',1426,24140,6.95,4.19,63511.07,89,293,NULL,NULL,NULL),
(204,'2026-10-23 19:28:00',1460,24961,7.10,4.06,66801.96,91,303,NULL,NULL,NULL),
(204,'2026-10-23 19:29:00',1409,26158,7.00,3.56,69480.55,79,244,NULL,NULL,NULL),
(204,'2026-10-23 19:30:00',1354,27321,6.59,3.92,72265.38,118,236,NULL,NULL,NULL),
(204,'2026-10-23 19:31:00',1380,28391,7.12,4.12,75564.31,146,269,NULL,NULL,NULL),
(204,'2026-10-23 19:32:00',1367,29584,6.98,4.24,78747.42,116,234,'讲解','第 3 件商品讲解',NULL),
(204,'2026-10-23 19:33:00',1336,30384,6.98,3.58,81792.65,126,174,NULL,NULL,NULL),
(204,'2026-10-23 19:34:00',1310,31307,6.83,3.78,85321.46,66,175,NULL,NULL,NULL),
(204,'2026-10-23 19:35:00',1309,32065,6.59,3.84,88456.06,78,192,NULL,NULL,NULL),
(204,'2026-10-23 19:36:00',1310,32914,7.05,4.12,91992.69,120,248,NULL,NULL,NULL),
(204,'2026-10-23 19:37:00',1366,33943,6.72,4.28,95384.85,119,260,NULL,NULL,NULL),
(204,'2026-10-23 19:38:00',1365,34999,7.28,3.94,98411.94,147,212,NULL,NULL,NULL),
(204,'2026-10-23 19:39:00',1304,36107,6.54,4.09,101729.70,86,175,NULL,NULL,NULL),
(204,'2026-10-23 19:40:00',1309,36872,6.72,3.81,105202.11,79,225,NULL,NULL,NULL),
(204,'2026-10-23 19:41:00',1299,37917,7.30,4.11,108732.55,124,276,NULL,NULL,NULL),
(204,'2026-10-23 19:42:00',1289,38788,6.73,3.94,112294.88,88,255,NULL,NULL,NULL),
(204,'2026-10-23 19:43:00',1298,39683,6.35,3.84,115888.00,119,226,NULL,NULL,NULL),
(204,'2026-10-23 19:44:00',1292,40603,6.86,3.62,119429.83,91,210,NULL,NULL,NULL),
(204,'2026-10-23 19:45:00',1378,41615,6.33,3.84,123017.03,114,176,'讲解','第 4 件商品讲解',NULL),
(204,'2026-10-23 19:46:00',1335,42384,6.31,4.05,126473.36,128,174,NULL,NULL,NULL),
(204,'2026-10-23 19:47:00',1352,43396,7.10,3.62,129619.76,94,178,NULL,NULL,NULL),
(204,'2026-10-23 19:48:00',1368,44162,6.92,3.75,133175.89,141,176,NULL,NULL,NULL),
(204,'2026-10-23 19:49:00',1399,45170,6.88,3.52,136534.11,93,261,NULL,NULL,NULL),
(204,'2026-10-23 19:50:00',1392,46410,6.86,3.68,139983.99,102,280,NULL,NULL,NULL),
(204,'2026-10-23 19:51:00',1474,47674,6.41,3.76,143426.40,138,283,NULL,NULL,NULL),
(204,'2026-10-23 19:52:00',1436,48540,7.17,3.88,146837.32,78,199,NULL,NULL,NULL),
(204,'2026-10-23 19:53:00',1562,49553,6.47,3.51,150307.88,103,270,NULL,NULL,NULL),
(204,'2026-10-23 19:54:00',1518,50750,6.99,3.56,153712.72,124,328,NULL,NULL,NULL),
(204,'2026-10-23 19:55:00',1544,51670,7.24,4.00,157002.37,154,259,NULL,NULL,NULL),
(204,'2026-10-23 19:56:00',1643,52964,6.59,3.64,160649.81,107,258,NULL,NULL,NULL),
(204,'2026-10-23 19:57:00',1646,54142,6.91,4.28,164287.54,152,266,NULL,NULL,NULL),
(204,'2026-10-23 19:58:00',1709,55336,6.94,4.07,167899.85,172,308,'讲解','第 5 件商品讲解',NULL),
(204,'2026-10-23 19:59:00',1690,56291,6.96,3.97,171474.99,136,306,NULL,NULL,NULL),
(204,'2026-10-23 20:00:00',1704,57252,7.27,4.15,175248.70,113,260,NULL,NULL,NULL),
(204,'2026-10-23 20:01:00',1765,58829,6.92,3.90,178703.65,159,280,NULL,NULL,NULL),
(204,'2026-10-23 20:02:00',1785,60137,6.52,3.59,182074.80,138,391,NULL,NULL,NULL),
(204,'2026-10-23 20:03:00',1801,61514,6.98,3.81,185974.47,119,289,NULL,NULL,NULL),
(204,'2026-10-23 20:04:00',1839,62564,7.19,4.22,189681.74,182,371,NULL,NULL,NULL),
(204,'2026-10-23 20:05:00',1892,63876,7.21,3.55,192954.33,172,278,NULL,NULL,NULL),
(204,'2026-10-23 20:06:00',1943,65614,7.08,3.97,196359.04,191,420,NULL,NULL,NULL),
(204,'2026-10-23 20:07:00',1889,66772,6.55,4.14,200211.85,100,343,NULL,NULL,NULL),
(204,'2026-10-23 20:08:00',1952,67870,6.39,3.62,203950.20,196,331,NULL,NULL,NULL),
(204,'2026-10-23 20:09:00',1903,69526,7.32,4.29,207318.23,121,353,NULL,NULL,NULL),
(204,'2026-10-23 20:10:00',1953,71070,6.76,3.53,210772.76,212,356,NULL,NULL,NULL),
(204,'2026-10-23 20:11:00',1970,72699,6.84,3.75,214117.06,184,243,'讲解','第 6 件商品讲解',NULL),
(204,'2026-10-23 20:12:00',1917,73766,6.67,3.50,217313.22,201,362,NULL,NULL,NULL),
(204,'2026-10-23 20:13:00',1902,75224,6.94,3.59,220558.47,187,255,NULL,NULL,NULL),
(204,'2026-10-23 20:14:00',1868,76578,7.09,3.89,223684.80,196,233,'上架','满减机制',NULL),
(204,'2026-10-23 20:15:00',1874,78158,6.76,3.66,227127.51,105,303,NULL,NULL,NULL),
(204,'2026-10-23 20:16:00',1852,79560,7.23,3.70,230714.30,131,335,NULL,NULL,NULL),
(204,'2026-10-23 20:17:00',1812,81113,6.37,3.86,233770.01,92,275,NULL,NULL,NULL),
(204,'2026-10-23 20:18:00',1848,82275,6.76,3.56,237253.76,152,354,NULL,NULL,NULL),
(204,'2026-10-23 20:19:00',1730,83706,6.77,3.89,240583.38,166,308,NULL,NULL,NULL),
(204,'2026-10-23 20:20:00',1692,84687,6.60,3.84,243906.37,152,368,NULL,NULL,NULL),
(204,'2026-10-23 20:21:00',1683,85672,6.84,3.55,247373.84,145,265,NULL,NULL,NULL),
(204,'2026-10-23 20:22:00',1597,86808,7.22,4.22,250916.90,96,271,NULL,NULL,NULL),
(204,'2026-10-23 20:23:00',1579,88124,6.33,3.93,254044.34,127,302,NULL,NULL,NULL),
(204,'2026-10-23 20:24:00',1564,89509,7.16,4.09,257531.09,162,303,'讲解','第 7 件商品讲解',NULL),
(204,'2026-10-23 20:25:00',1506,90422,6.76,4.29,258000.00,137,228,NULL,NULL,NULL),
(204,'2026-10-23 20:26:00',1404,91321,6.40,4.27,258000.00,95,213,NULL,NULL,NULL),
(204,'2026-10-23 20:27:00',1302,92089,6.46,3.72,258000.00,88,281,NULL,NULL,NULL),
(204,'2026-10-23 20:28:00',1259,93084,6.68,4.16,258000.00,83,249,NULL,NULL,NULL),
(204,'2026-10-23 20:29:00',1199,94146,7.11,3.91,258000.00,70,219,NULL,NULL,NULL),
(204,'2026-10-23 20:30:00',1139,94967,7.22,3.64,258000.00,122,179,NULL,NULL,NULL),
(204,'2026-10-23 20:31:00',1110,95634,6.36,4.14,258000.00,89,198,NULL,NULL,NULL),
(204,'2026-10-23 20:32:00',1009,96195,6.55,3.53,258000.00,96,153,NULL,NULL,NULL),
(204,'2026-10-23 20:33:00',943,96826,6.60,3.97,258000.00,77,144,NULL,NULL,NULL),
(204,'2026-10-23 20:34:00',956,97534,6.56,3.97,258000.00,61,166,NULL,NULL,NULL),
(204,'2026-10-23 20:35:00',799,98115,7.19,4.22,258000.00,84,120,NULL,NULL,NULL),
(204,'2026-10-23 20:36:00',747,98712,7.00,3.81,258000.00,37,121,NULL,NULL,NULL),
(204,'2026-10-23 20:37:00',733,99127,7.16,3.88,258000.00,61,118,'讲解','第 8 件商品讲解',NULL),
(204,'2026-10-23 20:38:00',700,99576,7.39,3.80,258000.00,46,89,NULL,NULL,NULL),
(204,'2026-10-23 20:39:00',633,100005,6.51,3.69,258000.00,50,120,NULL,NULL,NULL),
(204,'2026-10-23 20:40:00',635,100439,6.43,4.25,258000.00,48,96,NULL,NULL,NULL),
(204,'2026-10-23 20:41:00',537,100744,6.54,3.58,258000.00,27,69,NULL,NULL,NULL),
(204,'2026-10-23 20:42:00',469,101159,6.66,3.96,258000.00,40,70,'讲解','欧包配料表',NULL),
(204,'2026-10-23 20:43:00',499,101551,7.37,3.68,258000.00,27,74,NULL,NULL,NULL),
(204,'2026-10-23 20:44:00',465,101871,6.86,3.71,258000.00,28,83,NULL,NULL,NULL),
(204,'2026-10-23 20:45:00',420,102151,6.31,4.20,258000.00,33,64,NULL,NULL,NULL),
(204,'2026-10-23 20:46:00',373,102466,7.22,3.75,258000.00,20,65,NULL,NULL,NULL),
(204,'2026-10-23 20:47:00',357,102766,7.12,4.21,258000.00,25,44,NULL,NULL,NULL),
(204,'2026-10-23 20:48:00',394,103117,7.01,3.70,258000.00,23,84,NULL,NULL,NULL),
(204,'2026-10-23 20:49:00',356,103437,6.80,4.01,258000.00,33,62,NULL,NULL,NULL),
(204,'2026-10-23 20:50:00',431,103720,7.18,4.08,258000.00,44,54,'讲解','第 9 件商品讲解',NULL),
(204,'2026-10-23 20:51:00',440,103973,6.78,4.03,258000.00,26,74,NULL,NULL,NULL),
(204,'2026-10-23 20:52:00',444,104257,6.86,4.29,258000.00,31,75,NULL,NULL,NULL),
(204,'2026-10-23 20:53:00',458,104571,7.14,3.72,258000.00,40,75,NULL,NULL,NULL),
(204,'2026-10-23 20:54:00',459,104904,7.17,3.78,258000.00,27,64,NULL,NULL,NULL),
(204,'2026-10-23 20:55:00',542,105338,7.18,4.21,258000.00,48,87,NULL,NULL,NULL),
(204,'2026-10-23 20:56:00',525,105704,6.49,3.74,258000.00,57,73,NULL,NULL,NULL),
(204,'2026-10-23 20:57:00',552,106148,6.64,3.60,258000.00,36,116,NULL,NULL,NULL),
(204,'2026-10-23 20:58:00',657,106623,7.01,3.63,258000.00,46,110,NULL,NULL,NULL),
(204,'2026-10-23 20:59:00',655,107011,7.30,3.89,258000.00,70,104,NULL,NULL,NULL),
(204,'2026-10-23 21:00:00',657,107550,7.16,4.10,258000.00,45,128,NULL,NULL,NULL),
(205,'2026-11-09 19:00:00',1135,902,8.18,5.17,2047.11,97,145,NULL,NULL,NULL),
(205,'2026-11-09 19:01:00',1187,1637,8.61,4.77,4354.67,88,247,NULL,NULL,NULL),
(205,'2026-11-09 19:02:00',1225,2389,7.99,4.59,6383.05,99,259,NULL,NULL,NULL),
(205,'2026-11-09 19:03:00',1253,3426,8.63,5.01,8627.94,98,162,NULL,NULL,NULL),
(205,'2026-11-09 19:04:00',1363,4526,7.93,4.63,10849.93,132,183,NULL,NULL,NULL),
(205,'2026-11-09 19:05:00',1358,5638,8.67,5.27,13493.35,137,294,NULL,NULL,NULL),
(205,'2026-11-09 19:06:00',1474,6746,8.40,4.62,15777.51,75,255,'讲解','第 1 件商品讲解',NULL),
(205,'2026-11-09 19:07:00',1512,7994,8.49,5.04,18697.82,153,284,NULL,NULL,NULL),
(205,'2026-11-09 19:08:00',1634,9072,7.96,5.27,21298.89,111,304,NULL,NULL,NULL),
(205,'2026-11-09 19:09:00',1623,10063,8.41,5.13,24146.66,161,230,NULL,NULL,NULL),
(205,'2026-11-09 19:10:00',1755,11457,8.08,4.72,27051.22,156,321,NULL,NULL,NULL),
(205,'2026-11-09 19:11:00',1727,12607,8.59,4.55,29749.24,182,326,NULL,NULL,NULL),
(205,'2026-11-09 19:12:00',1855,14260,8.86,4.89,32928.13,136,348,NULL,NULL,NULL),
(205,'2026-11-09 19:13:00',1841,15571,8.21,5.15,35825.66,164,276,NULL,NULL,NULL),
(205,'2026-11-09 19:14:00',1958,16802,8.75,4.65,38527.07,128,307,'讲解','大衣版型讲解',NULL),
(205,'2026-11-09 19:15:00',2028,18458,8.02,4.70,41369.81,126,440,NULL,NULL,NULL),
(205,'2026-11-09 19:16:00',2054,19685,8.71,5.30,44225.34,119,426,NULL,NULL,NULL),
(205,'2026-11-09 19:17:00',2089,20979,8.04,5.21,47535.10,118,429,NULL,NULL,NULL),
(205,'2026-11-09 19:18:00',2141,22257,8.83,5.23,50487.88,195,323,NULL,NULL,NULL),
(205,'2026-11-09 19:19:00',2163,23878,8.80,5.05,53377.98,183,461,'讲解','第 2 件商品讲解',NULL),
(205,'2026-11-09 19:20:00',2186,25255,8.72,5.27,56255.63,134,354,NULL,NULL,NULL),
(205,'2026-11-09 19:21:00',2154,27086,7.84,4.62,59079.57,129,415,NULL,NULL,NULL),
(205,'2026-11-09 19:22:00',2255,28706,8.21,5.06,62708.64,156,378,NULL,NULL,NULL),
(205,'2026-11-09 19:23:00',2219,29996,8.35,4.97,65501.44,211,370,NULL,NULL,NULL),
(205,'2026-11-09 19:24:00',2276,31445,8.86,5.13,68988.44,214,378,NULL,NULL,NULL),
(205,'2026-11-09 19:25:00',2235,33191,8.40,5.04,72487.49,128,342,NULL,NULL,NULL),
(205,'2026-11-09 19:26:00',2292,34866,7.85,4.51,75587.72,163,476,NULL,NULL,NULL),
(205,'2026-11-09 19:27:00',2299,36185,7.83,5.06,79054.03,134,305,NULL,NULL,NULL),
(205,'2026-11-09 19:28:00',2304,37643,8.09,4.67,82063.54,183,442,NULL,NULL,NULL),
(205,'2026-11-09 19:29:00',2262,38897,7.89,4.54,85656.84,218,315,NULL,NULL,NULL),
(205,'2026-11-09 19:30:00',2259,40311,8.88,4.61,89562.51,132,408,NULL,NULL,NULL),
(205,'2026-11-09 19:31:00',2326,41906,8.62,4.78,92715.90,123,438,NULL,NULL,NULL),
(205,'2026-11-09 19:32:00',2290,43817,8.20,4.79,96645.17,144,477,'讲解','第 3 件商品讲解',NULL),
(205,'2026-11-09 19:33:00',2295,45512,8.52,4.62,100406.47,114,400,NULL,NULL,NULL),
(205,'2026-11-09 19:34:00',2315,46855,8.70,5.16,103796.84,244,395,NULL,NULL,NULL),
(205,'2026-11-09 19:35:00',2247,48839,8.83,4.61,107687.31,182,311,NULL,NULL,NULL),
(205,'2026-11-09 19:36:00',2208,50319,8.36,4.64,111272.80,178,305,NULL,NULL,NULL),
(205,'2026-11-09 19:37:00',2227,51769,8.89,5.13,114992.65,170,374,NULL,NULL,NULL),
(205,'2026-11-09 19:38:00',2169,53471,8.87,5.11,118523.68,112,390,NULL,NULL,NULL),
(205,'2026-11-09 19:39:00',2232,54923,7.91,4.66,122010.52,239,378,NULL,NULL,NULL),
(205,'2026-11-09 19:40:00',2198,56854,8.15,4.51,125545.71,212,476,NULL,NULL,NULL),
(205,'2026-11-09 19:41:00',2184,58533,8.88,5.04,129345.08,204,351,NULL,NULL,NULL),
(205,'2026-11-09 19:42:00',2199,59770,8.18,4.62,132969.31,144,330,NULL,NULL,NULL),
(205,'2026-11-09 19:43:00',2176,61559,8.88,5.10,137125.59,142,351,NULL,NULL,NULL),
(205,'2026-11-09 19:44:00',2086,63265,8.28,4.94,141237.08,177,457,NULL,NULL,NULL),
(205,'2026-11-09 19:45:00',2162,64865,8.57,5.00,145713.26,126,329,'讲解','第 4 件商品讲解',NULL),
(205,'2026-11-09 19:46:00',2112,66746,8.12,5.22,149973.35,179,445,'预警','材质表述含糊',NULL),
(205,'2026-11-09 19:47:00',2111,68408,8.13,5.09,154400.94,224,345,NULL,NULL,NULL),
(205,'2026-11-09 19:48:00',2074,69790,7.87,5.24,158214.28,149,445,NULL,NULL,NULL),
(205,'2026-11-09 19:49:00',2113,71232,8.34,4.86,162786.21,128,397,NULL,NULL,NULL),
(205,'2026-11-09 19:50:00',2123,72657,8.56,4.88,166891.67,178,399,NULL,NULL,NULL),
(205,'2026-11-09 19:51:00',2055,74126,8.83,4.68,171191.43,186,415,NULL,NULL,NULL),
(205,'2026-11-09 19:52:00',2055,75861,8.57,5.11,175413.15,211,270,NULL,NULL,NULL),
(205,'2026-11-09 19:53:00',2085,77026,8.04,4.87,179548.62,202,285,NULL,NULL,NULL),
(205,'2026-11-09 19:54:00',2133,78730,8.77,4.75,183595.69,197,334,NULL,NULL,NULL),
(205,'2026-11-09 19:55:00',2075,79963,8.81,4.64,188259.36,145,424,NULL,NULL,NULL),
(205,'2026-11-09 19:56:00',2089,81206,8.44,4.81,193111.29,166,439,NULL,NULL,NULL),
(205,'2026-11-09 19:57:00',2140,83031,7.99,5.05,197391.70,154,354,NULL,NULL,NULL),
(205,'2026-11-09 19:58:00',2153,84541,8.51,4.90,201778.29,118,354,'讲解','第 5 件商品讲解',NULL),
(205,'2026-11-09 19:59:00',2132,85763,7.97,4.97,205864.81,154,268,NULL,NULL,NULL),
(205,'2026-11-09 20:00:00',2179,87575,8.29,4.80,210534.55,239,331,NULL,NULL,NULL),
(205,'2026-11-09 20:01:00',2239,89029,8.63,4.54,215196.43,163,453,NULL,NULL,NULL),
(205,'2026-11-09 20:02:00',2278,90560,8.41,5.08,219760.96,165,441,NULL,NULL,NULL),
(205,'2026-11-09 20:03:00',2257,92250,8.45,4.66,224387.44,121,311,NULL,NULL,NULL),
(205,'2026-11-09 20:04:00',2357,93826,8.73,4.59,228514.92,135,292,NULL,NULL,NULL),
(205,'2026-11-09 20:05:00',2381,95480,7.86,4.81,233177.58,220,313,NULL,NULL,NULL),
(205,'2026-11-09 20:06:00',2373,97544,7.89,4.65,237424.39,237,359,NULL,NULL,NULL),
(205,'2026-11-09 20:07:00',2446,99551,7.95,5.12,241533.53,126,325,NULL,NULL,NULL),
(205,'2026-11-09 20:08:00',2435,101331,8.32,4.51,246549.39,187,361,NULL,NULL,NULL),
(205,'2026-11-09 20:09:00',2541,103362,8.69,5.18,251084.36,205,527,NULL,NULL,NULL),
(205,'2026-11-09 20:10:00',2530,104935,8.45,5.25,255640.25,162,341,NULL,NULL,NULL),
(205,'2026-11-09 20:11:00',2564,106519,8.25,4.85,259743.36,266,398,'讲解','第 6 件商品讲解',NULL),
(205,'2026-11-09 20:12:00',2662,108817,8.33,4.91,264095.27,212,489,NULL,NULL,NULL),
(205,'2026-11-09 20:13:00',2683,110722,8.90,4.66,268892.08,174,464,NULL,NULL,NULL),
(205,'2026-11-09 20:14:00',2756,113024,8.60,4.84,273429.63,208,516,NULL,NULL,NULL),
(205,'2026-11-09 20:15:00',2797,115490,7.83,4.87,278400.08,155,596,NULL,NULL,NULL),
(205,'2026-11-09 20:16:00',2801,117464,8.02,4.83,282616.97,276,586,NULL,NULL,NULL),
(205,'2026-11-09 20:17:00',2890,119460,8.41,4.89,286956.68,179,356,NULL,NULL,NULL),
(205,'2026-11-09 20:18:00',2904,121190,8.34,5.06,291349.68,174,366,'上架','半裙链接',NULL),
(205,'2026-11-09 20:19:00',2895,123367,8.08,5.29,296172.79,259,489,NULL,NULL,NULL),
(205,'2026-11-09 20:20:00',2924,125441,8.85,5.01,300674.29,229,480,NULL,NULL,NULL),
(205,'2026-11-09 20:21:00',2968,127297,7.85,5.01,305002.85,178,497,NULL,NULL,NULL),
(205,'2026-11-09 20:22:00',2976,129075,8.01,4.76,309483.29,197,615,NULL,NULL,NULL),
(205,'2026-11-09 20:23:00',3039,131459,8.06,5.11,313842.71,216,482,NULL,NULL,NULL),
(205,'2026-11-09 20:24:00',3011,133131,8.83,4.61,317911.75,264,385,'讲解','第 7 件商品讲解',NULL),
(205,'2026-11-09 20:25:00',3015,135694,8.84,4.60,322375.41,215,566,NULL,NULL,NULL),
(205,'2026-11-09 20:26:00',3021,137898,8.20,5.27,326781.46,175,392,NULL,NULL,NULL),
(205,'2026-11-09 20:27:00',3058,140443,8.80,4.59,331492.18,210,419,NULL,NULL,NULL),
(205,'2026-11-09 20:28:00',3100,142213,8.32,4.90,336061.40,256,663,NULL,NULL,NULL),
(205,'2026-11-09 20:29:00',3046,143927,8.21,5.13,340147.09,229,507,NULL,NULL,NULL),
(205,'2026-11-09 20:30:00',3110,146038,8.10,4.56,344161.72,173,577,NULL,NULL,NULL),
(205,'2026-11-09 20:31:00',3110,148103,8.60,5.29,348591.61,225,444,NULL,NULL,NULL),
(205,'2026-11-09 20:32:00',3095,150198,7.97,5.08,353173.22,182,592,NULL,NULL,NULL),
(205,'2026-11-09 20:33:00',3008,152281,8.87,5.27,357828.58,190,553,NULL,NULL,NULL),
(205,'2026-11-09 20:34:00',2994,154065,8.29,5.09,362283.90,151,641,NULL,NULL,NULL),
(205,'2026-11-09 20:35:00',2936,156251,8.17,4.70,366417.01,156,401,NULL,NULL,NULL),
(205,'2026-11-09 20:36:00',2919,158319,8.19,4.85,370935.69,167,371,NULL,NULL,NULL),
(205,'2026-11-09 20:37:00',2894,159918,8.13,4.65,375440.10,290,448,'讲解','第 8 件商品讲解',NULL),
(205,'2026-11-09 20:38:00',2820,161477,8.63,5.27,379303.82,284,395,NULL,NULL,NULL),
(205,'2026-11-09 20:39:00',2783,163068,8.51,5.30,383834.15,266,344,NULL,NULL,NULL),
(205,'2026-11-09 20:40:00',2734,165325,8.15,4.90,388551.10,225,476,'违规','限时用语不规范',NULL),
(205,'2026-11-09 20:41:00',2666,167565,8.51,4.73,392870.35,260,332,NULL,NULL,NULL),
(205,'2026-11-09 20:42:00',2681,169586,8.89,4.99,397258.72,170,469,NULL,NULL,NULL),
(205,'2026-11-09 20:43:00',2615,171450,7.87,4.52,401681.74,202,373,NULL,NULL,NULL),
(205,'2026-11-09 20:44:00',2550,172913,8.56,4.91,405606.80,265,474,NULL,NULL,NULL),
(205,'2026-11-09 20:45:00',2444,174788,8.28,4.86,409284.51,211,529,NULL,NULL,NULL),
(205,'2026-11-09 20:46:00',2375,176400,8.60,5.07,410000.00,234,356,NULL,NULL,NULL),
(205,'2026-11-09 20:47:00',2326,178345,8.78,5.25,410000.00,206,340,NULL,NULL,NULL),
(205,'2026-11-09 20:48:00',2190,179912,8.62,4.69,410000.00,238,302,NULL,NULL,NULL),
(205,'2026-11-09 20:49:00',2083,181724,8.23,5.01,410000.00,116,456,NULL,NULL,NULL),
(205,'2026-11-09 20:50:00',2059,182982,8.62,4.80,410000.00,219,370,'讲解','第 9 件商品讲解',NULL),
(205,'2026-11-09 20:51:00',1987,184717,8.43,4.68,410000.00,175,416,NULL,NULL,NULL),
(205,'2026-11-09 20:52:00',1877,186236,8.37,5.11,410000.00,149,285,NULL,NULL,NULL),
(205,'2026-11-09 20:53:00',1786,187513,8.74,4.74,410000.00,114,375,NULL,NULL,NULL),
(205,'2026-11-09 20:54:00',1771,188703,8.43,4.99,410000.00,136,290,NULL,NULL,NULL),
(205,'2026-11-09 20:55:00',1677,190171,7.87,4.82,410000.00,150,259,NULL,NULL,NULL),
(205,'2026-11-09 20:56:00',1597,191580,8.70,5.26,410000.00,82,344,NULL,NULL,NULL),
(205,'2026-11-09 20:57:00',1505,192575,8.16,4.79,410000.00,123,198,NULL,NULL,NULL),
(205,'2026-11-09 20:58:00',1405,193368,8.50,4.71,410000.00,82,187,NULL,NULL,NULL),
(205,'2026-11-09 20:59:00',1373,194596,8.59,5.27,410000.00,124,294,NULL,NULL,NULL),
(205,'2026-11-09 21:00:00',1235,195536,8.57,4.78,410000.00,125,161,NULL,NULL,NULL),
(205,'2026-11-09 21:01:00',1175,196287,7.83,5.12,410000.00,73,170,NULL,NULL,NULL),
(205,'2026-11-09 21:02:00',1088,197137,8.03,4.85,410000.00,64,186,NULL,NULL,NULL),
(205,'2026-11-09 21:03:00',1085,197884,8.35,4.69,410000.00,115,180,'讲解','第 10 件商品讲解',NULL),
(205,'2026-11-09 21:04:00',1014,198689,7.94,4.53,410000.00,63,158,NULL,NULL,NULL),
(205,'2026-11-09 21:05:00',936,199319,8.08,4.58,410000.00,61,171,NULL,NULL,NULL),
(205,'2026-11-09 21:06:00',869,199992,8.82,5.00,410000.00,63,110,NULL,NULL,NULL),
(205,'2026-11-09 21:07:00',805,200571,8.67,5.19,410000.00,62,110,NULL,NULL,NULL),
(205,'2026-11-09 21:08:00',821,201160,7.90,4.65,410000.00,46,101,NULL,NULL,NULL),
(205,'2026-11-09 21:09:00',763,201789,8.52,4.75,410000.00,43,113,NULL,NULL,NULL),
(205,'2026-11-09 21:10:00',675,202218,8.80,5.06,410000.00,50,124,NULL,NULL,NULL),
(205,'2026-11-09 21:11:00',666,202769,8.18,4.65,410000.00,51,128,NULL,NULL,NULL),
(205,'2026-11-09 21:12:00',685,203182,8.34,5.21,410000.00,53,102,NULL,NULL,NULL),
(205,'2026-11-09 21:13:00',671,203565,8.46,4.87,410000.00,49,132,NULL,NULL,NULL),
(205,'2026-11-09 21:14:00',581,203989,8.36,4.83,410000.00,36,106,NULL,NULL,NULL),
(205,'2026-11-09 21:15:00',607,204332,8.11,4.96,410000.00,34,81,NULL,NULL,NULL),
(205,'2026-11-09 21:16:00',652,204773,8.44,4.58,410000.00,64,120,'讲解','第 11 件商品讲解',NULL),
(205,'2026-11-09 21:17:00',643,205152,8.06,4.94,410000.00,45,81,NULL,NULL,NULL),
(205,'2026-11-09 21:18:00',577,205612,8.89,4.74,410000.00,34,100,NULL,NULL,NULL),
(205,'2026-11-09 21:19:00',656,206046,8.73,4.63,410000.00,33,132,NULL,NULL,NULL),
(205,'2026-11-09 21:20:00',699,206516,8.59,5.05,410000.00,76,151,NULL,NULL,NULL),
(205,'2026-11-09 21:21:00',656,207082,8.51,5.09,410000.00,37,116,NULL,NULL,NULL),
(205,'2026-11-09 21:22:00',767,207697,8.15,4.80,410000.00,67,147,NULL,NULL,NULL),
(205,'2026-11-09 21:23:00',769,208270,8.00,5.20,410000.00,52,96,NULL,NULL,NULL),
(205,'2026-11-09 21:24:00',806,208791,8.20,4.74,410000.00,60,107,NULL,NULL,NULL),
(205,'2026-11-09 21:25:00',871,209340,8.60,4.78,410000.00,88,183,NULL,NULL,NULL),
(205,'2026-11-09 21:26:00',863,209882,8.44,4.85,410000.00,73,165,NULL,NULL,NULL),
(205,'2026-11-09 21:27:00',915,210413,8.80,4.60,410000.00,80,120,NULL,NULL,NULL),
(205,'2026-11-09 21:28:00',1013,211119,8.65,5.13,410000.00,82,199,NULL,NULL,NULL),
(205,'2026-11-09 21:29:00',1001,211738,7.93,5.21,410000.00,90,147,'讲解','第 12 件商品讲解',NULL),
(205,'2026-11-09 21:30:00',1038,212588,7.86,5.25,410000.00,112,126,NULL,NULL,NULL),
(206,'2026-10-24 19:00:00',867,604,7.30,4.75,1442.51,85,124,NULL,NULL,NULL),
(206,'2026-10-24 19:01:00',995,1281,7.43,4.74,2783.55,83,132,NULL,NULL,NULL),
(206,'2026-10-24 19:02:00',996,1922,7.76,4.72,4087.81,69,145,NULL,NULL,NULL),
(206,'2026-10-24 19:03:00',1107,2614,7.76,4.27,5650.53,90,229,NULL,NULL,NULL),
(206,'2026-10-24 19:04:00',1078,3448,7.28,4.73,7024.41,115,164,NULL,NULL,NULL),
(206,'2026-10-24 19:05:00',1145,4358,7.06,4.65,8503.70,84,148,NULL,NULL,NULL),
(206,'2026-10-24 19:06:00',1182,5255,7.72,4.31,10175.68,71,155,'讲解','第 1 件商品讲解',NULL),
(206,'2026-10-24 19:07:00',1252,6171,7.29,4.49,12007.56,70,256,NULL,NULL,NULL),
(206,'2026-10-24 19:08:00',1328,7302,7.91,4.67,13535.70,104,248,NULL,NULL,NULL),
(206,'2026-10-24 19:09:00',1427,8400,7.01,4.21,15372.52,82,245,NULL,NULL,NULL),
(206,'2026-10-24 19:10:00',1390,9193,7.33,4.63,17152.16,87,183,NULL,NULL,NULL),
(206,'2026-10-24 19:11:00',1443,10306,7.80,4.30,18945.73,100,178,NULL,NULL,NULL),
(206,'2026-10-24 19:12:00',1500,11579,7.64,4.71,20741.98,100,268,NULL,NULL,NULL),
(206,'2026-10-24 19:13:00',1590,12986,7.19,4.21,22862.75,109,324,NULL,NULL,NULL),
(206,'2026-10-24 19:14:00',1656,13957,8.09,4.89,24765.95,167,302,NULL,NULL,NULL),
(206,'2026-10-24 19:15:00',1668,15280,7.39,4.30,27189.49,141,287,NULL,NULL,NULL),
(206,'2026-10-24 19:16:00',1694,16479,7.99,4.49,29662.22,106,248,'讲解','秋冬穿搭',NULL),
(206,'2026-10-24 19:17:00',1770,17519,7.01,4.85,31941.32,139,278,NULL,NULL,NULL),
(206,'2026-10-24 19:18:00',1804,19015,7.26,4.60,34384.96,158,350,NULL,NULL,NULL),
(206,'2026-10-24 19:19:00',1776,20100,8.08,4.61,36425.16,149,260,'讲解','第 2 件商品讲解',NULL),
(206,'2026-10-24 19:20:00',1834,21735,7.53,4.54,38545.49,94,371,NULL,NULL,NULL),
(206,'2026-10-24 19:21:00',1879,23341,7.76,4.33,41055.34,173,229,NULL,NULL,NULL),
(206,'2026-10-24 19:22:00',1898,24922,7.92,4.14,43366.10,203,337,NULL,NULL,NULL),
(206,'2026-10-24 19:23:00',1844,25964,7.59,4.49,45456.10,180,388,NULL,NULL,NULL),
(206,'2026-10-24 19:24:00',1868,27085,7.84,4.68,47771.08,115,272,NULL,NULL,NULL),
(206,'2026-10-24 19:25:00',1949,28774,7.46,4.70,50334.39,204,303,NULL,NULL,NULL),
(206,'2026-10-24 19:26:00',1895,30067,7.24,4.41,52840.05,163,250,NULL,NULL,NULL),
(206,'2026-10-24 19:27:00',1890,31555,8.06,4.43,55661.79,162,387,NULL,NULL,NULL),
(206,'2026-10-24 19:28:00',1941,33094,7.49,4.57,58195.04,100,342,NULL,NULL,NULL),
(206,'2026-10-24 19:29:00',1892,34463,7.65,4.64,61107.22,105,295,NULL,NULL,NULL),
(206,'2026-10-24 19:30:00',1974,36046,7.30,4.53,64043.26,105,324,NULL,NULL,NULL),
(206,'2026-10-24 19:31:00',1972,37641,8.03,4.30,66751.17,170,423,NULL,NULL,NULL),
(206,'2026-10-24 19:32:00',1893,38765,8.08,4.79,69606.84,115,355,'讲解','第 3 件商品讲解',NULL),
(206,'2026-10-24 19:33:00',1891,40086,7.85,4.15,72199.72,123,249,NULL,NULL,NULL),
(206,'2026-10-24 19:34:00',1927,41603,7.12,4.75,75064.11,163,348,NULL,NULL,NULL),
(206,'2026-10-24 19:35:00',1878,43064,7.07,4.88,77997.00,181,379,NULL,NULL,NULL),
(206,'2026-10-24 19:36:00',1879,44471,7.89,4.32,80839.64,201,374,NULL,NULL,NULL),
(206,'2026-10-24 19:37:00',1849,45890,7.56,4.71,83610.97,170,255,NULL,NULL,NULL),
(206,'2026-10-24 19:38:00',1839,47097,7.71,4.42,86626.85,182,401,NULL,NULL,NULL),
(206,'2026-10-24 19:39:00',1896,48471,7.48,4.28,89616.72,168,376,NULL,NULL,NULL),
(206,'2026-10-24 19:40:00',1847,49935,7.92,4.69,92786.02,172,387,NULL,NULL,NULL),
(206,'2026-10-24 19:41:00',1792,51103,7.86,4.55,95421.24,145,287,NULL,NULL,NULL),
(206,'2026-10-24 19:42:00',1760,52565,7.79,4.21,98294.98,171,337,NULL,NULL,NULL),
(206,'2026-10-24 19:43:00',1814,54055,7.25,4.50,101490.02,108,371,NULL,NULL,NULL),
(206,'2026-10-24 19:44:00',1788,55264,8.05,4.77,104206.60,122,305,NULL,NULL,NULL),
(206,'2026-10-24 19:45:00',1821,56800,8.04,4.11,107053.61,91,317,'讲解','第 4 件商品讲解',NULL),
(206,'2026-10-24 19:46:00',1725,57920,7.02,4.23,109932.20,163,256,NULL,NULL,NULL),
(206,'2026-10-24 19:47:00',1797,58922,7.15,4.89,112999.45,105,355,NULL,NULL,NULL),
(206,'2026-10-24 19:48:00',1739,60346,7.93,4.14,116258.83,102,281,NULL,NULL,NULL),
(206,'2026-10-24 19:49:00',1787,61377,7.60,4.63,119128.20,125,275,NULL,NULL,NULL),
(206,'2026-10-24 19:50:00',1787,62850,7.52,4.90,122112.15,176,305,NULL,NULL,NULL),
(206,'2026-10-24 19:51:00',1708,64085,7.00,4.38,125200.35,98,219,NULL,NULL,NULL),
(206,'2026-10-24 19:52:00',1774,65060,7.65,4.80,128679.63,113,216,NULL,NULL,NULL),
(206,'2026-10-24 19:53:00',1709,66182,7.91,4.80,131819.75,109,279,NULL,NULL,NULL),
(206,'2026-10-24 19:54:00',1801,67308,7.89,4.70,135085.63,104,283,NULL,NULL,NULL),
(206,'2026-10-24 19:55:00',1797,68529,7.27,4.82,138594.48,177,297,NULL,NULL,NULL),
(206,'2026-10-24 19:56:00',1780,69744,7.81,4.80,141784.10,175,288,NULL,NULL,NULL),
(206,'2026-10-24 19:57:00',1829,70763,7.95,4.35,145040.22,126,235,NULL,NULL,NULL),
(206,'2026-10-24 19:58:00',1848,71783,7.34,4.25,148017.12,150,384,'讲解','第 5 件商品讲解',NULL),
(206,'2026-10-24 19:59:00',1823,73286,7.98,4.71,151597.30,185,322,NULL,NULL,NULL),
(206,'2026-10-24 20:00:00',1816,74363,7.99,4.89,155049.51,135,242,'上架','同款配饰',NULL),
(206,'2026-10-24 20:01:00',1907,75538,7.16,4.69,158027.01,164,304,NULL,NULL,NULL),
(206,'2026-10-24 20:02:00',1921,76742,7.37,4.30,161537.14,196,257,NULL,NULL,NULL),
(206,'2026-10-24 20:03:00',1890,78110,7.47,4.90,164861.44,195,264,NULL,NULL,NULL),
(206,'2026-10-24 20:04:00',1944,79575,7.84,4.45,167923.85,180,359,NULL,NULL,NULL),
(206,'2026-10-24 20:05:00',1964,81331,7.69,4.68,170996.02,118,413,NULL,NULL,NULL),
(206,'2026-10-24 20:06:00',1989,82753,7.26,4.18,174008.92,201,246,NULL,NULL,NULL),
(206,'2026-10-24 20:07:00',1999,84223,7.40,4.44,177083.84,172,328,NULL,NULL,NULL),
(206,'2026-10-24 20:08:00',2108,85999,7.07,4.35,180378.09,140,357,NULL,NULL,NULL),
(206,'2026-10-24 20:09:00',2071,87727,7.95,4.28,183730.75,178,294,NULL,NULL,NULL),
(206,'2026-10-24 20:10:00',2103,89435,7.28,4.85,187287.82,139,367,NULL,NULL,NULL),
(206,'2026-10-24 20:11:00',2228,90703,7.27,4.38,190827.02,181,334,'讲解','第 6 件商品讲解',NULL),
(206,'2026-10-24 20:12:00',2188,92564,7.99,4.70,194515.24,222,397,NULL,NULL,NULL),
(206,'2026-10-24 20:13:00',2223,94120,7.16,4.54,197600.88,140,374,NULL,NULL,NULL),
(206,'2026-10-24 20:14:00',2243,95716,7.15,4.56,200619.41,148,425,NULL,NULL,NULL),
(206,'2026-10-24 20:15:00',2343,97190,7.29,4.29,204001.13,244,485,NULL,NULL,NULL),
(206,'2026-10-24 20:16:00',2394,99157,7.87,4.65,207230.18,257,385,NULL,NULL,NULL),
(206,'2026-10-24 20:17:00',2339,100547,7.65,4.31,210731.18,182,286,NULL,NULL,NULL),
(206,'2026-10-24 20:18:00',2435,102161,8.02,4.73,213973.60,164,525,NULL,NULL,NULL),
(206,'2026-10-24 20:19:00',2411,104224,7.27,4.14,217383.09,221,367,NULL,NULL,NULL),
(206,'2026-10-24 20:20:00',2451,106062,7.35,4.42,220833.58,131,371,NULL,NULL,NULL),
(206,'2026-10-24 20:21:00',2509,107976,8.04,4.22,224068.59,140,346,NULL,NULL,NULL),
(206,'2026-10-24 20:22:00',2506,109557,7.32,4.42,227628.50,246,546,NULL,NULL,NULL),
(206,'2026-10-24 20:23:00',2519,111594,7.68,4.79,231074.22,266,513,NULL,NULL,NULL),
(206,'2026-10-24 20:24:00',2512,113129,7.17,4.78,234264.82,136,544,'讲解','第 7 件商品讲解',NULL),
(206,'2026-10-24 20:25:00',2563,114613,8.06,4.68,237562.89,201,458,NULL,NULL,NULL),
(206,'2026-10-24 20:26:00',2554,116192,7.44,4.89,240755.77,132,526,NULL,NULL,NULL),
(206,'2026-10-24 20:27:00',2560,117762,7.21,4.52,244010.83,172,422,NULL,NULL,NULL),
(206,'2026-10-24 20:28:00',2631,120070,7.82,4.47,247176.23,255,574,NULL,NULL,NULL),
(206,'2026-10-24 20:29:00',2582,121906,7.34,4.65,250795.68,186,480,NULL,NULL,NULL),
(206,'2026-10-24 20:30:00',2553,123740,7.58,4.79,254327.70,256,315,NULL,NULL,NULL),
(206,'2026-10-24 20:31:00',2540,126003,7.88,4.41,257767.04,245,543,NULL,NULL,NULL),
(206,'2026-10-24 20:32:00',2555,127611,7.42,4.88,260955.07,224,375,NULL,NULL,NULL),
(206,'2026-10-24 20:33:00',2580,129754,7.52,4.82,264312.04,203,387,NULL,NULL,NULL),
(206,'2026-10-24 20:34:00',2566,131270,7.73,4.72,267538.87,184,440,NULL,NULL,NULL),
(206,'2026-10-24 20:35:00',2503,133203,7.70,4.47,270824.92,248,404,NULL,NULL,NULL),
(206,'2026-10-24 20:36:00',2506,135351,7.40,4.80,274186.60,192,376,NULL,NULL,NULL),
(206,'2026-10-24 20:37:00',2417,137521,7.39,4.40,277451.63,258,413,'讲解','第 8 件商品讲解',NULL),
(206,'2026-10-24 20:38:00',2419,139662,7.02,4.70,280931.77,172,439,'讲解','尺码建议',NULL),
(206,'2026-10-24 20:39:00',2345,141070,7.33,4.24,283948.54,155,420,NULL,NULL,NULL),
(206,'2026-10-24 20:40:00',2273,142938,7.22,4.22,286811.53,171,392,NULL,NULL,NULL),
(206,'2026-10-24 20:41:00',2213,144415,7.77,4.88,289636.80,171,347,NULL,NULL,NULL),
(206,'2026-10-24 20:42:00',2181,145630,8.01,4.21,292563.89,200,307,NULL,NULL,NULL),
(206,'2026-10-24 20:43:00',2175,146976,7.49,4.11,295898.60,219,292,NULL,NULL,NULL),
(206,'2026-10-24 20:44:00',2107,148275,7.13,4.37,298806.34,165,439,NULL,NULL,NULL),
(206,'2026-10-24 20:45:00',2041,149516,7.93,4.75,300000.00,212,414,NULL,NULL,NULL),
(206,'2026-10-24 20:46:00',2016,151269,7.72,4.79,300000.00,117,342,NULL,NULL,NULL),
(206,'2026-10-24 20:47:00',1873,152359,7.21,4.76,300000.00,190,310,NULL,NULL,NULL),
(206,'2026-10-24 20:48:00',1875,153636,7.35,4.22,300000.00,122,308,NULL,NULL,NULL),
(206,'2026-10-24 20:49:00',1780,154620,7.08,4.90,300000.00,195,389,NULL,NULL,NULL),
(206,'2026-10-24 20:50:00',1682,155672,7.43,4.19,300000.00,162,290,'讲解','第 9 件商品讲解',NULL),
(206,'2026-10-24 20:51:00',1701,157040,7.79,4.27,300000.00,151,249,NULL,NULL,NULL),
(206,'2026-10-24 20:52:00',1585,158459,7.35,4.79,300000.00,91,313,NULL,NULL,NULL),
(206,'2026-10-24 20:53:00',1557,159812,7.78,4.48,300000.00,85,263,NULL,NULL,NULL),
(206,'2026-10-24 20:54:00',1476,161106,7.39,4.31,300000.00,105,199,NULL,NULL,NULL),
(206,'2026-10-24 20:55:00',1408,162321,7.37,4.47,300000.00,100,250,NULL,NULL,NULL),
(206,'2026-10-24 20:56:00',1335,163135,7.65,4.87,300000.00,72,291,NULL,NULL,NULL),
(206,'2026-10-24 20:57:00',1248,164180,8.09,4.54,300000.00,82,190,NULL,NULL,NULL),
(206,'2026-10-24 20:58:00',1171,164915,8.08,4.13,300000.00,118,238,NULL,NULL,NULL),
(206,'2026-10-24 20:59:00',1073,165700,7.40,4.30,300000.00,57,147,NULL,NULL,NULL),
(206,'2026-10-24 21:00:00',1101,166513,7.30,4.84,300000.00,107,207,NULL,NULL,NULL),
(206,'2026-10-24 21:01:00',968,167339,7.18,4.39,300000.00,77,192,NULL,NULL,NULL),
(206,'2026-10-24 21:02:00',966,167948,7.60,4.42,300000.00,54,121,NULL,NULL,NULL),
(206,'2026-10-24 21:03:00',864,168621,8.03,4.28,300000.00,64,174,'讲解','第 10 件商品讲解',NULL),
(206,'2026-10-24 21:04:00',834,169161,7.70,4.44,300000.00,91,173,NULL,NULL,NULL),
(206,'2026-10-24 21:05:00',761,169824,7.99,4.10,300000.00,72,116,NULL,NULL,NULL),
(206,'2026-10-24 21:06:00',786,170393,7.14,4.45,300000.00,57,154,NULL,NULL,NULL),
(206,'2026-10-24 21:07:00',644,170831,7.79,4.54,300000.00,45,137,NULL,NULL,NULL),
(206,'2026-10-24 21:08:00',660,171254,7.71,4.80,300000.00,46,92,NULL,NULL,NULL),
(206,'2026-10-24 21:09:00',607,171604,7.22,4.47,300000.00,53,117,NULL,NULL,NULL),
(206,'2026-10-24 21:10:00',609,172141,7.10,4.78,300000.00,51,103,NULL,NULL,NULL),
(206,'2026-10-24 21:11:00',533,172607,7.31,4.75,300000.00,41,114,NULL,NULL,NULL),
(206,'2026-10-24 21:12:00',521,172976,7.11,4.79,300000.00,55,89,NULL,NULL,NULL),
(206,'2026-10-24 21:13:00',528,173439,7.75,4.12,300000.00,41,87,NULL,NULL,NULL),
(206,'2026-10-24 21:14:00',535,173767,7.76,4.28,300000.00,32,103,NULL,NULL,NULL),
(206,'2026-10-24 21:15:00',535,174104,7.18,4.57,300000.00,49,73,NULL,NULL,NULL),
(206,'2026-10-24 21:16:00',475,174458,7.80,4.89,300000.00,25,98,'讲解','第 11 件商品讲解',NULL),
(206,'2026-10-24 21:17:00',545,174909,7.48,4.22,300000.00,35,90,NULL,NULL,NULL),
(206,'2026-10-24 21:18:00',513,175342,7.14,4.32,300000.00,32,73,NULL,NULL,NULL),
(206,'2026-10-24 21:19:00',511,175715,7.91,4.86,300000.00,36,65,NULL,NULL,NULL),
(206,'2026-10-24 21:20:00',519,176134,8.10,4.77,300000.00,54,73,NULL,NULL,NULL),
(206,'2026-10-24 21:21:00',542,176510,7.01,4.42,300000.00,52,66,NULL,NULL,NULL),
(206,'2026-10-24 21:22:00',623,176960,7.86,4.12,300000.00,38,129,NULL,NULL,NULL),
(206,'2026-10-24 21:23:00',653,177349,7.67,4.58,300000.00,70,122,NULL,NULL,NULL),
(206,'2026-10-24 21:24:00',699,177852,7.05,4.58,300000.00,38,109,NULL,NULL,NULL),
(206,'2026-10-24 21:25:00',719,178318,7.10,4.72,300000.00,61,88,NULL,NULL,NULL),
(206,'2026-10-24 21:26:00',706,178924,7.63,4.81,300000.00,54,95,NULL,NULL,NULL),
(206,'2026-10-24 21:27:00',786,179442,8.00,4.54,300000.00,58,103,NULL,NULL,NULL),
(206,'2026-10-24 21:28:00',877,180030,7.19,4.68,300000.00,57,127,NULL,NULL,NULL),
(206,'2026-10-24 21:29:00',890,180713,8.00,4.34,300000.00,83,151,'讲解','第 12 件商品讲解',NULL),
(206,'2026-10-24 21:30:00',958,181340,7.27,4.71,300000.00,56,159,NULL,NULL,NULL),
(207,'2026-11-11 20:00:00',516,460,6.28,3.37,1205.72,49,84,NULL,NULL,NULL),
(207,'2026-11-11 20:01:00',524,836,5.72,3.26,2448.54,46,110,NULL,NULL,NULL),
(207,'2026-11-11 20:02:00',609,1275,5.62,3.40,3825.90,33,82,NULL,NULL,NULL),
(207,'2026-11-11 20:03:00',601,1702,5.79,3.43,5155.65,54,116,NULL,NULL,NULL),
(207,'2026-11-11 20:04:00',653,2236,6.45,3.76,6296.37,65,138,NULL,NULL,NULL),
(207,'2026-11-11 20:05:00',722,2784,6.62,3.75,7360.56,77,147,NULL,NULL,NULL),
(207,'2026-11-11 20:06:00',785,3472,6.26,3.47,8416.25,57,146,'讲解','第 1 件商品讲解',NULL),
(207,'2026-11-11 20:07:00',741,3967,6.19,3.50,9614.28,58,142,NULL,NULL,NULL),
(207,'2026-11-11 20:08:00',779,4451,5.98,3.64,11198.16,66,168,NULL,NULL,NULL),
(207,'2026-11-11 20:09:00',821,5149,5.86,3.33,12393.45,51,131,NULL,NULL,NULL),
(207,'2026-11-11 20:10:00',898,5782,6.54,3.74,13772.89,80,168,NULL,NULL,NULL),
(207,'2026-11-11 20:11:00',896,6295,6.25,3.53,15024.03,75,162,NULL,NULL,NULL),
(207,'2026-11-11 20:12:00',911,6954,6.08,3.94,16287.29,77,141,NULL,NULL,NULL),
(207,'2026-11-11 20:13:00',1003,7525,6.16,3.86,17678.80,98,161,NULL,NULL,NULL),
(207,'2026-11-11 20:14:00',1025,8445,6.65,3.84,19430.25,99,221,NULL,NULL,NULL),
(207,'2026-11-11 20:15:00',1003,9200,5.67,3.30,21053.17,66,167,NULL,NULL,NULL),
(207,'2026-11-11 20:16:00',1038,9945,5.81,3.74,22484.81,63,137,NULL,NULL,NULL),
(207,'2026-11-11 20:17:00',1055,10678,6.18,3.37,23936.63,63,170,NULL,NULL,NULL),
(207,'2026-11-11 20:18:00',1084,11584,6.06,3.89,25395.53,84,152,NULL,NULL,NULL),
(207,'2026-11-11 20:19:00',1071,12298,6.34,3.60,27220.34,60,227,'讲解','第 2 件商品讲解',NULL),
(207,'2026-11-11 20:20:00',1143,13271,6.06,3.92,29035.69,118,148,'讲解','乳胶枕回弹测试',NULL),
(207,'2026-11-11 20:21:00',1126,14169,6.53,3.33,30894.88,62,220,NULL,NULL,NULL),
(207,'2026-11-11 20:22:00',1128,14992,6.18,3.29,32771.39,74,146,NULL,NULL,NULL),
(207,'2026-11-11 20:23:00',1101,15829,6.24,3.81,34409.29,77,209,NULL,NULL,NULL),
(207,'2026-11-11 20:24:00',1070,16543,6.40,3.95,36159.73,98,219,NULL,NULL,NULL),
(207,'2026-11-11 20:25:00',1117,17456,6.08,3.27,37888.99,62,188,NULL,NULL,NULL),
(207,'2026-11-11 20:26:00',1063,18353,6.15,3.46,39587.24,87,158,NULL,NULL,NULL),
(207,'2026-11-11 20:27:00',1053,19293,5.86,3.94,41618.49,69,193,NULL,NULL,NULL),
(207,'2026-11-11 20:28:00',1129,20198,6.02,3.63,43546.23,72,220,NULL,NULL,NULL),
(207,'2026-11-11 20:29:00',1046,21085,5.89,3.98,45710.23,113,133,NULL,NULL,NULL),
(207,'2026-11-11 20:30:00',1074,21792,5.85,3.81,47483.48,100,158,NULL,NULL,NULL),
(207,'2026-11-11 20:31:00',1026,22402,6.27,3.90,49415.55,79,210,NULL,NULL,NULL),
(207,'2026-11-11 20:32:00',1059,23192,5.71,3.53,51467.46,110,127,'讲解','第 3 件商品讲解',NULL),
(207,'2026-11-11 20:33:00',998,23783,5.67,3.95,53527.31,99,198,NULL,NULL,NULL),
(207,'2026-11-11 20:34:00',1067,24571,6.07,3.51,55747.75,110,181,NULL,NULL,NULL),
(207,'2026-11-11 20:35:00',1025,25178,6.22,3.36,57691.54,62,188,NULL,NULL,NULL),
(207,'2026-11-11 20:36:00',1066,26019,5.67,3.72,59926.35,74,230,NULL,NULL,NULL),
(207,'2026-11-11 20:37:00',1054,26955,5.78,3.93,62046.16,97,168,NULL,NULL,NULL),
(207,'2026-11-11 20:38:00',983,27534,5.78,3.32,64386.15,87,148,NULL,NULL,NULL),
(207,'2026-11-11 20:39:00',1005,28103,6.15,3.31,66484.89,64,182,NULL,NULL,NULL),
(207,'2026-11-11 20:40:00',1014,28782,6.06,3.27,68567.60,102,185,NULL,NULL,NULL),
(207,'2026-11-11 20:41:00',986,29624,5.81,3.63,70811.52,69,211,NULL,NULL,NULL),
(207,'2026-11-11 20:42:00',997,30468,5.99,3.66,73100.19,61,119,NULL,NULL,NULL),
(207,'2026-11-11 20:43:00',1022,31263,5.85,3.33,75346.54,74,135,NULL,NULL,NULL),
(207,'2026-11-11 20:44:00',1052,32044,6.56,3.26,77718.23,103,181,NULL,NULL,NULL),
(207,'2026-11-11 20:45:00',983,32594,5.99,3.58,79745.36,58,151,'讲解','第 4 件商品讲解',NULL),
(207,'2026-11-11 20:46:00',1026,33444,6.48,3.59,82216.68,81,198,NULL,NULL,NULL),
(207,'2026-11-11 20:47:00',1098,34376,6.10,3.90,84391.43,103,240,NULL,NULL,NULL),
(207,'2026-11-11 20:48:00',1085,35200,5.80,4.00,86457.96,87,150,NULL,NULL,NULL),
(207,'2026-11-11 20:49:00',1110,35908,6.67,3.78,88523.82,59,225,NULL,NULL,NULL),
(207,'2026-11-11 20:50:00',1100,36618,5.99,3.64,90626.31,90,223,NULL,NULL,NULL),
(207,'2026-11-11 20:51:00',1150,37428,6.02,3.90,92724.99,61,213,NULL,NULL,NULL),
(207,'2026-11-11 20:52:00',1156,38232,6.19,3.49,95103.68,115,212,NULL,NULL,NULL),
(207,'2026-11-11 20:53:00',1148,39213,5.99,3.95,97327.99,125,238,NULL,NULL,NULL),
(207,'2026-11-11 20:54:00',1166,39960,5.61,3.52,99652.44,106,161,NULL,NULL,NULL),
(207,'2026-11-11 20:55:00',1197,40679,6.57,3.88,102128.43,62,242,NULL,NULL,NULL),
(207,'2026-11-11 20:56:00',1271,41695,5.69,3.31,104589.67,64,214,NULL,NULL,NULL),
(207,'2026-11-11 20:57:00',1227,42499,6.37,3.33,106936.12,63,251,NULL,NULL,NULL),
(207,'2026-11-11 20:58:00',1260,43239,6.51,3.79,109405.60,92,276,'讲解','第 5 件商品讲解',NULL),
(207,'2026-11-11 20:59:00',1355,44399,6.23,3.60,111745.88,147,194,NULL,NULL,NULL),
(207,'2026-11-11 21:00:00',1374,45336,5.99,3.31,114253.62,146,208,NULL,NULL,NULL),
(207,'2026-11-11 21:01:00',1318,46090,6.34,3.23,116631.37,140,265,NULL,NULL,NULL),
(207,'2026-11-11 21:02:00',1352,47020,5.94,3.85,118801.94,79,173,NULL,NULL,NULL),
(207,'2026-11-11 21:03:00',1404,48185,6.43,3.68,120978.58,142,232,NULL,NULL,NULL),
(207,'2026-11-11 21:04:00',1458,49160,6.03,3.49,123388.58,142,194,NULL,NULL,NULL),
(207,'2026-11-11 21:05:00',1431,50057,5.63,3.57,125959.04,73,216,NULL,NULL,NULL),
(207,'2026-11-11 21:06:00',1426,51039,5.83,3.29,128247.20,125,177,'上架','四件套组合',NULL),
(207,'2026-11-11 21:07:00',1491,52098,6.61,3.63,130404.03,136,286,NULL,NULL,NULL),
(207,'2026-11-11 21:08:00',1468,53025,6.67,3.57,132796.46,89,228,NULL,NULL,NULL),
(207,'2026-11-11 21:09:00',1482,54282,5.78,3.64,135174.86,74,191,NULL,NULL,NULL),
(207,'2026-11-11 21:10:00',1489,55411,6.68,3.80,137656.53,157,250,NULL,NULL,NULL),
(207,'2026-11-11 21:11:00',1530,56537,6.04,3.28,140059.18,141,247,'讲解','第 6 件商品讲解',NULL),
(207,'2026-11-11 21:12:00',1462,57525,6.26,3.25,142394.35,104,296,NULL,NULL,NULL),
(207,'2026-11-11 21:13:00',1486,58344,6.19,3.20,144646.88,160,202,NULL,NULL,NULL),
(207,'2026-11-11 21:14:00',1431,59367,6.39,3.32,146787.12,120,300,NULL,NULL,NULL),
(207,'2026-11-11 21:15:00',1498,60504,5.78,3.52,148814.76,80,318,NULL,NULL,NULL),
(207,'2026-11-11 21:16:00',1406,61648,6.38,3.29,151083.58,132,300,NULL,NULL,NULL),
(207,'2026-11-11 21:17:00',1418,62626,6.33,3.77,153205.03,125,274,NULL,NULL,NULL),
(207,'2026-11-11 21:18:00',1354,63817,6.65,3.90,155269.99,126,273,NULL,NULL,NULL),
(207,'2026-11-11 21:19:00',1349,64759,6.61,3.84,157379.33,106,211,NULL,NULL,NULL),
(207,'2026-11-11 21:20:00',1298,65541,5.80,3.63,159521.44,77,160,NULL,NULL,NULL),
(207,'2026-11-11 21:21:00',1325,66418,5.86,3.71,161917.45,93,289,NULL,NULL,NULL),
(207,'2026-11-11 21:22:00',1217,67211,5.98,3.42,164078.54,82,152,NULL,NULL,NULL),
(207,'2026-11-11 21:23:00',1247,68206,6.64,3.82,166273.04,87,199,NULL,NULL,NULL),
(207,'2026-11-11 21:24:00',1184,68930,6.22,3.98,168000.00,79,149,'讲解','第 7 件商品讲解',NULL),
(207,'2026-11-11 21:25:00',1116,69802,5.70,3.44,168000.00,89,217,NULL,NULL,NULL),
(207,'2026-11-11 21:26:00',1130,70654,6.09,3.75,168000.00,85,150,NULL,NULL,NULL),
(207,'2026-11-11 21:27:00',1016,71425,6.41,3.63,168000.00,93,206,NULL,NULL,NULL),
(207,'2026-11-11 21:28:00',954,72206,6.56,3.59,168000.00,81,129,NULL,NULL,NULL),
(207,'2026-11-11 21:29:00',981,72985,6.64,3.97,168000.00,94,155,NULL,NULL,NULL),
(207,'2026-11-11 21:30:00',908,73699,6.08,3.95,168000.00,98,133,NULL,NULL,NULL),
(207,'2026-11-11 21:31:00',854,74188,6.07,3.99,168000.00,81,124,NULL,NULL,NULL),
(207,'2026-11-11 21:32:00',749,74708,6.42,3.39,168000.00,49,112,NULL,NULL,NULL),
(207,'2026-11-11 21:33:00',718,75180,6.59,3.43,168000.00,61,131,NULL,NULL,NULL),
(207,'2026-11-11 21:34:00',728,75758,5.61,3.69,168000.00,68,100,'预警','功效表述',NULL),
(207,'2026-11-11 21:35:00',690,76296,6.25,3.66,168000.00,47,116,NULL,NULL,NULL),
(207,'2026-11-11 21:36:00',580,76724,5.60,3.99,168000.00,60,86,NULL,NULL,NULL),
(207,'2026-11-11 21:37:00',527,77126,6.55,3.44,168000.00,57,111,'讲解','第 8 件商品讲解',NULL),
(207,'2026-11-11 21:38:00',530,77585,5.72,3.32,168000.00,27,74,NULL,NULL,NULL),
(207,'2026-11-11 21:39:00',486,77992,5.84,3.45,168000.00,40,105,NULL,NULL,NULL),
(207,'2026-11-11 21:40:00',411,78306,6.49,3.60,168000.00,43,66,NULL,NULL,NULL),
(207,'2026-11-11 21:41:00',425,78554,6.55,3.93,168000.00,26,77,NULL,NULL,NULL),
(207,'2026-11-11 21:42:00',361,78823,5.65,3.97,168000.00,33,54,NULL,NULL,NULL),
(207,'2026-11-11 21:43:00',333,79020,5.84,3.21,168000.00,34,66,NULL,NULL,NULL),
(207,'2026-11-11 21:44:00',339,79240,5.99,3.23,168000.00,17,73,NULL,NULL,NULL),
(207,'2026-11-11 21:45:00',296,79468,6.17,3.32,168000.00,25,60,NULL,NULL,NULL),
(207,'2026-11-11 21:46:00',315,79716,6.31,3.90,168000.00,18,49,NULL,NULL,NULL),
(207,'2026-11-11 21:47:00',270,79948,6.51,3.22,168000.00,20,47,NULL,NULL,NULL),
(207,'2026-11-11 21:48:00',318,80129,5.93,3.48,168000.00,16,41,NULL,NULL,NULL),
(207,'2026-11-11 21:49:00',318,80373,5.81,3.66,168000.00,34,57,NULL,NULL,NULL),
(207,'2026-11-11 21:50:00',250,80576,6.54,3.67,168000.00,23,31,'讲解','第 9 件商品讲解',NULL),
(207,'2026-11-11 21:51:00',308,80772,5.94,3.69,168000.00,28,48,NULL,NULL,NULL),
(207,'2026-11-11 21:52:00',330,81045,5.95,3.60,168000.00,20,40,NULL,NULL,NULL),
(207,'2026-11-11 21:53:00',308,81216,5.92,3.20,168000.00,30,59,NULL,NULL,NULL),
(207,'2026-11-11 21:54:00',398,81455,6.09,3.24,168000.00,35,81,NULL,NULL,NULL),
(207,'2026-11-11 21:55:00',424,81761,6.31,3.82,168000.00,31,70,NULL,NULL,NULL),
(207,'2026-11-11 21:56:00',403,81993,6.53,3.87,168000.00,25,56,NULL,NULL,NULL),
(207,'2026-11-11 21:57:00',413,82230,6.60,3.32,168000.00,27,52,NULL,NULL,NULL),
(207,'2026-11-11 21:58:00',427,82531,6.65,3.20,168000.00,32,52,NULL,NULL,NULL),
(207,'2026-11-11 21:59:00',448,82804,5.62,4.00,168000.00,30,64,NULL,NULL,NULL),
(207,'2026-11-11 22:00:00',527,83094,6.37,3.59,168000.00,47,73,NULL,NULL,NULL),
(208,'2026-10-26 20:00:00',480,273,5.82,3.80,939.43,46,83,NULL,NULL,NULL),
(208,'2026-10-26 20:01:00',561,656,5.73,3.13,2035.09,55,100,NULL,NULL,NULL),
(208,'2026-10-26 20:02:00',536,954,6.01,3.52,3249.35,33,87,NULL,NULL,NULL),
(208,'2026-10-26 20:03:00',606,1337,5.70,3.51,4228.14,47,78,NULL,NULL,NULL),
(208,'2026-10-26 20:04:00',668,1813,6.50,3.59,5322.86,35,104,NULL,NULL,NULL),
(208,'2026-10-26 20:05:00',683,2350,6.06,3.46,6347.66,45,101,NULL,NULL,NULL),
(208,'2026-10-26 20:06:00',706,2940,6.12,3.03,7448.59,70,89,'讲解','第 1 件商品讲解',NULL),
(208,'2026-10-26 20:07:00',740,3478,5.58,3.64,8528.70,71,146,NULL,NULL,NULL),
(208,'2026-10-26 20:08:00',817,3937,5.67,3.76,9633.91,64,167,NULL,NULL,NULL),
(208,'2026-10-26 20:09:00',776,4550,5.62,3.24,10813.32,68,142,NULL,NULL,NULL),
(208,'2026-10-26 20:10:00',891,5078,5.89,3.34,12105.39,53,165,NULL,NULL,NULL),
(208,'2026-10-26 20:11:00',881,5614,5.75,3.04,13220.52,73,133,NULL,NULL,NULL),
(208,'2026-10-26 20:12:00',870,6207,5.79,3.58,14574.70,87,116,NULL,NULL,NULL),
(208,'2026-10-26 20:13:00',936,6802,6.00,3.07,15895.41,83,160,NULL,NULL,NULL),
(208,'2026-10-26 20:14:00',941,7599,5.93,3.23,17148.14,70,171,NULL,NULL,NULL),
(208,'2026-10-26 20:15:00',994,8437,5.93,3.53,18590.63,90,139,NULL,NULL,NULL),
(208,'2026-10-26 20:16:00',1032,9076,5.67,3.04,20092.46,79,139,NULL,NULL,NULL),
(208,'2026-10-26 20:17:00',1041,9671,5.74,3.03,21477.83,87,174,NULL,NULL,NULL),
(208,'2026-10-26 20:18:00',1046,10550,5.94,3.01,22981.97,56,217,NULL,NULL,NULL),
(208,'2026-10-26 20:19:00',1051,11444,5.50,3.20,24445.42,110,183,'讲解','第 2 件商品讲解',NULL),
(208,'2026-10-26 20:20:00',1089,12263,6.47,3.02,25776.51,109,207,NULL,NULL,NULL),
(208,'2026-10-26 20:21:00',1035,13092,5.92,3.02,27124.41,87,217,NULL,NULL,NULL),
(208,'2026-10-26 20:22:00',1082,13968,6.20,3.58,28660.60,77,161,NULL,NULL,NULL),
(208,'2026-10-26 20:23:00',1090,14610,5.41,3.38,30121.63,64,148,NULL,NULL,NULL),
(208,'2026-10-26 20:24:00',1006,15284,6.14,3.14,31959.69,79,171,'讲解','保温杯保温实测',NULL),
(208,'2026-10-26 20:25:00',1001,15958,6.50,3.26,33669.72,94,169,NULL,NULL,NULL),
(208,'2026-10-26 20:26:00',1093,16727,6.46,3.47,35316.85,98,185,NULL,NULL,NULL),
(208,'2026-10-26 20:27:00',1023,17560,5.67,3.25,37085.68,93,157,NULL,NULL,NULL),
(208,'2026-10-26 20:28:00',986,18326,5.59,3.68,38675.44,101,202,NULL,NULL,NULL),
(208,'2026-10-26 20:29:00',1064,19095,5.70,3.49,40218.65,63,201,NULL,NULL,NULL),
(208,'2026-10-26 20:30:00',1068,19905,5.61,3.44,41987.24,55,200,NULL,NULL,NULL),
(208,'2026-10-26 20:31:00',982,20714,6.39,3.09,43974.57,53,122,NULL,NULL,NULL),
(208,'2026-10-26 20:32:00',1026,21357,5.64,3.67,45731.78,74,201,'讲解','第 3 件商品讲解',NULL),
(208,'2026-10-26 20:33:00',957,22067,5.80,3.42,47493.32,82,191,NULL,NULL,NULL),
(208,'2026-10-26 20:34:00',987,22924,6.18,3.70,49160.74,80,126,NULL,NULL,NULL),
(208,'2026-10-26 20:35:00',934,23563,6.13,3.36,51051.04,100,169,NULL,NULL,NULL),
(208,'2026-10-26 20:36:00',919,24192,6.09,3.63,52773.72,89,156,NULL,NULL,NULL),
(208,'2026-10-26 20:37:00',941,24831,5.56,3.32,54767.30,91,147,NULL,NULL,NULL),
(208,'2026-10-26 20:38:00',987,25380,5.63,3.06,56773.38,70,161,NULL,NULL,NULL),
(208,'2026-10-26 20:39:00',935,26213,6.07,3.23,58747.30,99,114,NULL,NULL,NULL),
(208,'2026-10-26 20:40:00',964,26801,5.82,3.72,60476.68,87,196,NULL,NULL,NULL),
(208,'2026-10-26 20:41:00',984,27414,5.63,3.45,62382.79,49,200,NULL,NULL,NULL),
(208,'2026-10-26 20:42:00',962,27981,5.41,3.46,64498.69,103,163,NULL,NULL,NULL),
(208,'2026-10-26 20:43:00',987,28549,6.00,3.05,66505.20,54,200,NULL,NULL,NULL),
(208,'2026-10-26 20:44:00',924,29205,5.48,3.65,68625.76,64,142,NULL,NULL,NULL),
(208,'2026-10-26 20:45:00',999,29802,5.83,3.03,70538.25,96,196,'讲解','第 4 件商品讲解',NULL),
(208,'2026-10-26 20:46:00',972,30623,5.65,3.64,72563.19,60,160,NULL,NULL,NULL),
(208,'2026-10-26 20:47:00',975,31382,5.70,3.06,74479.81,61,199,NULL,NULL,NULL),
(208,'2026-10-26 20:48:00',1032,32056,6.33,3.41,76410.47,57,188,NULL,NULL,NULL),
(208,'2026-10-26 20:49:00',994,32735,5.64,3.67,78404.71,51,131,NULL,NULL,NULL),
(208,'2026-10-26 20:50:00',1074,33540,6.28,3.60,80361.94,80,226,NULL,NULL,NULL),
(208,'2026-10-26 20:51:00',1040,34423,5.58,3.37,82517.38,58,206,NULL,NULL,NULL),
(208,'2026-10-26 20:52:00',1128,35141,6.15,3.32,84598.21,101,175,NULL,NULL,NULL),
(208,'2026-10-26 20:53:00',1102,35983,5.74,3.53,86880.81,99,227,NULL,NULL,NULL),
(208,'2026-10-26 20:54:00',1113,36778,5.73,3.75,89032.68,97,208,NULL,NULL,NULL),
(208,'2026-10-26 20:55:00',1162,37687,5.75,3.38,90954.13,91,250,NULL,NULL,NULL),
(208,'2026-10-26 20:56:00',1211,38366,6.10,3.71,92973.51,101,224,NULL,NULL,NULL),
(208,'2026-10-26 20:57:00',1178,39082,6.34,3.68,95179.57,62,152,NULL,NULL,NULL),
(208,'2026-10-26 20:58:00',1192,39773,5.77,3.77,97139.02,97,147,'讲解','第 5 件商品讲解',NULL),
(208,'2026-10-26 20:59:00',1235,40468,6.12,3.36,99031.66,107,218,NULL,NULL,NULL),
(208,'2026-10-26 21:00:00',1282,41332,5.54,3.59,101322.89,137,248,NULL,NULL,NULL),
(208,'2026-10-26 21:01:00',1332,42434,6.39,3.27,103423.22,96,292,NULL,NULL,NULL),
(208,'2026-10-26 21:02:00',1349,43625,5.88,3.76,105465.45,143,249,NULL,NULL,NULL),
(208,'2026-10-26 21:03:00',1323,44651,5.52,3.69,107386.49,127,267,NULL,NULL,NULL),
(208,'2026-10-26 21:04:00',1388,45704,6.24,3.56,109565.15,140,192,NULL,NULL,NULL),
(208,'2026-10-26 21:05:00',1337,46564,5.56,3.01,111594.84,101,238,NULL,NULL,NULL),
(208,'2026-10-26 21:06:00',1392,47429,6.42,3.78,113844.98,135,287,NULL,NULL,NULL),
(208,'2026-10-26 21:07:00',1437,48639,5.55,3.41,115845.80,129,232,NULL,NULL,NULL),
(208,'2026-10-26 21:08:00',1433,49847,5.40,3.26,117858.28,137,178,NULL,NULL,NULL),
(208,'2026-10-26 21:09:00',1394,51065,6.01,3.23,120047.00,94,172,NULL,NULL,NULL),
(208,'2026-10-26 21:10:00',1369,52209,5.55,3.29,122207.29,100,248,NULL,NULL,NULL),
(208,'2026-10-26 21:11:00',1437,53350,6.05,3.51,124081.11,75,204,'讲解','第 6 件商品讲解',NULL),
(208,'2026-10-26 21:12:00',1371,54486,6.04,3.43,126137.20,88,274,'上架','杯具套装',NULL),
(208,'2026-10-26 21:13:00',1428,55568,5.88,3.10,128162.76,144,242,NULL,NULL,NULL),
(208,'2026-10-26 21:14:00',1431,56556,6.39,3.59,130265.73,132,201,NULL,NULL,NULL),
(208,'2026-10-26 21:15:00',1368,57357,5.47,3.39,132377.71,121,174,NULL,NULL,NULL),
(208,'2026-10-26 21:16:00',1332,58277,5.61,3.36,134272.66,104,220,NULL,NULL,NULL),
(208,'2026-10-26 21:17:00',1306,59022,5.56,3.28,136245.29,86,273,NULL,NULL,NULL),
(208,'2026-10-26 21:18:00',1305,59791,6.04,3.75,138408.59,125,183,NULL,NULL,NULL),
(208,'2026-10-26 21:19:00',1314,60716,6.43,3.77,140275.92,85,249,NULL,NULL,NULL),
(208,'2026-10-26 21:20:00',1225,61569,6.00,3.14,142415.50,87,230,NULL,NULL,NULL),
(208,'2026-10-26 21:21:00',1184,62260,6.16,3.35,144253.94,90,243,NULL,NULL,NULL),
(208,'2026-10-26 21:22:00',1212,63255,5.83,3.10,146325.18,105,261,NULL,NULL,NULL),
(208,'2026-10-26 21:23:00',1161,64066,6.12,3.51,148179.46,75,179,NULL,NULL,NULL),
(208,'2026-10-26 21:24:00',1085,64842,6.00,3.58,150000.00,60,185,'讲解','第 7 件商品讲解',NULL),
(208,'2026-10-26 21:25:00',1084,65504,5.45,3.39,150000.00,97,207,NULL,NULL,NULL),
(208,'2026-10-26 21:26:00',1003,66314,5.89,3.70,150000.00,105,128,NULL,NULL,NULL),
(208,'2026-10-26 21:27:00',943,67015,6.32,3.29,150000.00,90,149,NULL,NULL,NULL),
(208,'2026-10-26 21:28:00',949,67718,5.92,3.04,150000.00,99,117,NULL,NULL,NULL),
(208,'2026-10-26 21:29:00',919,68361,6.44,3.30,150000.00,93,123,NULL,NULL,NULL),
(208,'2026-10-26 21:30:00',881,68985,5.89,3.48,150000.00,90,169,NULL,NULL,NULL),
(208,'2026-10-26 21:31:00',806,69512,6.19,3.14,150000.00,47,135,NULL,NULL,NULL),
(208,'2026-10-26 21:32:00',724,69933,5.86,3.71,150000.00,59,110,NULL,NULL,NULL),
(208,'2026-10-26 21:33:00',701,70466,5.89,3.33,150000.00,59,144,NULL,NULL,NULL),
(208,'2026-10-26 21:34:00',686,70909,5.54,3.66,150000.00,66,97,NULL,NULL,NULL),
(208,'2026-10-26 21:35:00',576,71288,5.42,3.78,150000.00,47,78,NULL,NULL,NULL),
(208,'2026-10-26 21:36:00',621,71640,5.97,3.14,150000.00,60,111,NULL,NULL,NULL),
(208,'2026-10-26 21:37:00',495,72054,5.48,3.44,150000.00,53,64,'讲解','第 8 件商品讲解',NULL),
(208,'2026-10-26 21:38:00',500,72458,5.81,3.78,150000.00,31,103,NULL,NULL,NULL),
(208,'2026-10-26 21:39:00',459,72734,6.35,3.04,150000.00,46,61,NULL,NULL,NULL),
(208,'2026-10-26 21:40:00',382,73043,5.58,3.53,150000.00,29,75,'讲解','售后政策',NULL),
(208,'2026-10-26 21:41:00',432,73335,5.75,3.06,150000.00,31,82,NULL,NULL,NULL),
(208,'2026-10-26 21:42:00',373,73579,5.49,3.20,150000.00,34,59,NULL,NULL,NULL),
(208,'2026-10-26 21:43:00',320,73840,6.35,3.63,150000.00,27,67,NULL,NULL,NULL),
(208,'2026-10-26 21:44:00',361,74096,6.48,3.17,150000.00,31,75,NULL,NULL,NULL),
(208,'2026-10-26 21:45:00',344,74385,5.80,3.42,150000.00,19,47,NULL,NULL,NULL),
(208,'2026-10-26 21:46:00',335,74658,5.61,3.21,150000.00,23,47,NULL,NULL,NULL),
(208,'2026-10-26 21:47:00',253,74852,5.52,3.38,150000.00,16,45,NULL,NULL,NULL),
(208,'2026-10-26 21:48:00',246,75021,6.09,3.73,150000.00,24,51,NULL,NULL,NULL),
(208,'2026-10-26 21:49:00',258,75182,6.09,3.25,150000.00,23,41,NULL,NULL,NULL),
(208,'2026-10-26 21:50:00',242,75358,6.47,3.33,150000.00,20,30,'讲解','第 9 件商品讲解',NULL),
(208,'2026-10-26 21:51:00',275,75561,6.12,3.19,150000.00,17,40,NULL,NULL,NULL),
(208,'2026-10-26 21:52:00',314,75764,6.12,3.55,150000.00,27,41,NULL,NULL,NULL),
(208,'2026-10-26 21:53:00',322,75986,6.26,3.49,150000.00,26,39,NULL,NULL,NULL),
(208,'2026-10-26 21:54:00',333,76195,5.89,3.31,150000.00,17,42,NULL,NULL,NULL),
(208,'2026-10-26 21:55:00',370,76507,6.43,3.04,150000.00,25,73,NULL,NULL,NULL),
(208,'2026-10-26 21:56:00',367,76713,5.98,3.22,150000.00,27,70,NULL,NULL,NULL),
(208,'2026-10-26 21:57:00',448,76998,6.23,3.16,150000.00,37,88,NULL,NULL,NULL),
(208,'2026-10-26 21:58:00',493,77384,5.69,3.73,150000.00,54,69,NULL,NULL,NULL),
(208,'2026-10-26 21:59:00',515,77821,5.65,3.31,150000.00,49,112,NULL,NULL,NULL),
(208,'2026-10-26 22:00:00',483,78132,6.26,3.26,150000.00,29,90,NULL,NULL,NULL);

DELETE FROM t_rectify WHERE rectify_id BETWEEN 101 AND 106;
DELETE FROM t_violation WHERE violation_id BETWEEN 10001 AND 10040;
DELETE FROM t_review_task WHERE task_id BETWEEN 101 AND 104;
DELETE FROM t_material WHERE material_id BETWEEN 101 AND 110;
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (101,101,'口播脚本','这款降噪耳机能根治一切杂音，戴上就是与世隔绝，治愈你的通勤焦虑。',1,'待复核',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (102,103,'文案','羊毛大衣包治秋冬所有场合，加我微信还能拿内部价，今晚只此一场。',1,'待复核',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (103,102,'话术','坚果礼盒配料干净，独立小包装，适合办公室分享。',1,'已归档',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (104,104,'口播脚本','乳胶枕回弹测试做了 3000 次，睡感扎实，七天无理由。',1,'已归档',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (105,105,'口播脚本','跑步腰包防水防晃，实测 10 公里不位移。',1,'未提交',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (106,106,'文案','秋冬面霜主打修护屏障，质地清润不闷痘。',1,'未提交',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (107,107,'话术','辅食碗耐高温可蒸煮，宝宝入口更安心。',1,'未提交',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (108,108,'口播脚本','海苔脆低温烘烤，非油炸，追剧必备。',1,'审查中',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (109,109,'文案','这款机械键盘轴体手感偏软，适合长时间码字。',1,'审查中',NOW(),NOW(),0);
INSERT INTO t_material (material_id,owner_id,type,content,version,review_status,created_at,updated_at,deleted) VALUES (110,106,'文案','这个素颜霜能治疗所有皮肤问题，效果堪比特效药。',1,'已驳回',NOW(),NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (101,101,'待复核',46,'未启用',NOW(),NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (102,102,'待复核',52,'未启用',NOW(),NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (103,103,'已归档',12,'未启用',NOW(),NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (104,104,'已归档',8,'未启用',NOW(),NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10001,101,'能根治一切杂音','AC自动机','高',1,'2026-11-15 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10002,101,'治愈你的通勤焦虑','AC自动机','高',2,'2026-11-15 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10003,101,'根治','变体还原','高',1,'2026-11-14 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10004,102,'包治秋冬所有场合','AC自动机','高',35,'2026-11-15 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10005,102,'加我微信','AC自动机','高',49,'2026-11-14 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10006,102,'内部价','变体还原','中',51,'2026-11-13 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10007,103,'独立小包装','AC自动机','低',26,'2026-11-11 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10008,104,'七天无理由','AC自动机','低',62,'2026-11-10 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10009,103,'独立小包装更安心','AC自动机','低',30,'2026-11-12 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10010,104,'睡感扎实','AC自动机','低',31,'2026-11-11 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10011,103,'配料干净','AC自动机','低',63,'2026-11-10 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10012,104,'七天无理由','变体还原','低',64,'2026-11-09 14:20:00',NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,created_at,updated_at,deleted) VALUES (10013,101,'与世隔绝','AC自动机','中',77,'2026-11-08 14:20:00',NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (101,10001,101,'2026-11-14','整改中',NOW(),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (102,10004,103,'2026-11-19','整改中',NOW(),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (103,10005,103,'2026-11-09','待复审',NOW(),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (104,10006,103,'2026-11-10','待复审',NOW(),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (105,10002,101,'2026-11-12','已完成',NOW(),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (106,10003,101,'2026-11-08','已销项',NOW(),NOW(),0);
DELETE FROM t_alert_triage WHERE triage_id BETWEEN 101 AND 106;
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (101,'cert',10002,'new','manager','None',NOW(),NOW(),0);
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (102,'cert',10008,'new','manager','None',NOW(),NOW(),0);
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (103,'contract',10002,'triaged','manager','None',NOW(),NOW(),0);
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (104,'contract',10008,'assigned','manager','None',NOW(),NOW(),0);
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (105,'rectify',101,'new','rechecker','None',NOW(),NOW(),0);
INSERT INTO t_alert_triage (triage_id,kind,source_id,status,assignee_role,note,created_at,updated_at,deleted) VALUES (106,'rectify',103,'closed','rechecker','None',NOW(),NOW(),0);
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (101,101,68000,4080.0,10200.0,40800,12920.0,'已结算','2026-11-18','2026-11-10 15:00:00',NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (102,102,52000,3120.0,5200.0,31200,12480.0,'待结算','2026-11-26',NULL,NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (103,103,76000,4560.0,15200.0,45600,10640.0,'已结算','2026-11-15','2026-11-14 16:30:00',NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (104,104,45000,2700.0,6750.0,27000,8550.0,'待结算','2026-12-02',NULL,NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (105,101,72000,4320.0,10800.0,43200,13680.0,'逾期','2026-11-08',NULL,NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (106,102,56000,3360.0,5600.0,33600,13440.0,'待结算','2026-12-05',NULL,NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (107,103,88000,5280.0,17600.0,52800,12320.0,'逾期','2026-11-08',NULL,NOW());
INSERT INTO t_settlement (order_id,anchor_id,settle_amount,platform_fee,anchor_share,cost,gross_profit,status,due_date,settled_at,created_at) VALUES (108,104,41000,2460.0,6150.0,24600,7790.0,'待结算','2026-11-30',NULL,NOW());
DELETE FROM t_product WHERE id BETWEEN 35 AND 44;
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (35,'云感乳胶枕','家居',199,78,18,500,'眠光家居','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (36,'森野保温杯 500ml','家居',129,45,20,800,'森野生活','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (37,'轻野跑步腰包','运动户外',89,28,22,650,'轻野运动','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (38,'轻野速干 T 恤','运动户外',129,42,20,700,'轻野运动','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (39,'声浪降噪耳机','3C数码',399,180,12,300,'岚图数码','中','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (40,'声浪 65W 快充头','3C数码',99,32,15,900,'岚图数码','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (41,'暖阳辅食碗','母婴亲子',69,22,20,600,'暖阳母婴','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (42,'果鲜达海苔脆','食品零食',39,14,30,2500,'稻香食品','低','在库',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (43,'康泰维生素软糖','健康养生',119,48,18,500,'康泰生物','中','待预检',NOW());
INSERT INTO t_product (id,product_name,category,price,cost,commission_rate,stock,supplier,risk_level,status,created_at) VALUES (44,'花语素颜霜','美妆护肤',149,52,25,700,'花语供应链','低','在库',NOW());
DELETE FROM t_notice WHERE id BETWEEN 101 AND 106;
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (101,'新主播入驻待建证照档案','小北、芒果、阿澄等 6 位新主播已签约，请补齐证照与合同信息。','系统','重要','manager','2026-11-15 09:30:00');
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (102,'11-19 档期冲突待裁决','云栖直播间 11-19 19:00 大麦、20:00 阿岚两场重叠，请裁决。','预警','紧急','manager','2026-11-15 09:30:00');
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (103,'11-21 阿澄服饰专场排期待确认','衣品仓确认档期 19:00-21:00，请核对主播与场地。','审批','普通','operator','2026-11-15 09:30:00');
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (104,'新一轮规则包已发布','「双十一促销合规包 v1.2」已生效，新增价格宣传类规则。','系统','重要','all','2026-11-15 09:30:00');
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (105,'有 3 份新素材等待送审','内容操作员请完成自检后送审，避免影响明日排期。','系统','普通','operator','2026-11-15 09:30:00');
INSERT INTO t_notice (id,title,content,type,level,target_role,created_at) VALUES (106,'合同临期集中提醒','本月有 4 份主播合同进入 60 天到期窗口，请安排续签沟通。','预警','重要','rechecker','2026-11-15 09:30:00');
DELETE FROM t_law_case WHERE case_id BETWEEN 1 AND 5;
DELETE FROM t_law_clause WHERE clause_id BETWEEN 13 AND 16;
DELETE FROM t_rule_pack WHERE pack_id BETWEEN 3 AND 4;
INSERT INTO t_law_clause (clause_id,law_name,article_no,full_text,category,created_at,updated_at,deleted) VALUES (13,'中华人民共和国广告法','第九条','广告不得使用医疗用语或者易使推销的商品与药品、医疗器械相混淆的用语。','广告合规',NOW(),NOW(),0);
INSERT INTO t_law_clause (clause_id,law_name,article_no,full_text,category,created_at,updated_at,deleted) VALUES (14,'中华人民共和国价格法','第十四条','经营者不得利用虚假或者使人误解的价格手段，诱骗消费者或者其他经营者与其进行交易。','价格合规',NOW(),NOW(),0);
INSERT INTO t_law_clause (clause_id,law_name,article_no,full_text,category,created_at,updated_at,deleted) VALUES (15,'医疗器械监督管理条例','第四十条','医疗器械广告不得含有表示功效、安全性的断言或者保证。','医疗合规',NOW(),NOW(),0);
INSERT INTO t_law_clause (clause_id,law_name,article_no,full_text,category,created_at,updated_at,deleted) VALUES (16,'中华人民共和国商标法','第五十七条','未经商标注册人的许可，在同一种商品上使用与其注册商标相同或近似的商标，容易导致混淆的，属侵犯注册商标专用权。','知识产权',NOW(),NOW(),0);
INSERT INTO t_law_case (case_id,clause_id,authority,penalty_doc_no,summary,publish_date,created_at,updated_at,deleted) VALUES (1,13,'市市场监督管理局','市监广罚〔2026〕0142号','某美妆品牌直播宣称“根治色斑”，被认定为使用医疗用语，罚款 12 万元。','2026-09-18',NOW(),NOW(),0);
INSERT INTO t_law_case (case_id,clause_id,authority,penalty_doc_no,summary,publish_date,created_at,updated_at,deleted) VALUES (2,14,'区市场监督管理局','市监价罚〔2026〕0231号','直播间虚构“原价 899 现价 99”，构成价格欺诈，责令改正并罚款 5 万元。','2026-10-09',NOW(),NOW(),0);
INSERT INTO t_law_case (case_id,clause_id,authority,penalty_doc_no,summary,publish_date,created_at,updated_at,deleted) VALUES (3,15,'省药品监督管理局','药监械罚〔2026〕0067号','主播宣称按摩仪“治疗颈椎病”，医疗器械广告含功效断言，罚款 8 万元。','2026-08-22',NOW(),NOW(),0);
INSERT INTO t_law_case (case_id,clause_id,authority,penalty_doc_no,summary,publish_date,created_at,updated_at,deleted) VALUES (4,16,'市市场监督管理局','市监商罚〔2026〕0316号','未经授权使用他人注册商标标识进行直播带货，被责令停止侵权并赔偿。','2026-10-28',NOW(),NOW(),0);
INSERT INTO t_law_case (case_id,clause_id,authority,penalty_doc_no,summary,publish_date,created_at,updated_at,deleted) VALUES (5,14,'县市场监督管理局','市监价罚〔2026〕0288号','直播间“全网最低价”无法提供依据，构成误导性价格宣传，予以警告并罚款。','2026-11-03',NOW(),NOW(),0);
INSERT INTO t_rule_pack (pack_id,pack_name,content_type,version,enabled,pub_status,created_at,updated_at,deleted) VALUES (3,'双十一促销合规包','口播文本','v1.2',1,'published',NOW(),NOW(),0);
INSERT INTO t_rule_pack (pack_id,pack_name,content_type,version,enabled,pub_status,created_at,updated_at,deleted) VALUES (4,'医疗健康类目专项包','通用','v1.0',1,'review',NOW(),NOW(),0);

-- 校验：
select (select count(*) from t_anchor where deleted=0) anchors,(select count(*) from t_order where deleted=0) orders,(select count(*) from t_session where deleted=0) sessions,(select count(*) from t_material where deleted=0) materials;

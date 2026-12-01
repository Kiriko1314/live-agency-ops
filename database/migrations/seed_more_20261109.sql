SET NAMES utf8mb4;
INSERT INTO t_anchor (anchor_id,name,gender,phone,platform,category,level,sign_status,risk_score,created_at,updated_at,deleted) VALUES
(9,'苏晴',2,'13800001009','抖音','家居','金牌','已签约',82,NOW(),NOW(),0),
(10,'陈大宇',1,'13800001010','快手','零食','银牌','已签约',76,NOW(),NOW(),0),
(11,'林小艾',2,'13800001011','抖音','美妆','金牌','已签约',88,NOW(),NOW(),0),
(12,'老周',1,'13800001012','B站','数码','铜牌','已签约',69,NOW(),NOW(),0),
(13,'小鹿',2,'13800001013','抖音','服饰','普通','已签约',73,NOW(),NOW(),0),
(14,'阿哲',1,'13800001014','快手','食品','银牌','已签约',61,NOW(),NOW(),0),
(15,'米粒',2,'13800001015','小红书','母婴','铜牌','已解约',48,NOW(),NOW(),0),
(16,'阿May',2,'13800001016','抖音','美妆','普通','已签约',80,NOW(),NOW(),0);
INSERT INTO t_profile (anchor_id,total_score,dim_violation,dim_rectify,dim_overturn,updated_at) VALUES
(9,82,85,80,81,NOW()),
(10,76,72,80,75,NOW()),
(11,88,90,86,89,NOW()),
(12,69,65,74,68,NOW()),
(13,73,70,78,72,NOW()),
(14,61,55,66,60,NOW()),
(15,48,40,55,50,NOW()),
(16,80,82,78,80,NOW());
INSERT INTO t_material (material_id,owner_id,type,content,version,simhash,review_status,created_at,updated_at,deleted) VALUES
(7,9,'口播脚本','家人们这款乳胶枕护颈助眠，睡一觉脖子不酸，全网最低价。',1,0,'已归档',NOW(),NOW(),0),
(8,10,'文案','这款坚果礼包纯天然零添加，老人小孩都能放心吃。',1,0,'已归档',NOW(),NOW(),0),
(9,11,'口播脚本','这支口红显白不拔干，涂上就是全场焦点，限时秒杀。',1,0,'审查中',NOW(),NOW(),0),
(10,12,'话术','这款耳机音质吊打千元机，续航一周不用充。',1,0,'已归档',NOW(),NOW(),0),
(11,13,'文案','这条连衣裙面料亲肤，显瘦遮肉，微胖姐妹闭眼入。',1,0,'待复核',NOW(),NOW(),0),
(12,15,'口播脚本','这款奶粉提高免疫力，宝宝喝了少生病。',1,0,'已驳回',NOW(),NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9001,1,'已归档',20,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+0) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9002,2,'已归档',10,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+1) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9003,3,'已归档',35,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+2) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9004,4,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-3) DAY) + INTERVAL (9+3) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9005,5,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-4) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9006,6,'已归档',45,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-5) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900001,9006,'顶级','SimHash','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-5) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9007,7,'已归档',45,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+6) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900002,9007,'最好','变体还原','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+6) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9008,8,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+7) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9009,9,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+8) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9010,10,'已归档',35,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+0) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9011,11,'已归档',35,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-3) DAY) + INTERVAL (9+1) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9012,12,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-4) DAY) + INTERVAL (9+2) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9013,1,'已归档',10,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-5) DAY) + INTERVAL (9+3) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9014,2,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9015,3,'已归档',45,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900003,9015,'秒杀','AC自动机','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9016,4,'已归档',45,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+6) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900004,9016,'顶级','变体还原','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+6) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9017,5,'已归档',45,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+7) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900005,9017,'最好','BM25','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+7) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9018,6,'已归档',0,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-3) DAY) + INTERVAL (9+8) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9019,7,'待复核',58,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-4) DAY) + INTERVAL (9+0) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900006,9019,'最好','变体还原','中',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-4) DAY) + INTERVAL (9+0) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9020,8,'待复核',66,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-5) DAY) + INTERVAL (9+1) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900007,9020,'秒杀','变体还原','中',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-5) DAY) + INTERVAL (9+1) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9021,9,'待复核',88,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+2) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900008,9021,'零添加','变体还原','高',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+2) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900009,9021,'顶级','变体还原','高',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-6) DAY) + INTERVAL (9+2) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9022,10,'待复核',72,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+3) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900010,9022,'独家','AC自动机','中',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+3) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900011,9022,'最好','变体还原','中',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-0) DAY) + INTERVAL (9+3) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9023,11,'待审批',82,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900012,9023,'治疗','BM25','高',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900013,9023,'最低价','SimHash','高',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900014,9023,'零添加','变体还原','高',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-1) DAY) + INTERVAL (9+4) HOUR,NOW(),0);
INSERT INTO t_review_task (task_id,material_id,status,risk_score,ai_assist_status,created_at,updated_at,deleted) VALUES (9024,12,'待审批',52,'未启用',DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_violation (violation_id,task_id,snippet,type,severity,clause_id,simhash,created_at,updated_at,deleted) VALUES (900015,9024,'最佳','AC自动机','低',NULL,0,DATE_SUB(CURDATE(), INTERVAL (6-2) DAY) + INTERVAL (9+5) HOUR,NOW(),0);
INSERT INTO t_law_clause (clause_id,law_name,article_no,full_text,category,created_at,updated_at,deleted) VALUES
(1,'中华人民共和国广告法','第七条','广告内容不得使用“国家级”“最高级”“最佳”等绝对化用语，不得含有虚假或者引人误解的内容，不得欺骗、误导消费者。','广告',NOW(),NOW(),0),
(2,'中华人民共和国广告法','第十七条','除医疗、药品、医疗器械广告外，禁止其他任何广告涉及疾病治疗功能，并不得使用医疗用语或者易使推销的商品与药品、医疗器械相混淆的用语。','广告',NOW(),NOW(),0),
(3,'中华人民共和国广告法','第二十八条','广告以虚假或者引人误解的内容欺骗、误导消费者的，构成虚假广告。','广告',NOW(),NOW(),0),
(4,'中华人民共和国反不正当竞争法','第八条','经营者不得对其商品的性能、功能、质量、销售状况、用户评价、曾获荣誉等作虚假或者引人误解的商业宣传，欺骗、误导消费者。','竞争',NOW(),NOW(),0),
(5,'中华人民共和国电子商务法','第十七条','电子商务经营者不得以虚构交易、编造用户评价等方式进行虚假或者引人误解的商业宣传，欺骗、误导消费者。','电商',NOW(),NOW(),0),
(6,'互联网广告管理办法','第九条','互联网广告应当具有可识别性，能够使消费者辨明其为广告。通过知识介绍、体验分享、消费测评等形式推销商品或者服务，并附加购物链接等购买方式的，广告发布者应当显著标明“广告”。','广告',NOW(),NOW(),0),
(7,'网络直播营销管理办法（试行）','第十八条','直播间运营者、直播营销人员从事网络直播营销活动，不得发布虚假信息，不得欺骗、误导用户，不得营销假冒伪劣、侵犯知识产权的商品。','直播',NOW(),NOW(),0),
(8,'中华人民共和国食品安全法','第七十三条','食品广告的内容应当真实合法，不得含有虚假内容，不得涉及疾病预防、治疗功能。','食品',NOW(),NOW(),0),
(9,'化妆品监督管理条例','第二十二条','化妆品的功效宣称应当有充分的科学依据，不得明示或者暗示具有医疗作用。','美妆',NOW(),NOW(),0),
(10,'中华人民共和国价格法','第十四条','经营者不得利用虚假的或者使人误解的价格手段，诱骗消费者或者其他经营者与其进行交易。','价格',NOW(),NOW(),0),
(11,'中华人民共和国消费者权益保护法','第二十条','经营者向消费者提供有关商品或者服务的质量、性能、用途、有效期限等信息，应当真实、全面，不得作虚假或者引人误解的宣传。','消费者',NOW(),NOW(),0),
(12,'互联网信息服务管理办法','第十五条','互联网信息服务提供者不得制作、复制、发布、传播含有散布谣言、扰乱社会秩序、破坏社会稳定等内容的信息。','内容',NOW(),NOW(),0);
DELETE FROM t_rectify;
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (1,900001,1,DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 2 DAY,'整改中',DATE_SUB(CURDATE(), INTERVAL 6 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (2,900002,9,DATE_SUB(CURDATE(), INTERVAL 0 DAY) + INTERVAL 2 DAY,'整改中',DATE_SUB(CURDATE(), INTERVAL 6 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (3,900003,10,DATE_SUB(CURDATE(), INTERVAL 2 DAY),'待复审',DATE_SUB(CURDATE(), INTERVAL 1 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (4,900004,11,DATE_SUB(CURDATE(), INTERVAL 0 DAY),'待复审',DATE_SUB(CURDATE(), INTERVAL 2 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (5,900005,12,DATE_SUB(CURDATE(), INTERVAL 1 DAY),'已完成',DATE_SUB(CURDATE(), INTERVAL 3 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (6,900006,13,DATE_SUB(CURDATE(), INTERVAL 2 DAY),'已完成',DATE_SUB(CURDATE(), INTERVAL 5 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (7,900007,14,DATE_SUB(CURDATE(), INTERVAL 0 DAY),'已销项',DATE_SUB(CURDATE(), INTERVAL 6 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (8,900008,15,DATE_SUB(CURDATE(), INTERVAL 1 DAY),'已销项',DATE_SUB(CURDATE(), INTERVAL 6 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (9,900009,16,DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 2 DAY,'整改中',DATE_SUB(CURDATE(), INTERVAL 6 DAY),NOW(),0);
INSERT INTO t_rectify (rectify_id,violation_id,owner_id,deadline,status,created_at,updated_at,deleted) VALUES (10,900010,1,DATE_SUB(CURDATE(), INTERVAL 0 DAY),'已完成',DATE_SUB(CURDATE(), INTERVAL 1 DAY),NOW(),0);
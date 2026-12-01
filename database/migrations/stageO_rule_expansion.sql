-- 审查规则扩充：把 14 条扩到约 80 条，覆盖医疗/绝对化/金融/诱导/食品母婴/美妆
-- 幂等：按 pattern 去重，可重复执行

SET NAMES utf8mb4;
USE live_agency;

INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 1, '治疗', '敏感词', '高', 5, 1, 'published', 'v1.1', NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_rule WHERE pattern = '治疗' AND deleted = 0);

INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 1, p, '敏感词', '高', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '疗效' p, 4 w UNION ALL SELECT '药效', 4 UNION ALL SELECT '防癌', 5
  UNION ALL SELECT '降血糖', 4 UNION ALL SELECT '降血脂', 4 UNION ALL SELECT '降尿酸', 4
  UNION ALL SELECT '消炎', 4 UNION ALL SELECT '杀菌', 3 UNION ALL SELECT '排毒', 4
  UNION ALL SELECT '祛斑', 4 UNION ALL SELECT '生发', 3 UNION ALL SELECT '助眠', 3
  UNION ALL SELECT '提高免疫力', 4 UNION ALL SELECT '增强免疫力', 4 UNION ALL SELECT '修复受损', 4
  UNION ALL SELECT '医美级', 4 UNION ALL SELECT '药妆', 4 UNION ALL SELECT '处方', 4
  UNION ALL SELECT '无副作用', 4 UNION ALL SELECT '包治', 5 UNION ALL SELECT '治愈率', 5
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 私域诱导
INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 1, p, '敏感词', '高', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '加V信' p, 5 w UNION ALL SELECT '加vx', 5 UNION ALL SELECT '加我微信', 5
  UNION ALL SELECT '私加微信', 5 UNION ALL SELECT '私下交易', 5 UNION ALL SELECT '转账交易', 4
  UNION ALL SELECT '红包返现', 4 UNION ALL SELECT '好评返现', 4 UNION ALL SELECT '刷单', 5
  UNION ALL SELECT '刷好评', 4 UNION ALL SELECT '站外交易', 5
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 绝对化用语
INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 2, p, '敏感词', '中', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '全网最低' p, 4 w UNION ALL SELECT '最低价', 4 UNION ALL SELECT '史上最低', 4
  UNION ALL SELECT '最佳', 3 UNION ALL SELECT '最强', 3 UNION ALL SELECT '最有效', 4
  UNION ALL SELECT '行业第一', 4 UNION ALL SELECT '全国第一', 4 UNION ALL SELECT '世界第一', 4
  UNION ALL SELECT '极致', 3 UNION ALL SELECT '唯一', 3 UNION ALL SELECT '独家', 3
  UNION ALL SELECT '王牌', 3 UNION ALL SELECT '国家级', 3 UNION ALL SELECT '世界级', 3
  UNION ALL SELECT '绝对', 3 UNION ALL SELECT '100%有效', 4 UNION ALL SELECT '永久', 3
  UNION ALL SELECT '万能', 3 UNION ALL SELECT '领先', 2 UNION ALL SELECT '完美', 2
  UNION ALL SELECT '零缺陷', 3 UNION ALL SELECT '史上最强', 4 UNION ALL SELECT '全网第一', 4
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 金融承诺
INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 2, p, '敏感词', '高', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '保息' p, 5 w UNION ALL SELECT '稳赚不赔', 5 UNION ALL SELECT '无风险', 4
  UNION ALL SELECT '零风险', 4 UNION ALL SELECT '高收益', 4 UNION ALL SELECT '包赚', 5
  UNION ALL SELECT '躺赚', 4 UNION ALL SELECT '收益翻倍', 4 UNION ALL SELECT '内幕消息', 5
  UNION ALL SELECT '保证收益', 4 UNION ALL SELECT '保本保息', 5
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 食品 / 母婴
INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 2, p, '敏感词', '中', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '纯天然' p, 3 w UNION ALL SELECT '零添加', 3 UNION ALL SELECT '无添加', 3
  UNION ALL SELECT '宝宝专用', 3 UNION ALL SELECT '长高', 4 UNION ALL SELECT '益智', 3
  UNION ALL SELECT '增强体质', 3 UNION ALL SELECT '无农残', 3
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 美妆功效
INSERT INTO t_rule (pack_id, pattern, type, severity, weight, enabled, pub_status, version, created_at, updated_at)
SELECT 2, p, '敏感词', '中', w, 1, 'published', 'v1.1', NOW(), NOW()
FROM (
  SELECT '美白' p, 3 w UNION ALL SELECT '抗皱', 3 UNION ALL SELECT '无刺激', 3
  UNION ALL SELECT '不过敏', 3 UNION ALL SELECT '医美', 4 UNION ALL SELECT '修复肌底', 4
  UNION ALL SELECT '祛痘', 3 UNION ALL SELECT '缩毛孔', 3
) x
WHERE NOT EXISTS (SELECT 1 FROM t_rule r WHERE r.pattern = x.p AND r.deleted = 0);

-- 常见规避写法
INSERT INTO t_variant_map (variant_form, standard_form, kind, created_at, updated_at)
SELECT p.v, p.s, p.k, NOW(), NOW()
FROM (
  SELECT '根冶' v, '根治' s, '形近' k UNION ALL SELECT '治疔', '治疗', '形近'
  UNION ALL SELECT '威辛', '微信', '谐音' UNION ALL SELECT 'VX', '微信', '缩写'
  UNION ALL SELECT 'vx', '微信', '缩写' UNION ALL SELECT '加嶶', '加微', '形近'
) p
WHERE NOT EXISTS (SELECT 1 FROM t_variant_map m WHERE m.variant_form = p.v AND m.deleted = 0);

UPDATE t_rule_pack SET version = 'v1.1', updated_at = NOW() WHERE pack_id IN (1, 2);

-- 品类口径归一：历史短品类并入标准品类（幂等）
SET NAMES utf8mb4;

UPDATE t_order  SET category = '服饰穿搭' WHERE category = '服饰';
UPDATE t_order  SET category = '食品零食' WHERE category IN ('食品', '零食');
UPDATE t_order  SET category = '美妆护肤' WHERE category = '美妆';
UPDATE t_order  SET category = '3C数码'   WHERE category = '数码';

UPDATE t_anchor SET category = '服饰穿搭' WHERE category = '服饰';
UPDATE t_anchor SET category = '食品零食' WHERE category IN ('食品', '零食');
UPDATE t_anchor SET category = '美妆护肤' WHERE category = '美妆';
UPDATE t_anchor SET category = '3C数码'   WHERE category = '数码';
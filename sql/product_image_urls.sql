-- ============================================================
-- 商品在线图片 URL 增量脚本
-- 数据库：electron_db
-- 说明：复用现有 product.image 字段（VARCHAR(200)）直接写入在线图片
--       链接，无需新增字段、无需改 Java/Mapper/HTML，可重复执行（幂等）。
-- 图片：与商品一一匹配的真实商品图（手机/电脑/家电/服饰/食品）
-- 注意：链接为带签名的 CDN 地址，有效期约至 2027-05，过期需重新生成。
-- ============================================================

USE electron_db;

-- 1. 商品表：按主键写入与商品匹配的在线图片 URL
UPDATE product SET image = 'https://aka.doubaocdn.com/l/hmXhYcLSQ9' WHERE id = 1;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/yVXEvvFIk7' WHERE id = 2;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/U8NmtkS4cT' WHERE id = 3;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/Pai2NPUPVZ' WHERE id = 4;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/I68d649RcG' WHERE id = 5;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/E0RBTMTXxe' WHERE id = 6;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/iY4lJZ6NnL' WHERE id = 7;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/dasEntFsSM' WHERE id = 8;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/KNnkjdIzpY' WHERE id = 9;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/2XEbTNAcHM' WHERE id = 10;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/U9esX3SoJB' WHERE id = 11;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/sUMImlqLl0' WHERE id = 12;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/gex7pRgGp5' WHERE id = 13;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/dDr4uUeTBN' WHERE id = 14;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/eSKtupuRTh' WHERE id = 15;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/sib7xVpVCQ' WHERE id = 16;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/aBC5koi1th' WHERE id = 17;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/Ts6T6wqFV0' WHERE id = 18;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/UcqJ2hICEQ' WHERE id = 19;
UPDATE product SET image = 'https://aka.doubaocdn.com/l/AmPlmquNjc' WHERE id = 20;

-- 2. 历史订单明细快照同步图片（让已有订单也显示在线图）
UPDATE orderdetail d
    JOIN product p ON d.pid = p.id
SET d.image = p.image;

-- 3. 验证结果
SELECT id, name, image FROM product ORDER BY id;

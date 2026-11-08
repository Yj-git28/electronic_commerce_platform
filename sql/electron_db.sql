-- ============================================================
-- 电商前台子系统（ch11）数据库初始化脚本
-- 数据库：electron_db，字符集 utf8mb4
-- 使用方法：mysql -uroot -p < electron_db.sql
-- ============================================================

DROP DATABASE IF EXISTS electron_db;
CREATE DATABASE electron_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE electron_db;

-- ------------------------------------------------------------
-- 1. 前台用户表 busertable
-- ------------------------------------------------------------
CREATE TABLE busertable (
    bid       INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户编号',
    bemail    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录邮箱',
    bpwd      VARCHAR(32)  NOT NULL COMMENT '登录密码（MD5）',
    bname     VARCHAR(20)  COMMENT '昵称',
    bphone    VARCHAR(20)  COMMENT '联系电话',
    baddress  VARCHAR(200) COMMENT '默认收货地址',
    bregdate  DATETIME COMMENT '注册时间'
) COMMENT '前台用户表';

-- ------------------------------------------------------------
-- 2. 商品分类表 producttype
-- ------------------------------------------------------------
CREATE TABLE producttype (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类编号',
    typename    VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述'
) COMMENT '商品分类表';

-- ------------------------------------------------------------
-- 3. 商品表 product
-- ------------------------------------------------------------
CREATE TABLE product (
    id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '商品编号',
    name       VARCHAR(100)   NOT NULL COMMENT '商品名称',
    price      DECIMAL(10, 2) NOT NULL COMMENT '销售价格',
    stock      INT DEFAULT 0 COMMENT '库存数量',
    image      VARCHAR(200) DEFAULT '' COMMENT '商品图片路径',
    description TEXT COMMENT '商品描述',
    typeid     INT COMMENT '所属分类编号',
    hot        INT DEFAULT 0 COMMENT '是否热门：1是 0否',
    status     INT DEFAULT 1 COMMENT '上架状态：1上架 0下架',
    createdate DATETIME COMMENT '上架时间',
    CONSTRAINT fk_product_type FOREIGN KEY (typeid) REFERENCES producttype(id)
) COMMENT '商品表';

-- ------------------------------------------------------------
-- 4. 购物车表 cart
-- ------------------------------------------------------------
CREATE TABLE cart (
    id  INT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车编号',
    bid INT NOT NULL COMMENT '用户编号',
    pid INT NOT NULL COMMENT '商品编号',
    num INT NOT NULL COMMENT '购买数量',
    UNIQUE KEY uk_bid_pid (bid, pid),
    CONSTRAINT fk_cart_user FOREIGN KEY (bid) REFERENCES busertable(bid),
    CONSTRAINT fk_cart_product FOREIGN KEY (pid) REFERENCES product(id)
) COMMENT '购物车表';

-- ------------------------------------------------------------
-- 5. 订单主表 orderbase
--    status: 0待发货 1已发货 2已完成 3已取消
-- ------------------------------------------------------------
CREATE TABLE orderbase (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单编号',
    ordernumber VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    bid         INT NOT NULL COMMENT '下单用户编号',
    totalamount DECIMAL(10, 2) COMMENT '订单总金额',
    status      INT DEFAULT 0 COMMENT '订单状态',
    createtime  DATETIME COMMENT '下单时间',
    receiver    VARCHAR(20) COMMENT '收货人',
    phone       VARCHAR(20) COMMENT '收货电话',
    address     VARCHAR(200) COMMENT '收货地址',
    CONSTRAINT fk_order_user FOREIGN KEY (bid) REFERENCES busertable(bid)
) COMMENT '订单主表';

-- ------------------------------------------------------------
-- 6. 订单明细表 orderdetail
-- ------------------------------------------------------------
CREATE TABLE orderdetail (
    id        INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细编号',
    orderid   INT NOT NULL COMMENT '订单编号',
    pid       INT COMMENT '商品编号',
    goodsname VARCHAR(100) COMMENT '商品名称快照',
    price     DECIMAL(10, 2) COMMENT '成交单价快照',
    num       INT COMMENT '购买数量',
    image     VARCHAR(200) COMMENT '商品图片快照',
    CONSTRAINT fk_detail_order FOREIGN KEY (orderid) REFERENCES orderbase(id)
) COMMENT '订单明细表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 测试用户：邮箱 test@test.com  密码 123456（MD5）
INSERT INTO busertable (bemail, bpwd, bname, bphone, baddress, bregdate)
VALUES ('test@test.com', 'e10adc3949ba59abbe56e057f20f883e', '测试用户',
        '13800000000', '四川省成都市金牛区示例路100号', NOW());

-- 商品分类
INSERT INTO producttype (typename, description) VALUES
('手机数码', '智能手机、智能穿戴等数码产品'),
('电脑办公', '笔记本电脑、平板与办公外设'),
('家用电器', '冰箱、洗衣机、空调等大家电'),
('服饰鞋包', '男装、女装、鞋靴与箱包'),
('食品生鲜', '休闲零食、水果与生鲜食材');

-- 商品（image 直接存在线图片 URL，页面非空即显示；为空时自动使用占位图）
INSERT INTO product (name, price, stock, image, description, typeid, hot, status, createdate) VALUES
('星辰 X90 Pro 5G 智能手机 12GB+256GB', 4999.00, 100, 'https://aka.doubaocdn.com/l/hmXhYcLSQ9', '旗舰影像系统，骁龙8系处理器，120Hz曲面屏，支持120W快充。', 1, 1, 1, NOW()),
('极光 Buds 真无线降噪耳机', 799.00, 300, 'https://aka.doubaocdn.com/l/yVXEvvFIk7', '主动降噪，入耳式设计，单次续航8小时，总续航32小时。', 1, 1, 1, NOW()),
('智联 Watch S3 智能手表', 1299.00, 150, 'https://aka.doubaocdn.com/l/U8NmtkS4cT', '全天候血氧心率监测，支持eSIM独立通话与百种运动模式。', 1, 0, 1, NOW()),
('移动电源 20000mAh 快充版', 149.00, 500, 'https://aka.doubaocdn.com/l/Pai2NPUPVZ', '22.5W双向快充，三口输出，可上飞机。', 1, 0, 1, NOW()),
('锐翼 Air14 轻薄笔记本电脑', 5699.00, 80, 'https://aka.doubaocdn.com/l/I68d649RcG', '14英寸2.5K屏，酷睿Ultra处理器，16GB内存+1TB固态，轻至1.3kg。', 2, 1, 1, NOW()),
('云书 Pad 11 平板电脑 8+256GB', 2299.00, 120, 'https://aka.doubaocdn.com/l/E0RBTMTXxe', '11英寸120Hz高刷屏，四扬声器，办公学习娱乐全能。', 2, 0, 1, NOW()),
('静轴机械键盘 87键 青轴', 299.00, 200, 'https://aka.doubaocdn.com/l/iY4lJZ6NnL', '全键无冲，双色注塑键帽，白色背光，Type-C可插拔。', 2, 0, 1, NOW()),
('无线静音鼠标 办公版', 89.00, 400, 'https://aka.doubaocdn.com/l/dasEntFsSM', '静音按键，2.4G无线连接，一节电池续航12个月。', 2, 0, 1, NOW()),
('鲜境 对开门冰箱 520升 风冷无霜', 3899.00, 60, 'https://aka.doubaocdn.com/l/KNnkjdIzpY', '双循环不串味，一级能效，风冷无霜，带母婴变温室。', 3, 1, 1, NOW()),
('暖风 变频滚筒洗衣机 10公斤', 2699.00, 70, 'https://aka.doubaocdn.com/l/2XEbTNAcHM', 'BLDC变频电机，除菌洗，超薄机身，静音脱水。', 3, 0, 1, NOW()),
('静眠 1.5匹壁挂式空调 新一级能效', 2499.00, 90, 'https://aka.doubaocdn.com/l/U9esX3SoJB', '变频冷暖，自清洁，30秒速冷，运行低至18分贝。', 3, 1, 1, NOW()),
('无尘 无线手持吸尘器', 1199.00, 110, 'https://aka.doubaocdn.com/l/sUMImlqLl0', '大吸力长续航，多刷头配置，除螨吸尘一机搞定。', 3, 0, 1, NOW()),
('经典纯棉圆领卫衣 男女同款', 159.00, 300, 'https://aka.doubaocdn.com/l/gex7pRgGp5', '320g重磅纯棉，亲肤透气，多色可选，百搭基础款。', 4, 0, 1, NOW()),
('轻量缓震跑步鞋', 329.00, 240, 'https://aka.doubaocdn.com/l/dDr4uUeTBN', '回弹中底，透气网面，轻量鞋身，日常通勤跑步皆宜。', 4, 1, 1, NOW()),
('商务通勤双肩背包 防泼水', 199.00, 260, 'https://aka.doubaocdn.com/l/eSKtupuRTh', '大容量分层收纳，15.6英寸电脑仓，防泼水面料。', 4, 0, 1, NOW()),
('复古牛仔夹克外套', 259.00, 180, 'https://aka.doubaocdn.com/l/sib7xVpVCQ', '水洗牛仔面料，经典翻领版型，春秋百搭单品。', 4, 0, 1, NOW()),
('每日坚果混合礼盒 750g', 89.90, 600, 'https://aka.doubaocdn.com/l/aBC5koi1th', '30小袋独立包装，多种坚果果干，每日一袋营养均衡。', 5, 1, 1, NOW()),
('阳光玫瑰青提 精品装 2kg', 79.90, 150, 'https://aka.doubaocdn.com/l/Ts6T6wqFV0', '果园现摘，颗粒饱满，脆甜多汁，顺丰冷链配送。', 5, 0, 1, NOW()),
('冷萃黑咖啡液 10颗装', 49.90, 500, 'https://aka.doubaocdn.com/l/UcqJ2hICEQ', '0糖0脂，冷热即溶，一杯唤醒活力清晨。', 5, 0, 1, NOW()),
('手撕面包整箱 1kg', 29.90, 700, 'https://aka.doubaocdn.com/l/AmPlmquNjc', '层层松软，奶香浓郁，独立包装，早餐代餐好选择。', 5, 0, 1, NOW());

-- 演示订单（归属 1 号用户）
INSERT INTO orderbase (ordernumber, bid, totalamount, status, createtime, receiver, phone, address)
VALUES ('EC202611010001', 1, 948.00, 2, '2026-11-01 10:20:30', '测试用户', '13800000000', '四川省成都市金牛区示例路100号');

INSERT INTO orderdetail (orderid, pid, goodsname, price, num, image) VALUES
(1, 2, '极光 Buds 真无线降噪耳机', 799.00, 1, 'https://aka.doubaocdn.com/l/yVXEvvFIk7'),
(1, 19, '冷萃黑咖啡液 10颗装', 49.90, 3, 'https://aka.doubaocdn.com/l/UcqJ2hICEQ');

-- ============================================================
-- 后台管理子系统增量脚本（在已执行 electron_db.sql 的基础上运行）
-- 数据库：electron_db
-- 使用方法：mysql -uroot -proot electron_db < admin_upgrade.sql
-- 脚本可重复执行，不会清空原有数据
-- ============================================================

USE electron_db;

-- ------------------------------------------------------------
-- 1. 管理员表 admintable
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admintable (
    aid        INT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员编号',
    username   VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password   VARCHAR(32) NOT NULL COMMENT '登录密码（MD5，与前台用户一致）',
    realname   VARCHAR(20) COMMENT '姓名',
    createdate DATETIME COMMENT '创建时间'
) COMMENT '后台管理员表';

-- 初始管理员：admin / admin123（MD5 小写）
INSERT INTO admintable (username, password, realname, createdate)
SELECT 'admin', '0192023a7bbd73250516f069df18b500', '系统管理员', NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM admintable WHERE username = 'admin');

-- ------------------------------------------------------------
-- 2. 前台用户表增加账号状态字段（1正常 0禁用）
--    MySQL 8 不支持 ADD COLUMN IF NOT EXISTS，用动态 SQL 兼容重复执行
-- ------------------------------------------------------------
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'electron_db'
      AND TABLE_NAME = 'busertable'
      AND COLUMN_NAME = 'bstatus'
);
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE busertable ADD COLUMN bstatus TINYINT DEFAULT 1 COMMENT ''账号状态：1正常 0禁用'' AFTER baddress',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

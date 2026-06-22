CREATE DATABASE IF NOT EXISTS bank_system DEFAULT CHARACTER SET utf8mb4;

-- 银行账户管理系统 MySQL 数据库脚本 v2

-- 创建数据库
CREATE DATABASE IF NOT EXISTS bank_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bank_system;

-- 账户表（扩展）
DROP TABLE IF EXISTS accounts;
CREATE TABLE accounts (
    account_id VARCHAR(20) PRIMARY KEY COMMENT '账号',
    PASSWORD VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    NAME VARCHAR(50) NOT NULL COMMENT '姓名',
    balance DECIMAL(15, 2) DEFAULT 0.00 COMMENT '余额',
    account_type VARCHAR(20) DEFAULT '储蓄卡' COMMENT '账户类型(储蓄卡/信用卡)',
    is_admin TINYINT(1) DEFAULT 0 COMMENT '是否为管理员',
    is_frozen TINYINT(1) DEFAULT 0 COMMENT '是否冻结(0正常/1冻结)',
    is_locked TINYINT(1) DEFAULT 0 COMMENT '是否锁定(0正常/1锁定)',
    failed_attempts INT DEFAULT 0 COMMENT '连续登录失败次数',
    daily_limit DECIMAL(15, 2) DEFAULT 50000.00 COMMENT '每日限额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_account_id (account_id)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='账户表';

-- 交易记录表（扩展）
DROP TABLE IF EXISTS transactions;
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    account_id VARCHAR(20) NOT NULL COMMENT '账号',
    TYPE VARCHAR(20) NOT NULL COMMENT '交易类型',
    amount DECIMAL(15, 2) NOT NULL COMMENT '金额',
    fee DECIMAL(15, 2) DEFAULT 0.00 COMMENT '手续费',
    description VARCHAR(200) COMMENT '描述',
    related_account_id VARCHAR(20) COMMENT '关联账号(转账时使用)',
    transaction_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
    INDEX idx_account_id (account_id),
    INDEX idx_transaction_time (transaction_time),
    INDEX idx_type (TYPE),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='交易记录表';

-- 操作日志表
DROP TABLE IF EXISTS operation_logs;
CREATE TABLE operation_logs (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    account_id VARCHAR(20) COMMENT '操作账号',
    operation VARCHAR(50) NOT NULL COMMENT '操作类型',
    details VARCHAR(500) COMMENT '操作详情',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_account_id (account_id),
    INDEX idx_operation_time (operation_time)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 定期存款表
DROP TABLE IF EXISTS fixed_deposits;
CREATE TABLE fixed_deposits (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    account_id VARCHAR(20) NOT NULL COMMENT '账号',
    principal DECIMAL(15, 2) NOT NULL COMMENT '本金',
    rate DECIMAL(5, 4) NOT NULL COMMENT '年利率',
    term INT NOT NULL COMMENT '存期(月)',
    interest DECIMAL(15, 2) DEFAULT 0.00 COMMENT '利息',
    maturity_amount DECIMAL(15, 2) NOT NULL COMMENT '到期本息',
    start_date DATE NOT NULL COMMENT '起息日期',
    end_date DATE NOT NULL COMMENT '到期日期',
    STATUS VARCHAR(20) DEFAULT '存期中' COMMENT '状态(存期中/已到期/已取出)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_account_id (account_id),
    INDEX idx_status (STATUS),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='定期存款表';

-- 初始化管理员账号
INSERT INTO accounts (account_id, PASSWORD, NAME, balance, account_type, is_admin, is_frozen, is_locked, daily_limit)
VALUES ('admin', 'admin123', '管理员', 0, '储蓄卡', 1, 0, 0, 0)
ON DUPLICATE KEY UPDATE NAME = '管理员';

-- 验证数据
SELECT * FROM accounts;
SELECT * FROM transactions;
SELECT * FROM operation_logs;
SELECT * FROM fixed_deposits;

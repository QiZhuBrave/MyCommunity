-- =============================================
-- 社区便民服务系统 - 数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS community_service CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE community_service;

-- =============================================
-- 1. 用户表
-- =============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `password` VARCHAR(255) DEFAULT NULL COMMENT '密码（BCrypt加密）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `user_type` TINYINT NOT NULL DEFAULT 0 COMMENT '用户类型：0=普通用户，1=服务者',
  `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '虚拟钱包余额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0=正常，1=禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 服务者认证表
-- =============================================
DROP TABLE IF EXISTS `provider_certification`;
CREATE TABLE `provider_certification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '认证ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `id_card_no` VARCHAR(255) DEFAULT NULL COMMENT '身份证号（加密）',
  `id_card_front_url` VARCHAR(255) DEFAULT NULL COMMENT '身份证正面照',
  `id_card_back_url` VARCHAR(255) DEFAULT NULL COMMENT '身份证背面照',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '认证状态：0=待认证，1=已认证，2=认证失败',
  `ocr_result` TEXT DEFAULT NULL COMMENT 'OCR识别结果JSON',
  `deposit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '保证金状态：0=未缴纳，1=已缴纳',
  `deposit_amount` DECIMAL(10,2) NOT NULL DEFAULT 100.00 COMMENT '保证金金额',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_deposit_status` (`deposit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务者认证表';

-- =============================================
-- 3. 订单表
-- =============================================
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '发单用户ID',
  `provider_id` BIGINT DEFAULT NULL COMMENT '接单服务者ID',
  `title` VARCHAR(100) NOT NULL COMMENT '订单标题',
  `description` TEXT DEFAULT NULL COMMENT '订单描述',
  `pickup_address` VARCHAR(255) DEFAULT NULL COMMENT '取件地址',
  `delivery_address` VARCHAR(255) NOT NULL COMMENT '送达地址',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0=待接单，1=已接单，2=服务中，3=待确认，4=已完成，5=已取消',
  `proof_images` TEXT DEFAULT NULL COMMENT '服务凭证图片JSON数组',
  `accept_time` DATETIME DEFAULT NULL COMMENT '接单时间',
  `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_provider_id` (`provider_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- =============================================
-- 4. 评价表
-- =============================================
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '评价用户ID',
  `provider_id` BIGINT NOT NULL COMMENT '被评价服务者ID',
  `rating` TINYINT NOT NULL COMMENT '评分：1-5星',
  `content` TEXT DEFAULT NULL COMMENT '评价内容',
  `images` TEXT DEFAULT NULL COMMENT '评价图片JSON数组',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_provider_id` (`provider_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- =============================================
-- 5. 交易记录表
-- =============================================
DROP TABLE IF EXISTS `transaction`;
CREATE TABLE `transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` TINYINT NOT NULL COMMENT '交易类型：1=充值，2=订单支付，3=订单收入，4=保证金缴纳，5=保证金退还',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
  `balance_before` DECIMAL(10,2) NOT NULL COMMENT '交易前余额',
  `balance_after` DECIMAL(10,2) NOT NULL COMMENT '交易后余额',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（如订单ID）',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '交易描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='交易记录表';

-- =============================================
-- 6. 管理员表
-- =============================================
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` VARCHAR(50) NOT NULL COMMENT '管理员账号',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- =============================================
-- 初始化数据
-- =============================================

-- 插入默认管理员账号（密码：admin123）
-- BCrypt加密后的密码
INSERT INTO `admin` (`username`, `password`, `nickname`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员');

-- 插入测试用户（邮箱登录，密码：test123）
-- BCrypt加密后的密码
INSERT INTO `user` (`email`, `password`, `nickname`, `balance`, `user_type`) VALUES
('test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试用户1', 1000.00, 0),
('provider@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试服务者1', 1000.00, 1);

-- 插入测试服务者认证记录
INSERT INTO `provider_certification` (`user_id`, `real_name`, `id_card_no`, `status`, `deposit_status`, `deposit_amount`) VALUES
(2, '张三', 'ENCRYPTED_ID_CARD', 1, 1, 100.00);

-- =============================================
-- 完成
-- =============================================
SELECT '数据库初始化完成！' AS message;

ALTER TABLE `user`
    ADD COLUMN `password` VARCHAR(255) DEFAULT NULL COMMENT '密码（BCrypt加密）' AFTER `email`,
    MODIFY COLUMN `phone` VARCHAR(20) DEFAULT NULL,
    DROP INDEX `uk_phone`,
    ADD UNIQUE KEY `uk_email` (`email`);
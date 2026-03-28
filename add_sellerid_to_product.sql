-- 为商品表添加商家ID字段的数据库迁移脚本
-- 执行此脚本前请先备份数据库

USE webshop;

-- 1. 为product表添加sellerid字段
ALTER TABLE `product` 
ADD COLUMN `sellerid` CHAR(20) NULL COMMENT '商家ID' AFTER `type`;

-- 2. 为sellerid字段添加索引（提高查询效率）
ALTER TABLE `product` 
ADD INDEX `idx_product_sellerid` (`sellerid`);

-- 3. 为sellerid字段添加外键约束（可选，如果不需要外键约束可以跳过）
-- ALTER TABLE `product` 
-- ADD CONSTRAINT `fk_product_seller` 
-- FOREIGN KEY (`sellerid`) REFERENCES `user` (`userid`) ON DELETE SET NULL;

-- 4. 将现有商品的sellerid设置为默认商家（如果有默认商家的话）
-- 注意：根据实际情况修改默认商家ID
-- UPDATE `product` SET `sellerid` = '201809281510201943' WHERE `sellerid` IS NULL;

-- 说明：
-- 1. 新注册的商家上架商品时，sellerid会自动设置为当前登录商家的userid
-- 2. 商家只能看到和管理自己上架的商品
-- 3. 商家只能看到包含自己商品的订单
-- 4. 管理员可以看到所有商品和订单


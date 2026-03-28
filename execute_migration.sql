-- 快速执行脚本：为product表添加sellerid字段
-- 请在MySQL客户端或Navicat等工具中执行此脚本

USE webshop;

-- 添加sellerid字段
ALTER TABLE `product` 
ADD COLUMN `sellerid` CHAR(20) NULL COMMENT '商家ID' AFTER `type`;

-- 添加索引
ALTER TABLE `product` 
ADD INDEX `idx_product_sellerid` (`sellerid`);


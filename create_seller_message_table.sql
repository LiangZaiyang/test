-- ============================================
-- 创建用户与商家聊天信息表 seller_message
-- ============================================

-- 如果原来的 message 表存在，先检查是否需要迁移数据
-- 创建新表 seller_message
CREATE TABLE IF NOT EXISTS `seller_message` (
  `fromid` VARCHAR(20) NOT NULL COMMENT '发送者ID',
  `toid` VARCHAR(20) NOT NULL COMMENT '接收者ID',
  `context` VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
  `type` VARCHAR(1) DEFAULT '0' COMMENT '消息状态(0-未读,1-已读)',
  `time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  KEY `idx_fromid` (`fromid`),
  KEY `idx_toid` (`toid`),
  KEY `idx_type` (`type`),
  KEY `idx_time` (`time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户与商家聊天信息表';

-- ============================================
-- 如果原来的 message 表存在且有数据，可以执行以下迁移语句
-- ============================================
-- 注意：执行迁移前请先备份数据！
-- 
-- 步骤1：检查原表是否存在数据
-- SELECT COUNT(*) FROM message;
--
-- 步骤2：如果原表有数据，执行数据迁移（取消下面的注释）
-- INSERT INTO seller_message (fromid, toid, context, type, time)
-- SELECT fromid, toid, context, type, time
-- FROM message;
-- ============================================


-- 用户与商家聊天信息表（使用seller_message表名，避免与admin_message混淆）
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


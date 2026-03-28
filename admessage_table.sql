-- 管理员与用户聊天信息表（新表admessage）
CREATE TABLE IF NOT EXISTS `admessage` (
  `messageid` INT(11) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `fromid` VARCHAR(20) NOT NULL COMMENT '发送者ID',
  `toid` VARCHAR(20) NOT NULL COMMENT '接收者ID',
  `context` VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
  `type` VARCHAR(1) DEFAULT '0' COMMENT '消息状态(0-未读,1-已读)',
  `time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`messageid`),
  KEY `idx_fromid` (`fromid`),
  KEY `idx_toid` (`toid`),
  KEY `idx_type` (`type`),
  KEY `idx_time` (`time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员与用户聊天信息表';


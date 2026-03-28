-- 商品评论表
CREATE TABLE IF NOT EXISTS `review` (
  `reviewid` INT(11) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `userid` CHAR(20) NOT NULL COMMENT '用户ID',
  `productid` INT(11) NOT NULL COMMENT '商品ID',
  `content` VARCHAR(500) DEFAULT NULL COMMENT '评论内容',
  `rating` INT(1) DEFAULT 5 COMMENT '评分(1-5星)',
  `createtime` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`reviewid`),
  KEY `idx_productid` (`productid`),
  KEY `idx_userid` (`userid`),
  CONSTRAINT `fk_review_user` FOREIGN KEY (`userid`) REFERENCES `user` (`userid`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_product` FOREIGN KEY (`productid`) REFERENCES `product` (`productid`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='商品评论表';


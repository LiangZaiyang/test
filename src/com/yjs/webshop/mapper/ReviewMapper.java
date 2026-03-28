package com.yjs.webshop.mapper;

import java.util.List;
import java.util.Map;
import com.yjs.webshop.entity.Review;

public interface ReviewMapper {
    /**
     * 根据商品ID查询评论列表
     */
    List<Review> selectByProductId(Integer productId);
    
    /**
     * 根据评论ID查询评论
     */
    Review selectByPrimaryKey(Integer reviewId);
    
    /**
     * 根据评论ID查询评论（包含用户信息）
     */
    Review selectByPrimaryKeyWithUser(Integer reviewId);
    
    /**
     * 插入评论
     */
    int insert(Review record);
    
    /**
     * 选择性插入评论
     */
    int insertSelective(Review record);
    
    /**
     * 根据评论ID删除评论
     */
    int deleteByPrimaryKey(Integer reviewId);
    
    /**
     * 统计某用户对某商品的评论次数
     */
    int countByUserAndProduct(Map<String, Object> param);
    
    /**
     * 根据商品ID删除所有评论
     */
    int deleteByProductId(Integer productId);
    
    /**
     * 获取商品评论统计信息（平均评分、评论数量）
     */
    Map<String, Object> selectReviewStatistics(Integer productId);
}


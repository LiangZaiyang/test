package com.yjs.webshop.biz;

import java.util.List;
import java.util.Map;

import com.yjs.webshop.entity.Review;

public interface ReviewBiz {
    List<Review> getReviewsByProductId(Integer productId);
    Review getReviewById(Integer reviewId);
    int addReview(Review review);
    int deleteReview(Integer reviewId);
    /**
     * 获取商品评论统计信息（平均评分、评论数量）
     */
    Map<String, Object> getReviewStatistics(Integer productId);
    
    /**
     * 统计用户已购买某商品的数量
     */
    int countUserProductPurchases(String userid, Integer productId);
    
    /**
     * 统计用户对某商品的评论次数
     */
    int countUserProductReviews(String userid, Integer productId);
}

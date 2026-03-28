package com.yjs.webshop.biz.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yjs.webshop.biz.ReviewBiz;
import com.yjs.webshop.entity.Review;
import com.yjs.webshop.mapper.OrdersMapper;
import com.yjs.webshop.mapper.ReviewMapper;

@Service(value="ReviewBiz")
public class ReviewBizImpl implements ReviewBiz {
    @Autowired
    ReviewMapper reviewMapper;
    @Autowired
    OrdersMapper ordersMapper;

    @Override
    public List<Review> getReviewsByProductId(Integer productId) {
        return reviewMapper.selectByProductId(productId);
    }

    @Override
    public Review getReviewById(Integer reviewId) {
        return reviewMapper.selectByPrimaryKeyWithUser(reviewId);
    }

    @Override
    public int addReview(Review review) {
        if (review.getCreateTime() == null) {
            review.setCreateTime(new Date());
        }
        return reviewMapper.insertSelective(review);
    }

    @Override
    public int deleteReview(Integer reviewId) {
        return reviewMapper.deleteByPrimaryKey(reviewId);
    }

    @Override
    public Map<String, Object> getReviewStatistics(Integer productId) {
        Map<String, Object> statistics = reviewMapper.selectReviewStatistics(productId);
        if (statistics == null) {
            statistics = new HashMap<String, Object>();
            statistics.put("reviewCount", 0);
            statistics.put("averageRating", 0.0);
        } else {
            // 确保返回的数据类型正确
            Object reviewCount = statistics.get("reviewCount");
            Object averageRating = statistics.get("averageRating");
            
            if (reviewCount instanceof Number) {
                statistics.put("reviewCount", ((Number) reviewCount).intValue());
            }
            if (averageRating instanceof Number) {
                double avg = ((Number) averageRating).doubleValue();
                statistics.put("averageRating", Math.round(avg * 10.0) / 10.0); // 保留一位小数
            }
        }
        return statistics;
    }

    @Override
    public int countUserProductPurchases(String userid, Integer productId) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("userid", userid);
        p.put("productid", productId);
        Integer cnt = ordersMapper.countUserProductPurchases(p);
        return cnt == null ? 0 : cnt;
    }

    @Override
    public int countUserProductReviews(String userid, Integer productId) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("userid", userid);
        p.put("productid", productId);
        Integer cnt = reviewMapper.countByUserAndProduct(p);
        return cnt == null ? 0 : cnt;
    }
}

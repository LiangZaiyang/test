package com.yjs.webshop.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.yjs.webshop.biz.ReviewBiz;
import com.yjs.webshop.entity.Review;
import com.yjs.webshop.entity.User;

@Controller
public class ReviewController {
	@Autowired
	ReviewBiz reviewBiz;
	
	/**
	 * 获取商品评论列表（AJAX）
	 */
	@RequestMapping(value = "productReviews")
	public void productReviews(Integer productId, HttpServletResponse response) throws IOException {
		response.setContentType("application/json;charset=UTF-8");
		response.setCharacterEncoding("UTF-8");
		PrintWriter out = response.getWriter();
		
		try {
			if (productId != null) {
				List<Review> reviews = reviewBiz.getReviewsByProductId(productId);
				// 手动构建JSON
				StringBuilder json = new StringBuilder();
				json.append("{\"success\":true,\"data\":[");
				boolean first = true;
				for (Review review : reviews) {
					if (!first) {
						json.append(",");
					}
					first = false;
					json.append("{");
					json.append("\"reviewId\":").append(review.getReviewId() != null ? review.getReviewId() : "null").append(",");
					json.append("\"userId\":\"").append(review.getUserId() != null ? review.getUserId() : "").append("\",");
					json.append("\"productId\":").append(review.getProductId() != null ? review.getProductId() : "null").append(",");
					json.append("\"content\":\"").append(escapeJson(review.getContent())).append("\",");
					json.append("\"rating\":").append(review.getRating() != null ? review.getRating() : 5).append(",");
					if (review.getCreateTime() != null) {
						// 使用时间戳，前端可以转换为Date对象
						json.append("\"createTime\":").append(review.getCreateTime().getTime()).append(",");
					} else {
						json.append("\"createTime\":null,");
					}
					if (review.getUser() != null && review.getUser().getUsername() != null) {
						json.append("\"user\":{\"username\":\"").append(escapeJson(review.getUser().getUsername())).append("\"}");
					} else {
						json.append("\"user\":null");
					}
					json.append("}");
				}
				json.append("]}");
				out.print(json.toString());
			} else {
				out.print("{\"success\":false,\"message\":\"商品ID不能为空\",\"data\":[]}");
			}
			out.flush();
		} catch (Exception e) {
			e.printStackTrace();
			String errorMsg = e.getMessage();
			if (errorMsg != null) {
				errorMsg = errorMsg.replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
			} else {
				errorMsg = "未知错误";
			}
			out.print("{\"success\":false,\"message\":\"加载评论失败：" + errorMsg + "\",\"data\":[]}");
			out.flush();
		} finally {
			out.close();
		}
	}
	
	/**
	 * JSON转义工具方法
	 */
	private String escapeJson(String str) {
		if (str == null) {
			return "";
		}
		return str.replace("\\", "\\\\")
				  .replace("\"", "\\\"")
				  .replace("\n", "\\n")
				  .replace("\r", "\\r")
				  .replace("\t", "\\t");
	}
	
	/**
	 * 提交评论
	 */
	@RequestMapping(value = "submitReview")
	public void submitReview(
			@RequestParam(value = "productId", required = true) Integer productId,
			@RequestParam(value = "content", required = true) String content,
			@RequestParam(value = "rating", required = true) Integer rating,
			HttpSession session,
			HttpServletResponse response) throws IOException {
		
		response.setContentType("application/json;charset=UTF-8");
		response.setCharacterEncoding("UTF-8");
		PrintWriter out = response.getWriter();
		
		try {
			User loginUser = (User) session.getAttribute("loginUser");
			if (loginUser == null) {
				out.print("{\"success\":false,\"message\":\"请先登录后再评论！\"}");
				out.flush();
				return;
			}
			
			if (productId == null) {
				out.print("{\"success\":false,\"message\":\"商品ID不能为空！\"}");
				out.flush();
				return;
			}
			
			if (content == null || content.trim().isEmpty()) {
				out.print("{\"success\":false,\"message\":\"评论内容不能为空！\"}");
				out.flush();
				return;
			}
			
			if (rating == null || rating < 1 || rating > 5) {
				out.print("{\"success\":false,\"message\":\"评分必须在1-5星之间！\"}");
				out.flush();
				return;
			}
			
			// 校验购买次数与评论次数：每购买一次，仅可评论一次
			int purchasedCount = reviewBiz.countUserProductPurchases(loginUser.getUserid(), productId);
			int commentedCount = reviewBiz.countUserProductReviews(loginUser.getUserid(), productId);
			if (purchasedCount <= 0) {
				out.print("{\"success\":false,\"message\":\"仅限购买过该商品的用户评论\"}");
				out.flush();
				return;
			}
			if (commentedCount >= purchasedCount) {
				out.print("{\"success\":false,\"message\":\"每次购买仅能评论一次，您已评论完本商品\"}");
				out.flush();
				return;
			}
			
			Review review = new Review();
			review.setProductId(productId);
			review.setContent(content.trim());
			review.setRating(rating);
			review.setUserId(loginUser.getUserid());
			review.setCreateTime(new Date());
			
			int count = reviewBiz.addReview(review);
			if (count > 0) {
				out.print("{\"success\":true,\"message\":\"评论提交成功！\"}");
			} else {
				out.print("{\"success\":false,\"message\":\"评论提交失败，请稍后重试！\"}");
			}
			out.flush();
		} catch (Exception e) {
			e.printStackTrace();
			String errorMsg = e.getMessage();
			if (errorMsg != null) {
				errorMsg = errorMsg.replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
			} else {
				errorMsg = "未知错误";
			}
			out.print("{\"success\":false,\"message\":\"评论提交失败：" + errorMsg + "\"}");
			out.flush();
		} finally {
			out.close();
		}
	}
	
	/**
	 * 删除评论（管理员或评论者本人）
	 */
	@RequestMapping(value = "deleteReview")
	@ResponseBody
	public Map<String, Object> deleteReview(Integer reviewId, HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();
		
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			result.put("success", false);
			result.put("message", "请先登录！");
			return result;
		}
		
		if (reviewId == null) {
			result.put("success", false);
			result.put("message", "评论ID不能为空！");
			return result;
		}
		
		// 检查权限：管理员或评论者本人可以删除
		Review review = reviewBiz.getReviewById(reviewId);
		
		if (review != null) {
			boolean canDelete = loginUser.getType() != null && 
				(loginUser.getType().equals("admin") || 
				 loginUser.getType().equals("seller") ||
				 review.getUserId().equals(loginUser.getUserid()));
			
			if (canDelete) {
				int count = reviewBiz.deleteReview(reviewId);
				if (count > 0) {
					result.put("success", true);
					result.put("message", "评论删除成功！");
				} else {
					result.put("success", false);
					result.put("message", "删除失败，请稍后重试！");
				}
			} else {
				result.put("success", false);
				result.put("message", "您没有权限删除此评论！");
			}
		} else {
			result.put("success", false);
			result.put("message", "评论不存在！");
		}
		
		return result;
	}
}


package com.yjs.webshop.controller;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.yjs.webshop.biz.ChatService;
import com.yjs.webshop.biz.ProductBiz;
import com.yjs.webshop.entity.Product;
import com.yjs.webshop.entity.User;

@Controller
public class ChatController {
	
	@Autowired
	private ChatService chatService;
	
	@Autowired
	private ProductBiz productBiz;
	
	@RequestMapping(value = "chat")
	public void chat(@RequestParam("message") String message, 
	                 HttpSession session, 
	                 HttpServletResponse response) {
		try {
			response.setContentType("application/json;charset=UTF-8");
			response.setCharacterEncoding("UTF-8");
			PrintWriter out = response.getWriter();
			
			User loginUser = (User) session.getAttribute("loginUser");
			if (loginUser == null) {
				Map<String, Object> result = new HashMap<>();
				result.put("success", false);
				result.put("response", "请先登录后再使用聊天功能");
				out.print(convertToJson(result));
				return;
			}
			
			// 调用大模型服务
			String aiResponse = chatService.chat(message, loginUser.getUserid());
			
			// 分析消息，提取商品推荐需求
			List<Product> recommendedProducts = extractProductRecommendations(message, aiResponse);
			
			// 构建返回结果
			Map<String, Object> result = new HashMap<>();
			result.put("success", true);
			result.put("response", aiResponse);
			if (recommendedProducts != null && !recommendedProducts.isEmpty()) {
				List<Map<String, Object>> productList = new ArrayList<>();
				for (Product product : recommendedProducts) {
					Map<String, Object> productMap = new HashMap<>();
					productMap.put("productid", product.getProductid());
					productMap.put("name", product.getName());
					productMap.put("price", product.getPrice());
					productList.add(productMap);
				}
				result.put("products", productList);
			}
			
			out.print(convertToJson(result));
			out.flush();
			
		} catch (Exception e) {
			e.printStackTrace();
			try {
				PrintWriter out = response.getWriter();
				Map<String, Object> result = new HashMap<>();
				result.put("success", false);
				result.put("response", "系统错误，请稍后再试");
				out.print(convertToJson(result));
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
	
	/**
	 * 从用户消息和AI回复中提取商品推荐需求
	 */
	private List<Product> extractProductRecommendations(String userMessage, String aiResponse) {
		List<Product> products = new ArrayList<>();
		
		// 关键词匹配，判断是否需要推荐商品
		String lowerMessage = userMessage.toLowerCase();
		boolean needRecommendation = false;
		
		// 检查是否包含推荐相关的关键词
		if (lowerMessage.contains("推荐") || lowerMessage.contains("介绍") || 
		    lowerMessage.contains("看看") || lowerMessage.contains("有什么") ||
		    lowerMessage.contains("商品") || lowerMessage.contains("产品") ||
		    lowerMessage.contains("买") || lowerMessage.contains("想买") ||
		    lowerMessage.contains("手串") || lowerMessage.contains("家具") || 
		    lowerMessage.contains("摆件") || lowerMessage.contains("木雕")) {
			needRecommendation = true;
		}
		
		// 检查AI回复中是否提到推荐
		if (aiResponse.contains("推荐") || aiResponse.contains("建议") || 
		    aiResponse.contains("商品")) {
			needRecommendation = true;
		}
		
		if (!needRecommendation) {
			return products;
		}
		
		// 根据关键词推荐商品
		if (lowerMessage.contains("手串")) {
			products = productBiz.selectname("手串");
			if (products.size() > 3) {
				products = products.subList(0, 3);
			}
		} else if (lowerMessage.contains("家具")) {
			products = productBiz.selectname("家具");
			if (products.size() > 3) {
				products = products.subList(0, 3);
			}
		} else if (lowerMessage.contains("摆件")) {
			products = productBiz.selectname("摆件");
			if (products.size() > 3) {
				products = products.subList(0, 3);
			}
		} else {
			// 默认推荐：获取所有商品，随机选择3个
			List<Product> allProducts = productBiz.selectall();
			if (allProducts.size() > 0) {
				int count = Math.min(3, allProducts.size());
				// 简单随机选择
				for (int i = 0; i < count && i < allProducts.size(); i++) {
					products.add(allProducts.get(i));
				}
			}
		}
		
		return products;
	}
	
	/**
	 * 简单的JSON转换（避免引入额外依赖）
	 */
	private String convertToJson(Map<String, Object> map) {
		StringBuilder json = new StringBuilder();
		json.append("{");
		boolean first = true;
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			if (!first) {
				json.append(",");
			}
			first = false;
			json.append("\"").append(entry.getKey()).append("\":");
			Object value = entry.getValue();
			if (value == null) {
				json.append("null");
			} else if (value instanceof String) {
				json.append("\"").append(escapeJson((String) value)).append("\"");
			} else if (value instanceof Boolean || value instanceof Number) {
				json.append(value);
			} else if (value instanceof List) {
				json.append("[");
				List<?> list = (List<?>) value;
				boolean listFirst = true;
				for (Object item : list) {
					if (!listFirst) {
						json.append(",");
					}
					listFirst = false;
					if (item instanceof Map) {
						json.append(convertToJson((Map<String, Object>) item));
					} else if (item instanceof String) {
						json.append("\"").append(escapeJson((String) item)).append("\"");
					} else {
						json.append(item);
					}
				}
				json.append("]");
			} else if (value instanceof Map) {
				json.append(convertToJson((Map<String, Object>) value));
			}
		}
		json.append("}");
		return json.toString();
	}
	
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
}


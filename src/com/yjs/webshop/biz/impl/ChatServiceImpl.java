package com.yjs.webshop.biz.impl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;

import com.yjs.webshop.biz.ChatService;

@Service
public class ChatServiceImpl implements ChatService {
	
	// 大模型API配置
	private static final String API_TYPE = "alibaba"; //
	private static final String API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"; // 通义千问API地址
	private static final String API_KEY = "sk-e7a5afdac03f40ab89993c656f42a3aa"; // API Key
	private static final String MODEL = "qwen-plus"; // 模型名称：qwen-plus
	
	@Override
	public String chat(String message, String userId) {
		try {
			// 根据配置选择不同的API
			switch (API_TYPE.toLowerCase()) {

				case "alibaba":
					return alibabaChat(message, userId);
				default:
					return localChat(message, userId);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return "抱歉，我遇到了一些技术问题，但让我尝试为您推荐一些商品。";
		}
	}
	
	/**
	 * 本地智能回复（基于规则和模板）
	 * 如果没有接入真实的大模型API，可以使用这个作为备选方案
	 */
	private String localChat(String message, String userId) {
		String lowerMessage = message.toLowerCase();
		
		// 问候语
		if (lowerMessage.contains("你好") || lowerMessage.contains("您好") || 
		    lowerMessage.contains("hello") || lowerMessage.contains("hi")) {
			return "您好！欢迎来到传统木雕销售系统。我是您的智能助手，可以帮您：\n" +
			       "• 了解传统木雕文化\n" +
			       "• 推荐适合的商品\n" +
			       "• 解答购物疑问\n" +
			       "• 提供购买建议\n\n" +
			       "有什么可以帮您的吗？";
		}
		
		// 关于木雕
		if (lowerMessage.contains("木雕") || lowerMessage.contains("传统")) {
			return "传统木雕是中国传统工艺美术的重要组成部分，历史悠久，技艺精湛。\n" +
			       "我们的商品包括：\n" +
			       "• 手串：精美的木制手串，适合日常佩戴\n" +
			       "• 家具：传统风格的木制家具，实用美观\n" +
			       "• 摆件：精美的木雕摆件，装饰收藏两相宜\n\n" +
			       "您想了解哪一类商品呢？";
		}
		
		// 手串相关
		if (lowerMessage.contains("手串")) {
			return "手串是我们热销的商品之一，采用优质木材制作，工艺精湛。\n" +
			       "手串不仅美观，还有很好的装饰效果。\n" +
			       "我为您推荐几款热门手串，您可以看看是否有喜欢的。";
		}
		
		// 家具相关
		if (lowerMessage.contains("家具")) {
			return "我们的木制家具采用传统工艺制作，既实用又具有收藏价值。\n" +
			       "家具种类丰富，包括桌椅、柜子等。\n" +
			       "让我为您推荐几款精美的家具。";
		}
		
		// 摆件相关
		if (lowerMessage.contains("摆件")) {
			return "木雕摆件是传统工艺的精华，每一件都是艺术品的体现。\n" +
			       "我们的摆件造型精美，适合作为装饰品或收藏品。\n" +
			       "我为您推荐几款精美的摆件。";
		}
		
		// 价格相关
		if (lowerMessage.contains("价格") || lowerMessage.contains("多少钱") || 
		    lowerMessage.contains("贵") || lowerMessage.contains("便宜")) {
			return "我们的商品价格根据材质、工艺和大小有所不同。\n" +
			       "所有商品都是明码标价，您可以在商品详情页查看具体价格。\n" +
			       "我们保证价格公道，品质优良。";
		}
		
		// 购买相关
		if (lowerMessage.contains("买") || lowerMessage.contains("购买") || 
		    lowerMessage.contains("下单") || lowerMessage.contains("订购")) {
			return "购买流程很简单：\n" +
			       "1. 浏览商品，选择您喜欢的\n" +
			       "2. 加入购物车\n" +
			       "3. 结算并填写收货信息\n" +
			       "4. 支付订单\n" +
			       "5. 等待商家发货\n\n" +
			       "需要我为您推荐一些商品吗？";
		}
		
		// 推荐相关
		if (lowerMessage.contains("推荐") || lowerMessage.contains("介绍") || 
		    lowerMessage.contains("看看") || lowerMessage.contains("有什么")) {
			return "好的，我为您推荐一些精选商品。这些商品都是我们平台的热销款，\n" +
			       "品质优良，价格合理。您可以看看是否有喜欢的。";
		}
		
		// 默认回复
		return "感谢您的咨询！关于传统木雕商品，我可以为您提供以下帮助：\n" +
		       "• 商品推荐：我可以根据您的需求推荐合适的商品\n" +
		       "• 文化介绍：了解传统木雕的历史和文化\n" +
		       "• 购买指导：协助您完成购买流程\n\n"
		       ;
	}
	

	
	/**
	 * 阿里通义千问API调用
	 */
	private String alibabaChat(String message, String userId) {
		try {
			URL url = new URL(API_URL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
			conn.setDoOutput(true);
			conn.setConnectTimeout(10000); // 连接超时10秒
			conn.setReadTimeout(30000); // 读取超时30秒
			
			// 构建系统提示词，让AI更好地理解这是一个木雕销售系统的助手
			String systemPrompt = "你是一个传统木雕销售系统的智能助手。你的任务是帮助用户了解传统木雕文化、推荐商品、解答购物疑问。"
					+ "当用户询问商品相关问题时，你可以推荐手串、家具、摆件等木雕商品。"
					+ "请用友好、专业的语气回复用户。";
			
			// 构建请求体（兼容OpenAI格式）
			String requestBody = "{"
					+ "\"model\":\"" + MODEL + "\","
					+ "\"messages\":["
					+ "{\"role\":\"system\",\"content\":\"" + escapeJson(systemPrompt) + "\"},"
					+ "{\"role\":\"user\",\"content\":\"" + escapeJson(message) + "\"}"
					+ "],"
					+ "\"temperature\":0.7,"
					+ "\"max_tokens\":1000"
					+ "}";
			
			// 发送请求
			try (OutputStream os = conn.getOutputStream()) {
				byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
				os.write(input, 0, input.length);
			}
			
			// 检查响应码
			int responseCode = conn.getResponseCode();
			if (responseCode != HttpURLConnection.HTTP_OK) {
				// 读取错误信息
				try (BufferedReader br = new BufferedReader(
				        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
					StringBuilder errorResponse = new StringBuilder();
					String errorLine;
					while ((errorLine = br.readLine()) != null) {
						errorResponse.append(errorLine);
					}
					System.err.println("API调用失败，响应码: " + responseCode);
					System.err.println("错误信息: " + errorResponse.toString());
				}
				// 如果API调用失败，使用本地回复作为备选
				return localChat(message, userId);
			}
			
			// 读取响应
			try (BufferedReader br = new BufferedReader(
			        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
				StringBuilder response = new StringBuilder();
				String responseLine;
				while ((responseLine = br.readLine()) != null) {
					response.append(responseLine);
				}
				
				// 解析JSON响应
				String jsonResponse = response.toString();
				String aiReply = parseAlibabaResponse(jsonResponse);
				
				if (aiReply != null && !aiReply.isEmpty()) {
					return aiReply;
				} else {
					// 如果解析失败，使用本地回复
					return localChat(message, userId);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.err.println("调用通义千问API时发生异常: " + e.getMessage());
			// 异常时使用本地回复作为备选
			return localChat(message, userId);
		}
	}
	
	/**
	 * 解析通义千问API的JSON响应
	 * 响应格式示例：
	 * {
	 *   "choices": [
	 *     {
	 *       "message": {
	 *         "content": "回复内容"
	 *       }
	 *     }
	 *   ]
	 * }
	 */
	private String parseAlibabaResponse(String jsonResponse) {
		try {
			// 简单的JSON解析（提取content字段）
			// 查找 "content" 字段的值
			int contentIndex = jsonResponse.indexOf("\"content\"");
			if (contentIndex == -1) {
				return null;
			}
			
			// 找到content值的位置
			int valueStart = jsonResponse.indexOf("\"", contentIndex + 9) + 1;
			if (valueStart == 0) {
				return null;
			}
			
			// 找到content值的结束位置
			int valueEnd = valueStart;
			boolean escaped = false;
			while (valueEnd < jsonResponse.length()) {
				char c = jsonResponse.charAt(valueEnd);
				if (escaped) {
					escaped = false;
					valueEnd++;
					continue;
				}
				if (c == '\\') {
					escaped = true;
					valueEnd++;
					continue;
				}
				if (c == '"') {
					break;
				}
				valueEnd++;
			}
			
			if (valueEnd > valueStart) {
				String content = jsonResponse.substring(valueStart, valueEnd);
				// 处理转义字符
				content = content.replace("\\n", "\n")
				                 .replace("\\r", "\r")
				                 .replace("\\t", "\t")
				                 .replace("\\\"", "\"")
				                 .replace("\\\\", "\\");
				return content;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	/**
	 * 转义JSON字符串中的特殊字符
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
	
	
	private String openaiChat(String message, String userId) {
		try {
			URL url = new URL(API_URL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
			conn.setDoOutput(true);
			
			// 构建请求体
			String requestBody = "{\"model\":\"gpt-3.5-turbo\",\"messages\":[{\"role\":\"user\",\"content\":\"" + 
			                     message.replace("\"", "\\\"") + "\"}]}";
			
			try (OutputStream os = conn.getOutputStream()) {
				byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
				os.write(input, 0, input.length);
			}
			
			// 读取响应
			try (BufferedReader br = new BufferedReader(
			        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
				StringBuilder response = new StringBuilder();
				String responseLine;
				while ((responseLine = br.readLine()) != null) {
					response.append(responseLine.trim());
				}
				// 解析JSON响应（简化处理）
				return response.toString();
			}
		} catch (Exception e) {
			e.printStackTrace();
			return localChat(message, userId);
		}
	}
}


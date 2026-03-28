package com.yjs.webshop.biz;

public interface ChatService {
	/**
	 * 与大模型进行对话
	 * @param message 用户消息
	 * @param userId 用户ID
	 * @return AI回复
	 */
	String chat(String message, String userId);
}



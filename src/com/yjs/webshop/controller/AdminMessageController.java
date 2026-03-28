package com.yjs.webshop.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.yjs.webshop.biz.AdMessageBiz;
import com.yjs.webshop.biz.UserBiz;
import com.yjs.webshop.entity.AdminMessage;
import com.yjs.webshop.entity.User;

@Controller
public class AdminMessageController {
	@Autowired
	AdMessageBiz adMessageBiz;
	@Autowired
	UserBiz userBiz;
	
	/**
	 * 用户联系管理员
	 */
	@RequestMapping(value="talkAdmin")
	public String talkAdmin(HttpSession session) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null) {
			return "redirect:products.do";
		}
		
		// 查找管理员
		User admin = userBiz.selectByType("admin");
		String adminId = null;
		
		if(admin != null) {
			adminId = admin.getUserid();
		} else {
			// 如果找不到管理员，使用默认的管理员ID（商家ID）
			adminId = "201809281510201943";
		}
		
		// 加载与管理员的消息记录
		try {
			List<AdminMessage> messages = adMessageBiz.selectMessages(loginUser.getUserid(), adminId);
			if(messages == null) {
				messages = new java.util.ArrayList<AdminMessage>();
			}
			session.setAttribute("adminMessages", messages);
			// 将管理员发送给用户的消息标记为已读
			try {
				// 更新管理员发送给当前用户的消息为已读
				adMessageBiz.updateReadMessageByToId(loginUser.getUserid(), adminId);
			} catch (Exception e) {
				// 忽略已读操作错误
			}
			session.setAttribute("adminId", adminId);
			session.setAttribute("loginUser", loginUser);
		} catch (Exception e) {
			// 如果表不存在或其他错误，返回空列表
			e.printStackTrace();
			session.setAttribute("adminMessages", new java.util.ArrayList<AdminMessage>());
			session.setAttribute("adminId", adminId);
		}
		
		return "pages/adminTalk";
	}
	
	/**
	 * 管理员聊天管理（显示所有客户列表）
	 */
	@RequestMapping(value="adminTalk")
	public String adminTalk(HttpSession session, String messagefromid) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null) {
			return "redirect:products.do";
		}
		
		// 验证是否为管理员
		if(loginUser.getType() == null || !loginUser.getType().equals("admin")) {
			return "redirect:products.do";
		}
		
		String adminId = loginUser.getUserid(); // 管理员ID
		
		if(messagefromid == null) {
			// 显示所有客户列表
			List<AdminMessage> messages;
			try {
				messages = adMessageBiz.selectAllMessages();
				if(messages == null) {
					messages = new java.util.ArrayList<AdminMessage>();
				}
			} catch (Exception e) {
				e.printStackTrace();
				messages = new java.util.ArrayList<AdminMessage>();
			}
			Map<String,Boolean> pmap = new HashMap<>();
			Map<String,Integer> unreadCountMap = new HashMap<>();
			Map<String,User> userMap = new HashMap<>(); // 存储用户信息
			
			// 统计每个用户发送给管理员的未读消息数量
			List<Map<String, Object>> unreadCounts;
			try {
				unreadCounts = adMessageBiz.countUnreadMessagesByFromId(adminId);
				if(unreadCounts == null) {
					unreadCounts = new java.util.ArrayList<Map<String, Object>>();
				}
			} catch (Exception e) {
				e.printStackTrace();
				unreadCounts = new java.util.ArrayList<Map<String, Object>>();
			}
			for(Map<String, Object> item : unreadCounts) {
				String fromid = (String) item.get("fromid");
				Object countObj = item.get("unreadCount");
				int count = 0;
				if(countObj instanceof Number) {
					count = ((Number) countObj).intValue();
				}
				unreadCountMap.put(fromid, count);
			}
			
			// 获取所有发送消息的用户
			java.util.Set<String> allUserIds = new java.util.HashSet<>();
			for(AdminMessage message:messages) {
				String fromid = message.getFromid();
				if(!fromid.equals(adminId)) { // 排除管理员自己
					allUserIds.add(fromid);
					pmap.put(fromid, false);
					if(message.getType().equals("0") && message.getToid().equals(adminId)) {
						pmap.put(fromid, true);
					}
				}
			}
			// 确保所有用户都有未读消息数（如果没有统计到，初始化为0）
			for(String userId : allUserIds) {
				if(!unreadCountMap.containsKey(userId)) {
					unreadCountMap.put(userId, 0);
				}
				// 获取用户信息
				try {
					User user = userBiz.selectByPrimaryKey(userId);
					if(user != null) {
						userMap.put(userId, user);
					}
				} catch (Exception e) {
					// 忽略获取用户信息错误
				}
			}
			
			// 统计总未读消息数
			int totalUnread = 0;
			try {
				totalUnread = adMessageBiz.countTotalUnreadMessages(adminId);
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			session.setAttribute("users", pmap.keySet());
			session.setAttribute("usersmap", pmap);
			session.setAttribute("unreadCountMap", unreadCountMap);
			session.setAttribute("totalUnread", totalUnread);
			session.setAttribute("userMap", userMap);
			session.setAttribute("loginUser", loginUser);
			return "pages/adminCustomerTalk";
		}
		
		// 显示与特定客户的聊天记录
		// 将客户发送给管理员的消息标记为已读
		try {
			adMessageBiz.updateReadMessageByToId(adminId, messagefromid);
		} catch (Exception e) {
			// 忽略已读操作错误
		}
		List<AdminMessage> messages;
		try {
			messages = adMessageBiz.selectMessages(adminId, messagefromid);
			if(messages == null) {
				messages = new java.util.ArrayList<AdminMessage>();
			}
		} catch (Exception e) {
			e.printStackTrace();
			messages = new java.util.ArrayList<AdminMessage>();
		}
		session.setAttribute("adminMessages", messages);
		session.setAttribute("messagefromid", messagefromid);
		
		// 获取当前客户信息
		Map<String,User> userMap = new HashMap<>();
		try {
			User customer = userBiz.selectByPrimaryKey(messagefromid);
			if(customer != null) {
				userMap.put(messagefromid, customer);
			}
		} catch (Exception e) {
			// 忽略获取用户信息错误
		}
		
		// 重新统计未读消息数（因为已读操作后数量会变化）
		Map<String,Integer> unreadCountMap = new HashMap<>();
		List<Map<String, Object>> unreadCounts;
		try {
			unreadCounts = adMessageBiz.countUnreadMessagesByFromId(adminId);
			if(unreadCounts == null) {
				unreadCounts = new java.util.ArrayList<Map<String, Object>>();
			}
		} catch (Exception e) {
			e.printStackTrace();
			unreadCounts = new java.util.ArrayList<Map<String, Object>>();
		}
		for(Map<String, Object> item : unreadCounts) {
			String fromid = (String) item.get("fromid");
			Object countObj = item.get("unreadCount");
			int count = 0;
			if(countObj instanceof Number) {
				count = ((Number) countObj).intValue();
			}
			unreadCountMap.put(fromid, count);
		}
		int totalUnread = 0;
		try {
			totalUnread = adMessageBiz.countTotalUnreadMessages(adminId);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		// 重新获取所有客户列表（用于显示在右侧）
		List<AdminMessage> allMessages;
		try {
			allMessages = adMessageBiz.selectAllMessages();
			if(allMessages == null) {
				allMessages = new java.util.ArrayList<AdminMessage>();
			}
		} catch (Exception e) {
			e.printStackTrace();
			allMessages = new java.util.ArrayList<AdminMessage>();
		}
		java.util.Set<String> allUserIds = new java.util.HashSet<>();
		Map<String,Boolean> pmap = new HashMap<>();
		for(AdminMessage message:allMessages) {
			String fromid = message.getFromid();
			if(!fromid.equals(adminId)) {
				allUserIds.add(fromid);
				pmap.put(fromid, false);
				if(message.getType().equals("0") && message.getToid().equals(adminId)) {
					pmap.put(fromid, true);
				}
				// 获取用户信息
				if(!userMap.containsKey(fromid)) {
					try {
						User user = userBiz.selectByPrimaryKey(fromid);
						if(user != null) {
							userMap.put(fromid, user);
						}
					} catch (Exception e) {
						// 忽略获取用户信息错误
					}
				}
			}
		}
		
		session.setAttribute("users", allUserIds);
		session.setAttribute("usersmap", pmap);
		session.setAttribute("unreadCountMap", unreadCountMap);
		session.setAttribute("totalUnread", totalUnread);
		session.setAttribute("userMap", userMap);
		session.setAttribute("loginUser", loginUser);
		
		return "pages/adminCustomerTalk";
	}
	
	/**
	 * 发送管理员消息
	 */
	@RequestMapping(value="adminTalksend")
	public String adminTalksend(AdminMessage message, HttpSession session) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null) {
			return "redirect:products.do";
		}
		
		message.setType("0");//代表未读
		message.setTime(new Date());
		try {
			adMessageBiz.insertSelective(message);
		} catch (Exception e) {
			e.printStackTrace();
			// 如果插入失败，重定向到错误页面或返回
			return "redirect:products.do";
		}
		
		if(loginUser.getType() != null && loginUser.getType().equals("admin")) {
			// 管理员发送消息后，重定向到与客户的聊天页面
			return "redirect:adminTalk.do?messagefromid=" + message.getToid();
		} else {
			// 用户发送消息后，重定向到与管理员的聊天页面
			return "redirect:talkAdmin.do";
		}
	}
}


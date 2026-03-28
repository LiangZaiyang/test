package com.yjs.webshop.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.yjs.webshop.biz.MessageBiz;
import com.yjs.webshop.biz.UserBiz;
import com.yjs.webshop.entity.Message;
import com.yjs.webshop.entity.User;

@Controller
public class MessageController {
	@Autowired
	MessageBiz messageBiz;
	@Autowired
	UserBiz userBiz;
	@RequestMapping(value="talk")
	public String talk(HttpSession session, String sellerid) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null) {
			return "redirect:products.do";
		}
		
		// 如果指定了sellerid，显示与特定商家的聊天记录
		if(sellerid != null && !sellerid.trim().isEmpty()) {
			// 查询客户与指定商家之间的聊天记录
			List<Message> messages = messageBiz.selectMessagesBetweenUsers(loginUser.getUserid(), sellerid);
			session.setAttribute("messages", messages);
			session.setAttribute("sellerid", sellerid);
			
			// 获取商家信息
			User seller = userBiz.selectByPrimaryKey(sellerid);
			if(seller != null) {
				session.setAttribute("seller", seller);
			}
			
			// 将商家发送给客户的消息标记为已读
			// 注意：这里需要更新的是商家发送给客户的消息，即fromid=sellerid, toid=loginUser.getUserid()
			// 但现有的updatereadmessage方法只根据fromid更新，需要添加新方法或修改逻辑
			// 暂时先不处理已读标记，保持原有逻辑
		} else {
			// 如果没有指定sellerid，清除session中的sellerid和seller，显示商家列表
			session.removeAttribute("sellerid");
			session.removeAttribute("seller");
			session.removeAttribute("messages"); // 清除聊天记录，只显示商家列表
			
			// 获取与客户聊过天的所有商家列表
			List<String> sellerIds = messageBiz.selectSellerIdsByCustomerId(loginUser.getUserid());
			Map<String, User> sellerMap = new HashMap<>();
			for(String sid : sellerIds) {
				User seller = userBiz.selectByPrimaryKey(sid);
				if(seller != null) {
					sellerMap.put(sid, seller);
				}
			}
			session.setAttribute("sellerIds", sellerIds);
			session.setAttribute("sellerMap", sellerMap);
		}
		return "pages/talk";
	}
	
	@RequestMapping(value="sellertalk")
	public String sellertalk(HttpSession session,String messagefromid) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null) {
			return "redirect:products.do";
		}
		String sellerId = loginUser.getUserid(); // 商家ID
		
		if(messagefromid==null) {
			List<Message> messages = messageBiz.selectallmessage();
			Map<String,Boolean> pmap = new HashMap<>();
			Map<String,Integer> unreadCountMap = new HashMap<>();
			
			// 统计每个用户发送给商家的未读消息数量
			List<Map<String, Object>> unreadCounts = messageBiz.countUnreadMessagesByFromId(sellerId);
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
			for(Message message:messages) {
				String fromid = message.getFromid();
				if(!fromid.equals(sellerId)) { // 排除商家自己
					allUserIds.add(fromid);
					pmap.put(fromid, false);
					if(message.getType().equals("0") && message.getToid().equals(sellerId)) {
						pmap.put(fromid, true);
					}
				}
			}
			// 确保所有用户都有未读消息数（如果没有统计到，初始化为0）
			for(String userId : allUserIds) {
				if(!unreadCountMap.containsKey(userId)) {
					unreadCountMap.put(userId, 0);
				}
			}
			
			// 统计总未读消息数
			int totalUnread = messageBiz.countTotalUnreadMessages(sellerId);
			
			session.setAttribute("users", pmap.keySet());
			session.setAttribute("usersmap", pmap);
			session.setAttribute("unreadCountMap", unreadCountMap);
			session.setAttribute("totalUnread", totalUnread);
			return "pages/sellertalk";
		}
		messageBiz.updatereadmessage(messagefromid);//已读操作
		List<Message> messages = messageBiz.selectmessage(messagefromid);
		session.setAttribute("messages", messages);
		session.setAttribute("messagefromid", messagefromid);
		
		// 重新统计未读消息数（因为已读操作后数量会变化）
		Map<String,Integer> unreadCountMap = new HashMap<>();
		List<Map<String, Object>> unreadCounts = messageBiz.countUnreadMessagesByFromId(sellerId);
		for(Map<String, Object> item : unreadCounts) {
			String fromid = (String) item.get("fromid");
			Object countObj = item.get("unreadCount");
			int count = 0;
			if(countObj instanceof Number) {
				count = ((Number) countObj).intValue();
			}
			unreadCountMap.put(fromid, count);
		}
		int totalUnread = messageBiz.countTotalUnreadMessages(sellerId);
		session.setAttribute("unreadCountMap", unreadCountMap);
		session.setAttribute("totalUnread", totalUnread);
		
		return "pages/sellertalk";
	}
	@RequestMapping(value="talksend")
	public String talksend(Message message,HttpSession session) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null) {
			return "redirect:";
		}
		message.setType("0");//代表未读
		messageBiz.insertSelective(message);
		if(loginUser.getType()!=null&&loginUser.getType().equals("seller")) {
			return "redirect:sellertalk.do?messagefromid="+message.getToid();
		}
		// 如果是普通用户，检查是否有sellerid，如果有则保持sellerid参数
		String sellerid = (String) session.getAttribute("sellerid");
		if(sellerid != null && !sellerid.trim().isEmpty()) {
			return "redirect:talk.do?sellerid="+sellerid;
		}
		return "redirect:talk.do";
	}

}

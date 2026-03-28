package com.yjs.webshop.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.yjs.webshop.entity.Message;
import com.yjs.webshop.entity.Order;
import com.yjs.webshop.entity.Product;
import com.yjs.webshop.entity.User;
import com.yjs.webshop.util.DateUtil;
import com.yjs.webshop.util.UploadFile;
import com.yjs.webshop.biz.MessageBiz;
import com.yjs.webshop.biz.OrderBiz;
import com.yjs.webshop.biz.ProductBiz;
import com.yjs.webshop.biz.UserBiz;

@Controller
public class UserController {
	@Autowired
	UserBiz userBiz;
	@Autowired
	ProductBiz productBiz;
	@Autowired
	OrderBiz orderBiz;
	@Autowired
	MessageBiz messageBiz;

	@RequestMapping(value = "login")//登录
	public String login(User user, HttpSession session) {
		Map<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("username", user.getUsername());
		paramMap.put("password", user.getPassword());
		User loginUser = userBiz.selectLoginUser(paramMap);
		if (loginUser == null) {
			return "redirect:products.do";
		}
		if(loginUser.getType()!=null&&loginUser.getType().equals("seller")) {
			session.setAttribute("loginUser", loginUser);
			// 只查询当前商家的商品
			List<Product> products = productBiz.selectBySellerId(loginUser.getUserid());
			// 只查询包含当前商家商品的订单
			List<Order> orders = orderBiz.selectOrdersBySellerId(loginUser.getUserid());
			int allnumber=orders.size();
			int notnumber=0;
			for(Order order:orders) {
				if(order.getType()==0) {
					notnumber++;
				}
			}
			session.setAttribute("allnumber", allnumber);
			session.setAttribute("notnumber", notnumber);
			session.setAttribute("products", products);
			return "pages/sellerindex";
		}
		if(loginUser.getType()!=null&&loginUser.getType().equals("admin")) {
			session.setAttribute("loginUser", loginUser);
			return "pages/sellerindex";
		}
		List<Message> messages = messageBiz.selectmessage(loginUser.getUserid());
		for(Message message:messages) {
			if(message.getType().equals("0"))
				session.setAttribute("isnew", true);
		}
		session.setAttribute("loginUser", loginUser);
		return "redirect:products.do";
	}
	@RequestMapping(value = "quickpasswordchat")//登录密码检测
	public void quickpasswordchat(User user, HttpSession session,HttpServletResponse response) throws IOException {
		Map<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("username", user.getUsername());
		paramMap.put("password", user.getPassword());
		User loginUser = userBiz.selectLoginUser(paramMap);
		response.setCharacterEncoding("utf-8");
		PrintWriter out = response.getWriter();
		if (loginUser == null) {
			out.print(0);
		}else{
			out.print(1);
		}
	}

	@RequestMapping(value = "regist")//注册
	public String regist(User user, HttpSession session) {
		user.setUserid(DateUtil.getId());
		user.setCollect(0); // 新增：显式初始化余额为0
		userBiz.insertSelective(user);
		Map<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("username", user.getUsername());
		paramMap.put("password", user.getPassword());
		User loginUser = userBiz.selectLoginUser(paramMap);
		session.setAttribute("loginUser", loginUser);
		return "redirect:products.do";
	}
	@RequestMapping(value = "sellerregist")//商户注册
	public String sellerregist(User user, HttpSession session) {
		User user1 = userBiz.selectusername(user.getUsername());
		if(user1!=null) {
			session.setAttribute("registMsg", "用户名已存在！");
			return "regist";
		}
		user.setUserid(DateUtil.getId());
		user.setType("seller");
		userBiz.insertSelective(user);
		return "redirect:index.do";
	}
	@RequestMapping(value = "logout")//登出、注销
	public String logout(User user, HttpSession session) {
		session.invalidate();
		return "redirect:index.do";
	}
	@RequestMapping(value = "quickusernamechat")//注册用户名检查
	public void quickusernamechat(String username, HttpSession session,HttpServletResponse response) throws IOException {
		User loginUser = (User) session.getAttribute("loginUser");
		User user = userBiz.selectusername(username);
		response.setCharacterEncoding("utf-8");
		PrintWriter out = response.getWriter();
		if(loginUser!=null){
		if (user == null||loginUser.getUsername().equals(username)) {
			out.print(0);
		}else{
			out.print(1);
		}
		}else{
			if (user == null) {
				out.print(0);
			}else{
				out.print(1);
			}
		}
	}
	@RequestMapping(value = "info")//信息展示
	public String info(int type, HttpSession session) {
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			return "redirect:products.do";
		}
		if(type==0){
		    return "pages/infomation";
		}
		if(type==1){
			return "pages/passwordset";
		}
		if(type==2){
			return "redirect:showorder.do";
		}
		return "pages/infomation";
	}
	@RequestMapping(value = "infoset")//信息更新
	public String infoset(User user, HttpSession session, HttpServletRequest request, HttpServletResponse response) {
	    try {
	        // 检查是否是multipart请求（包含文件上传）
	        if (ServletFileUpload.isMultipartContent(request)) {
	            // 处理头像上传
	            String avatarPath = UploadFile.uploadAvatar(user.getUserid(), request, response);
	            if (avatarPath != null) {
	                // 更新用户头像路径
	                user.setAvatar(avatarPath);
	            }
	        }
	        
	        // 更新用户信息
	        userBiz.updateByPrimaryKeySelective(user);
	        
	        // 获取更新后的用户信息
	        User updatedUser = userBiz.selectByPrimaryKey(user.getUserid());
	        session.removeAttribute("loginUser");
	        session.setAttribute("loginUser", updatedUser);
	        
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    
	    return "redirect:info.do?type=0";
	}
	@RequestMapping(value="alluser")
	public String alluser(HttpSession session) {
		List<User> userList = userBiz.showuser();
		session.setAttribute("userList", userList);
		return "pages/allser";
	}
	@RequestMapping(value="balance")//余额充值
	public String balance(String username, String num, HttpSession session) {
		User user = userBiz.selectusername(username);
		if (user == null) {
			session.setAttribute("bmsg", "没有该用户!");
			return "balance";
		}
		// 修复：处理 collect 为 null 的情况
		Integer currentCollect = user.getCollect() != null ? user.getCollect() : 0;
		try {
			int amount = Integer.parseInt(num);
			if (amount <= 0) throw new NumberFormatException();
			user.setCollect(currentCollect + amount);
		} catch (NumberFormatException e) {
			session.setAttribute("bmsg", "充值金额必须为正整数！");
			return "balance";
		}
		userBiz.updateByPrimaryKeySelective(user);
		session.setAttribute("bmsg", "充值成功!");
		return "balance";
	}
}

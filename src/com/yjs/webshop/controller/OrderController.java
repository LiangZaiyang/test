package com.yjs.webshop.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.yjs.webshop.biz.OrderBiz;
import com.yjs.webshop.biz.OrdersBiz;
import com.yjs.webshop.biz.ProductBiz;
import com.yjs.webshop.biz.ProductHomeBiz;
import com.yjs.webshop.biz.UserBiz;
import com.yjs.webshop.entity.Order;
import com.yjs.webshop.entity.Orders;
import com.yjs.webshop.entity.ProductHome;
import com.yjs.webshop.entity.User;
import com.yjs.webshop.util.DateUtil;

@Controller
public class OrderController {
	@Autowired
	OrderBiz orderBiz;
	@Autowired
	ProductHomeBiz productHomeBiz;
	@Autowired
	UserBiz userBiz;
	@Autowired
	OrdersBiz	ordersBiz;
	@Autowired
	ProductBiz productBiz;
	@RequestMapping(value = "cash.do")//结账,生成订单
	public String cash(Order order,HttpSession session,Map map){
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			return "redirect:products.do";
		}
		List<ProductHome> productHomes = productHomeBiz.selectall(loginUser.getUserid());
		if(productHomes.size()==0){
			return "pages/emptycart";
		}
		int totoprice = 0;
		order.setOrderid(DateUtil.getId());
		order.setUseraddr(loginUser.getAddr());
		order.setUsername(loginUser.getUsername());
		for(ProductHome producthome:productHomes){
			totoprice+=producthome.getPrice();
			Orders orders = new Orders();
			orders.setOrderid(order.getOrderid());
			orders.setProductname(producthome.getProductname());
			orders.setPrice(producthome.getPrice());
			orders.setProductid(producthome.getProductid());
			orders.setNumber(producthome.getNumber());
			ordersBiz.insert(orders);
		}
		if(loginUser.getCollect()==null){
			return "error-1";
		}
		if(loginUser.getCollect()<totoprice){
			return "error-1";
		}
		loginUser.setCollect(loginUser.getCollect()-totoprice);
		userBiz.updateByPrimaryKeySelective(loginUser);
		session.removeAttribute("loginUser");
		session.setAttribute("loginUser", loginUser);
		order.setType(0);
		order.setPrice(totoprice);
		order.setUserid(loginUser.getUserid());
		orderBiz.insert(order);
		
		map.put("cartnumber", productHomes.size());
		map.put("totoprice", totoprice);
		map.put("oriderid", order.getOrderid());
		Map rmap = new HashMap<String, String>();
		rmap.put("userid", loginUser.getUserid());
        productHomeBiz.deleteByPrimaryKey(rmap);
		return "success";
	}
	@RequestMapping(value="showorder")
	public String showorder(HttpSession session,Map map){
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			return "redirect:products.do";
		}
		List<Order> orders = orderBiz.selectorder(loginUser.getUserid());
		map.put("orders", orders);
		return "pages/showorder";
	}
	
	@RequestMapping(value="orders")//详细订单信息
	public String orders(HttpSession session,Map map,String orderid,String type){
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			return "redirect:products.do";
		}
		Order order = orderBiz.selectorderbyorderid(orderid);
		if(order == null) {
			return "redirect:products.do";
		}
		
		// 如果是商家，验证订单是否包含自己的商品；管理员可以查看所有订单
		if(loginUser.getType() != null && loginUser.getType().equals("seller")) {
			List<Orders> orderdetals = ordersBiz.select(orderid);
			boolean hasSellerProduct = false;
			for(Orders od : orderdetals) {
				com.yjs.webshop.entity.Product p = productBiz.selectByPrimaryKey(od.getProductid());
				if(p != null && p.getSellerid() != null && p.getSellerid().equals(loginUser.getUserid())) {
					hasSellerProduct = true;
					break;
				}
			}
			if(!hasSellerProduct) {
				return "redirect:sellerorders.do";
			}
		} else if(loginUser.getType() == null || (!loginUser.getType().equals("admin") && !loginUser.getType().equals("seller"))) {
			// 普通用户只能查看自己的订单
			if(!order.getUserid().equals(loginUser.getUserid())) {
				return "redirect:showorder.do";
			}
		}
		
		if(type!=null) {
			List<Orders> orderdetals = ordersBiz.select(orderid);
			map.put("orderdetals", orderdetals);
			map.put("order", order);
			return "pages/sellerordersend";
		}
		List<Orders> orderdetals = ordersBiz.select(orderid);
		map.put("orderdetals", orderdetals);
		map.put("order", order);
		return "pages/trades";
	}
	@RequestMapping(value="sellerorders")//所有订单信息
	public String sellerorders(HttpSession session,Map map){
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			return "redirect:products.do";
		}
		// 如果是商家，只显示自己商品的订单
		if(loginUser.getType() != null && loginUser.getType().equals("seller")) {
			List<Order> orders = orderBiz.selectOrdersBySellerId(loginUser.getUserid());
			map.put("orders", orders);
		} else if(loginUser.getType() != null && loginUser.getType().equals("admin")) {
			// 管理员可以看到所有订单
			List<Order> orders = orderBiz.selectallorder();
			map.put("orders", orders);
		} else {
			return "redirect:products.do";
		}
		return "pages/sellerorders";
	}
	@RequestMapping(value="sendproduct")//订单发货
	public void sendproduct(HttpSession session,String orderid,String tnumber,HttpServletResponse resp) throws IOException{
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser==null){
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("请先登录!");
			return;
		}
		Order order = orderBiz.selectorderbyorderid(orderid);
		if(order == null) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("订单不存在!");
			return;
		}
		// 商家只能操作包含自己商品的订单，管理员可以操作所有订单
		if(loginUser.getType() != null && loginUser.getType().equals("seller")) {
			List<Orders> orderdetals = ordersBiz.select(orderid);
			boolean hasSellerProduct = false;
			for(Orders od : orderdetals) {
				com.yjs.webshop.entity.Product p = productBiz.selectByPrimaryKey(od.getProductid());
				if(p != null && p.getSellerid() != null && p.getSellerid().equals(loginUser.getUserid())) {
					hasSellerProduct = true;
					break;
				}
			}
			if(!hasSellerProduct) {
				resp.setCharacterEncoding("utf-8");
				PrintWriter pw = resp.getWriter();
				pw.print("无权操作该订单!");
				return;
			}
		} else if(loginUser.getType() == null || (!loginUser.getType().equals("admin") && !loginUser.getType().equals("seller"))) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("无权操作!");
			return;
		}
		order.setRemark(tnumber);
		order.setType(1);
		orderBiz.updateByPrimaryKeySelective(order);
		resp.setCharacterEncoding("utf-8");
		PrintWriter pw = resp.getWriter();
		pw.print("发货成功!");
	}
	
	@RequestMapping(value="takeproduct")//订单收货
	public void takeproduct(HttpSession session,String orderid,HttpServletResponse resp) throws IOException{
		Order order = orderBiz.selectorderbyorderid(orderid);
		order.setType(2);
		orderBiz.updateByPrimaryKeySelective(order);
		
		// 获取商家用户（订单中的商家）
		User seller = userBiz.selectByPrimaryKey("201809281510201943");
		
		// 计算提成：订单总金额的5%给管理员，95%给商家
		double totalPrice = order.getPrice();
		double commission = totalPrice * 0.05; // 5%提成
		double sellerAmount = totalPrice * 0.95; // 95%给商家
		
		// 更新商家余额（收到95%）
		if(seller.getCollect() == null) {
			seller.setCollect(0);
		}
		seller.setCollect(seller.getCollect() + (int)Math.round(sellerAmount));
		userBiz.updateByPrimaryKeySelective(seller);
		
		// 更新管理员余额（收到5%提成）
		User admin = userBiz.selectByType("admin");
		if(admin != null) {
			if(admin.getCollect() == null) {
				admin.setCollect(0);
			}
			admin.setCollect(admin.getCollect() + (int)Math.round(commission));
			userBiz.updateByPrimaryKeySelective(admin);
		}
		
		resp.setCharacterEncoding("utf-8");
		PrintWriter pw = resp.getWriter();
		pw.print("收货成功! 商家收到" + (int)Math.round(sellerAmount) + "元，管理员提成" + (int)Math.round(commission) + "元");
	}
	
	@RequestMapping(value="returnorder")//订单退货
	public void returnorder(HttpSession session,String orderid,HttpServletResponse resp) throws IOException{
		User loginUser = (User) session.getAttribute("loginUser");
		if(loginUser == null){
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("请先登录!");
			return;
		}
		
		Order order = orderBiz.selectorderbyorderid(orderid);
		if(order == null) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("订单不存在!");
			return;
		}
		
		// 只有订单所有者可以退货，且订单必须是已完成状态（type=2）
		if(!order.getUserid().equals(loginUser.getUserid())) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("无权操作该订单!");
			return;
		}
		
		if(order.getType() == null || order.getType() != 2) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("只有已完成的订单才能退货!");
			return;
		}
		
		// 检查订单是否已经退货
		if(order.getType() != null && order.getType() == 3) {
			resp.setCharacterEncoding("utf-8");
			PrintWriter pw = resp.getWriter();
			pw.print("该订单已经退货!");
			return;
		}
		
		// 计算退款金额：订单总金额
		int totalPrice = order.getPrice();
		
		// 退回货款给用户
		User user = userBiz.selectByPrimaryKey(order.getUserid());
		if(user.getCollect() == null) {
			user.setCollect(0);
		}
		user.setCollect(user.getCollect() + totalPrice);
		userBiz.updateByPrimaryKeySelective(user);
		
		// 更新session中的用户信息
		if(loginUser.getUserid().equals(user.getUserid())) {
			session.removeAttribute("loginUser");
			session.setAttribute("loginUser", user);
		}
		
		// 从商家账户扣除95%的金额
		User seller = userBiz.selectByPrimaryKey("201809281510201943");
		if(seller != null) {
			if(seller.getCollect() == null) {
				seller.setCollect(0);
			}
			int sellerAmount = (int)Math.round(totalPrice * 0.95);
			seller.setCollect(Math.max(0, seller.getCollect() - sellerAmount)); // 确保余额不为负
			userBiz.updateByPrimaryKeySelective(seller);
		}
		
		// 从管理员账户扣除5%的提成
		User admin = userBiz.selectByType("admin");
		if(admin != null) {
			if(admin.getCollect() == null) {
				admin.setCollect(0);
			}
			int commission = (int)Math.round(totalPrice * 0.05);
			admin.setCollect(Math.max(0, admin.getCollect() - commission)); // 确保余额不为负
			userBiz.updateByPrimaryKeySelective(admin);
		}
		
		// 更新订单状态为退货（type=3）
		order.setType(3);
		orderBiz.updateByPrimaryKeySelective(order);
		
		resp.setCharacterEncoding("utf-8");
		PrintWriter pw = resp.getWriter();
		pw.print("退货成功! 已退回" + totalPrice + "元到您的账户");
	}
}

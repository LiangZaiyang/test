package com.yjs.webshop.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.yjs.webshop.biz.OrderBiz;
import com.yjs.webshop.biz.OrdersBiz;
import com.yjs.webshop.biz.ProductBiz;
import com.yjs.webshop.entity.Order;
import com.yjs.webshop.entity.Orders;
import com.yjs.webshop.entity.Product;
import com.yjs.webshop.entity.User;

@Controller
public class SalesStatisticsController {
	
	@Autowired
	private OrderBiz orderBiz;
	
	@Autowired
	private OrdersBiz ordersBiz;
	
	@Autowired
	private ProductBiz productBiz;
	
	/**
	 * 销售额统计页面（商家端）
	 * @param type 统计类型：month-月销售额，day-日销售额
	 */
	@RequestMapping(value = "salesStatistics")
	public String salesStatistics(@RequestParam(value = "type", defaultValue = "month") String type,
	                              HttpSession session, Map<String, Object> map) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null || (loginUser.getType() != null && !loginUser.getType().equals("seller"))) {
			return "redirect:products.do";
		}
		
		String sellerId = loginUser.getUserid();
		
		// 获取该商家的所有订单
		List<Order> orders = orderBiz.selectOrdersBySellerId(sellerId);
		
		if ("day".equals(type)) {
			// 日销售额统计
			Map<String, Double> dailySales = calculateDailySales(orders, sellerId);
			map.put("statisticsType", "日销售额统计");
			map.put("salesData", dailySales);
			map.put("totalAmount", calculateTotal(dailySales));
			return "pages/dailySalesStatistics";
		} else {
			// 月销售额统计
			Map<String, Double> monthlySales = calculateMonthlySales(orders, sellerId);
			map.put("statisticsType", "月销售额统计");
			map.put("salesData", monthlySales);
			map.put("totalAmount", calculateTotal(monthlySales));
			return "pages/monthlySalesStatistics";
		}
	}
	
	/**
	 * 销售额统计页面（管理员端）
	 * @param type 统计类型：month-月销售额，day-日销售额
	 */
	@RequestMapping(value = "adminSalesStatistics")
	public String adminSalesStatistics(@RequestParam(value = "type", defaultValue = "month") String type,
	                                   HttpSession session, Map<String, Object> map) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null || (loginUser.getType() == null || !loginUser.getType().equals("admin"))) {
			return "redirect:products.do";
		}
		
		// 获取所有订单（管理员可以查看所有订单）
		List<Order> orders = orderBiz.selectallorder();
		
		if ("day".equals(type)) {
			// 日销售额统计（所有商家）
			Map<String, Double> dailySales = calculateAdminDailySales(orders);
			map.put("statisticsType", "日销售额统计（全平台）");
			map.put("salesData", dailySales);
			map.put("totalAmount", calculateTotal(dailySales));
			return "pages/dailySalesStatistics";
		} else {
			// 月销售额统计（所有商家）
			Map<String, Double> monthlySales = calculateAdminMonthlySales(orders);
			map.put("statisticsType", "月销售额统计（全平台）");
			map.put("salesData", monthlySales);
			map.put("totalAmount", calculateTotal(monthlySales));
			return "pages/monthlySalesStatistics";
		}
	}
	
	/**
	 * 计算日销售额
	 */
	private Map<String, Double> calculateDailySales(List<Order> orders, String sellerId) {
		Map<String, Double> dailySales = new LinkedHashMap<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		// 获取最近30天的日期
		Calendar cal = Calendar.getInstance();
		for (int i = 29; i >= 0; i--) {
			cal.setTime(new Date());
			cal.add(Calendar.DAY_OF_MONTH, -i);
			String dateStr = sdf.format(cal.getTime());
			dailySales.put(dateStr, 0.0);
		}
		
		// 统计每日销售额（只统计已收货的订单，type=2，排除退货订单type=3）
		for (Order order : orders) {
			if (order.getType() != null && order.getType() == 2) {
				// 从orderid中提取日期（格式：yyyyMMddHHmmss）
				String orderId = order.getOrderid();
				if (orderId != null && orderId.length() >= 8) {
					String year = orderId.substring(0, 4);
					String month = orderId.substring(4, 6);
					String day = orderId.substring(6, 8);
					String dateStr = year + "-" + month + "-" + day;
					
					// 检查是否在最近30天内
					if (dailySales.containsKey(dateStr)) {
						// 计算该订单中该商家商品的销售额
						double sellerAmount = calculateSellerAmountInOrder(orderId, sellerId);
						if (sellerAmount > 0) {
							Double currentAmount = dailySales.get(dateStr);
							if (currentAmount == null) {
								currentAmount = 0.0;
							}
							// 商家收到95%的销售额，保留两位小数
							double amount = currentAmount + (sellerAmount * 0.95);
							dailySales.put(dateStr, roundToTwoDecimals(amount));
						}
					}
				}
			}
		}
		
		return dailySales;
	}
	
	/**
	 * 计算月销售额
	 */
	private Map<String, Double> calculateMonthlySales(List<Order> orders, String sellerId) {
		Map<String, Double> monthlySales = new LinkedHashMap<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		
		// 获取最近12个月的日期
		Calendar cal = Calendar.getInstance();
		for (int i = 11; i >= 0; i--) {
			cal.setTime(new Date());
			cal.add(Calendar.MONTH, -i);
			String monthStr = sdf.format(cal.getTime());
			monthlySales.put(monthStr, 0.0);
		}
		
		// 统计每月销售额（只统计已收货的订单，type=2，排除退货订单type=3）
		for (Order order : orders) {
			if (order.getType() != null && order.getType() == 2) {
				// 从orderid中提取月份（格式：yyyyMMddHHmmss）
				String orderId = order.getOrderid();
				if (orderId != null && orderId.length() >= 6) {
					String year = orderId.substring(0, 4);
					String month = orderId.substring(4, 6);
					String monthStr = year + "-" + month;
					
					// 检查是否在最近12个月内
					if (monthlySales.containsKey(monthStr)) {
						// 计算该订单中该商家商品的销售额
						double sellerAmount = calculateSellerAmountInOrder(orderId, sellerId);
						if (sellerAmount > 0) {
							Double currentAmount = monthlySales.get(monthStr);
							if (currentAmount == null) {
								currentAmount = 0.0;
							}
							// 商家收到95%的销售额，保留两位小数
							double amount = currentAmount + (sellerAmount * 0.95);
							monthlySales.put(monthStr, roundToTwoDecimals(amount));
						}
					}
				}
			}
		}
		
		return monthlySales;
	}
	
	/**
	 * 计算订单中该商家商品的销售额
	 */
	private double calculateSellerAmountInOrder(String orderId, String sellerId) {
		try {
			List<Orders> orderDetails = ordersBiz.select(orderId);
			double sellerAmount = 0.0;
			
			for (Orders orderDetail : orderDetails) {
				Product product = productBiz.selectByPrimaryKey(orderDetail.getProductid());
				if (product != null && product.getSellerid() != null && 
				    product.getSellerid().equals(sellerId)) {
					// 该商品属于该商家，累加销售额（商品单价 * 数量）
					if (orderDetail.getPrice() != null && orderDetail.getNumber() != null) {
						sellerAmount += orderDetail.getPrice() * orderDetail.getNumber();
					}
				}
			}
			
			return sellerAmount;
		} catch (Exception e) {
			e.printStackTrace();
			return 0.0;
		}
	}
	
	/**
	 * 计算管理员端的日销售额（所有商家）
	 */
	private Map<String, Double> calculateAdminDailySales(List<Order> orders) {
		Map<String, Double> dailySales = new LinkedHashMap<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		// 获取最近30天的日期
		Calendar cal = Calendar.getInstance();
		for (int i = 29; i >= 0; i--) {
			cal.setTime(new Date());
			cal.add(Calendar.DAY_OF_MONTH, -i);
			String dateStr = sdf.format(cal.getTime());
			dailySales.put(dateStr, 0.0);
		}
		
		// 统计每日销售额（只统计已收货的订单，type=2，排除退货订单type=3）
		for (Order order : orders) {
			if (order.getType() != null && order.getType() == 2) {
				// 从orderid中提取日期（格式：yyyyMMddHHmmss）
				String orderId = order.getOrderid();
				if (orderId != null && orderId.length() >= 8) {
					String year = orderId.substring(0, 4);
					String month = orderId.substring(4, 6);
					String day = orderId.substring(6, 8);
					String dateStr = year + "-" + month + "-" + day;
					
					// 检查是否在最近30天内
					if (dailySales.containsKey(dateStr)) {
						Double currentAmount = dailySales.get(dateStr);
						if (currentAmount == null) {
							currentAmount = 0.0;
						}
						// 管理员查看的是订单总金额（包含平台提成），保留两位小数
						double amount = currentAmount + (order.getPrice() != null ? order.getPrice() : 0);
						dailySales.put(dateStr, roundToTwoDecimals(amount));
					}
				}
			}
		}
		
		return dailySales;
	}
	
	/**
	 * 计算管理员端的月销售额（所有商家）
	 */
	private Map<String, Double> calculateAdminMonthlySales(List<Order> orders) {
		Map<String, Double> monthlySales = new LinkedHashMap<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		
		// 获取最近12个月的日期
		Calendar cal = Calendar.getInstance();
		for (int i = 11; i >= 0; i--) {
			cal.setTime(new Date());
			cal.add(Calendar.MONTH, -i);
			String monthStr = sdf.format(cal.getTime());
			monthlySales.put(monthStr, 0.0);
		}
		
		// 统计每月销售额（只统计已收货的订单，type=2，排除退货订单type=3）
		for (Order order : orders) {
			if (order.getType() != null && order.getType() == 2) {
				// 从orderid中提取月份（格式：yyyyMMddHHmmss）
				String orderId = order.getOrderid();
				if (orderId != null && orderId.length() >= 6) {
					String year = orderId.substring(0, 4);
					String month = orderId.substring(4, 6);
					String monthStr = year + "-" + month;
					
					// 检查是否在最近12个月内
					if (monthlySales.containsKey(monthStr)) {
						Double currentAmount = monthlySales.get(monthStr);
						if (currentAmount == null) {
							currentAmount = 0.0;
						}
						// 管理员查看的是订单总金额（包含平台提成），保留两位小数
						double amount = currentAmount + (order.getPrice() != null ? order.getPrice() : 0);
						monthlySales.put(monthStr, roundToTwoDecimals(amount));
					}
				}
			}
		}
		
		return monthlySales;
	}
	
	/**
	 * 保留两位小数
	 */
	private double roundToTwoDecimals(double value) {
		BigDecimal bd = new BigDecimal(value);
		bd = bd.setScale(2, RoundingMode.HALF_UP);
		return bd.doubleValue();
	}
	
	/**
	 * 计算总销售额
	 */
	private Double calculateTotal(Map<String, Double> salesData) {
		double total = 0.0;
		for (Double amount : salesData.values()) {
			if (amount != null) {
				total += amount;
			}
		}
		return roundToTwoDecimals(total);
	}
}


package com.yjs.webshop.biz;

import java.util.List;

import com.yjs.webshop.entity.Order;

public interface OrderBiz {
	Order selectorderbyorderid(String orderid);
	List<Order> selectorder(String userid);
	int insertSelective(Order record);
	int insert(Order record);
	List<Order> selectallorder();
	List<Order> selectOrdersBySellerId(String sellerid);
	int updateByPrimaryKeySelective(Order record);
}

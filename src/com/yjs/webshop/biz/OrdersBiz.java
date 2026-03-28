package com.yjs.webshop.biz;

import java.util.List;

import com.yjs.webshop.entity.Orders;

public interface OrdersBiz {
	List<Orders> select(String orderid);
	int insert(Orders record);
}

package com.yjs.webshop.mapper;


import java.util.List;
import java.util.Map;

import com.yjs.webshop.entity.Orders;

public interface OrdersMapper {
	List<Orders> select(String orderid);
    int insert(Orders record);

    int insertSelective(Orders record);

    /**
     * 统计用户购买某商品的数量（订单明细数量求和）
     */
    Integer countUserProductPurchases(Map<String, Object> param);
}
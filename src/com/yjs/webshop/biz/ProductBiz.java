package com.yjs.webshop.biz;

import java.util.List;

import com.yjs.webshop.entity.Product;

public interface ProductBiz {
	String selectlastproductid();
	List<Product> selectall();
	Product selectByPrimaryKey(Integer productid);
	List<Product> selectname(String name);
	List<Product> selectBySellerId(String sellerid);
	int updateByPrimaryKeySelective(Product record);
	int insertSelective(Product record);
	int deleteByPrimaryKey(Integer productid);



}

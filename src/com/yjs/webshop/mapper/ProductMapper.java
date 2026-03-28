package com.yjs.webshop.mapper;


import java.util.List;

import com.yjs.webshop.entity.Product;

public interface ProductMapper {
	String selectlastproductid();
	List<Product> selectname(String name);
	List<Product> selectall();
	List<Product> selectBySellerId(String sellerid);


    int insert(Product record);

    int insertSelective(Product record);

    Product selectByPrimaryKey(Integer productid);

    int updateByPrimaryKeySelective(Product record);

    int updateByPrimaryKey(Product record);

    int deleteByPrimaryKey(Integer integer);


}
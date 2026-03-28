package com.yjs.webshop.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.yjs.webshop.biz.ProductBiz;
import com.yjs.webshop.biz.ProductHomeBiz;
import com.yjs.webshop.entity.Product;
import com.yjs.webshop.entity.User;
import com.yjs.webshop.util.UploadFile;

@Controller
public class ProductController {
	@Autowired
	ProductBiz productBiz;
	@Autowired
	ProductHomeBiz productHomeBiz;

	@RequestMapping(value = "index") // 展示全部商品
	public String index(HttpSession session, Map map) {
		User loginUser = (User) session.getAttribute("loginUser");
		List<Product> products = productBiz.selectall();
		List<Product> dayproducts = new ArrayList<>();
		Date date = new Date();
		for (Product pro : products) {// 添加每日精选商品
			if ((pro.getProductid() % 10) == (date.getDate() % 10)) {
				dayproducts.add(pro);
				if (dayproducts.size() == 3) {// 根据商品id最后一位对应每天日期的最后一位，只添加三个每日推荐
					break;
				}
			}

		}
		session.setAttribute("dayproducts", dayproducts);
		if (loginUser != null) {
			String i = productHomeBiz.selectnumber(loginUser.getUserid());
			if (i != null) {
				map.put("cartnumber", i);
			}
		}
		return "pages/index";
	}

	@RequestMapping(value = "products") // 展示全部商品
	public String products(HttpSession session, Map map) {
		User loginUser = (User) session.getAttribute("loginUser");
		List<Product> products = productBiz.selectall();
		session.setAttribute("products", products);
		if (loginUser != null) {
			String i = productHomeBiz.selectnumber(loginUser.getUserid());
			map.put("cartnumber", i);
		}
		map.remove("name");
		return "pages/computers";
	}

	@RequestMapping(value = "productdetail") // 展示商品细节
	public String productdetail(HttpSession session, int productid, Map map) {
		Product product = productBiz.selectByPrimaryKey(productid);
		session.setAttribute("product", product);
		// 将productid放入map，供页面使用
		map.put("product", product);
		return "pages/computer";
	}

	@RequestMapping(value = "productsucah") // 搜索商品
	public String productsucah(HttpSession session, String name) {
		// 如果搜索"家具"，同时搜索"家具"和"椅子"相关的商品
		if (name != null && name.equals("家具")) {
			// 搜索包含"家具"或"椅"的商品（模糊查询）
			List<Product> products1 = productBiz.selectname("家具");
			List<Product> products2 = productBiz.selectname("椅");
			// 合并结果并去重
			Set<Integer> productIds = new HashSet<>();
			List<Product> products = new ArrayList<>();
			for (Product p : products1) {
				if (!productIds.contains(p.getProductid())) {
					productIds.add(p.getProductid());
					products.add(p);
				}
			}
			for (Product p : products2) {
				if (!productIds.contains(p.getProductid())) {
					productIds.add(p.getProductid());
					products.add(p);
				}
			}
			session.setAttribute("products", products);
			session.setAttribute("name", name);
		} else {
			// 其他搜索使用模糊查询（已支持）
			List<Product> products = productBiz.selectname(name);
			session.setAttribute("products", products);
			session.setAttribute("name", name);
		}
		return "pages/computers";
	}

	@RequestMapping(value = "sellerproduct") // 卖家维护的信息页面提供商品信息
	public String sellerproduct(HttpSession session, Map map) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:products.do";
		}
		// 商家只能看到自己的商品，管理员可以看到所有商品
		if (loginUser.getType() != null && loginUser.getType().equals("seller")) {
			List<Product> products = productBiz.selectBySellerId(loginUser.getUserid());
			session.setAttribute("products", products);
		} else if (loginUser.getType() != null && loginUser.getType().equals("admin")) {
			// 管理员可以看到所有商品
			List<Product> products = productBiz.selectall();
			session.setAttribute("products", products);
		} else {
			return "redirect:products.do";
		}
		return "pages/sellermin";
	}

	@RequestMapping(value = "sellerdetails") // 卖家上架商品信息，提供商品详细信息
	public String sellerdetails(HttpSession session, String productid) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:products.do";
		}
		// 如果是新上架商品（productid为空），管理员不能访问
		if (productid == null) {
			if (loginUser.getType() != null && loginUser.getType().equals("admin")) {
				return "redirect:sellerproduct.do";
			}
			session.removeAttribute("msg");
			session.removeAttribute("product");
			return "pages/sellerdetails";
		}
		// 查看或编辑已有商品，管理员和商家都可以访问
		session.removeAttribute("msg");
		int id = Integer.valueOf(productid);
		Product product = productBiz.selectByPrimaryKey(id);
		if (product == null) {
			session.setAttribute("msg", "商品不存在！");
			return "redirect:sellerproduct.do";
		}
		// 商家只能访问自己的商品，管理员可以访问所有商品
		if (loginUser.getType() != null && loginUser.getType().equals("seller")) {
			if (product.getSellerid() != null && !product.getSellerid().equals(loginUser.getUserid())) {
				session.setAttribute("msg", "无权访问该商品！");
				return "redirect:sellerproduct.do";
			}
		}
		session.setAttribute("product", product);
		return "pages/sellerdetails";
	}


	@RequestMapping(value = "sellerdetailsupdata") // 卖家上架商品，修改商品详细信息
	public String sellerdetailsupdata(HttpSession session, HttpServletRequest req, HttpServletResponse resp) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:products.do";
		}
		Product product = new Product();
		product = UploadFile.uploadFile(productBiz.selectlastproductid(), req, resp);
		
		if (product.getTtype() == null) {
			// 新上架商品 - 管理员不能上架新商品
			if (loginUser.getType() != null && loginUser.getType().equals("admin")) {
				return "redirect:sellerproduct.do";
			}
			if (loginUser.getType() != null && loginUser.getType().equals("seller")) {
				// 商家上架商品，自动关联当前商家
				product.setSellerid(loginUser.getUserid());
				productBiz.insertSelective(product);
				session.setAttribute("product", product);
				session.setAttribute("msg", "上架成功！");
				return "pages/sellerdetails";
			} else {
				return "redirect:sellerproduct.do";
			}
		} else {
			// 修改商品 - 管理员可以修改商品
			Product existingProduct = productBiz.selectByPrimaryKey(product.getProductid());
			if (existingProduct == null) {
				session.setAttribute("msg", "商品不存在！");
				return "redirect:sellerproduct.do";
			}
			// 商家只能修改自己的商品，管理员可以修改所有商品
			if (loginUser.getType() != null && loginUser.getType().equals("seller")) {
				if (existingProduct.getSellerid() != null && !existingProduct.getSellerid().equals(loginUser.getUserid())) {
					session.setAttribute("msg", "无权修改该商品！");
					return "redirect:sellerproduct.do";
				}
				// 确保商家ID不被修改
				product.setSellerid(loginUser.getUserid());
			} else if (loginUser.getType() != null && loginUser.getType().equals("admin")) {
				// 管理员修改商品时，保持原有的sellerid
				product.setSellerid(existingProduct.getSellerid());
			}
			productBiz.updateByPrimaryKeySelective(product);
			session.setAttribute("product", product);
			session.setAttribute("msg", "修改成功！");
			return "pages/sellerdetails";
		}
	}

	@RequestMapping(value = "deleteproduct") // 下架商品，删除商品
	public String deleteproduct(HttpSession session, Integer productid) {
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:products.do";
		}
		if (productid != null) {
			Product product = productBiz.selectByPrimaryKey(productid);
			if (product == null) {
				session.setAttribute("msg", "商品不存在！");
				return "redirect:sellerproduct.do";
			}
			// 商家只能删除自己的商品，管理员可以删除所有商品
			if (loginUser.getType() != null && loginUser.getType().equals("seller")) {
				if (product.getSellerid() != null && !product.getSellerid().equals(loginUser.getUserid())) {
					session.setAttribute("msg", "无权删除该商品！");
					return "redirect:sellerproduct.do";
				}
			}
			productBiz.deleteByPrimaryKey(productid);
			session.setAttribute("msg", "商品下架成功！");
			// 清除当前商品信息
			session.removeAttribute("product");
			// 返回商品列表页面
			return "redirect:sellerproduct.do";
		}
		return "pages/sellerdetails";
	}


}

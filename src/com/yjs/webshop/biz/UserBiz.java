package com.yjs.webshop.biz;

import java.util.List;
import java.util.Map;

import com.yjs.webshop.entity.User;

public interface UserBiz {
	List<User> showuser();
	User selectLoginUser(Map map);
	User selectusername(String username);
	int insertSelective(User record);
	int updateByPrimaryKeySelective(User record);
    User selectByPrimaryKey(String userid);
    
    /**
     * 根据用户类型查找用户（用于查找管理员）
     */
    User selectByType(String type);
}

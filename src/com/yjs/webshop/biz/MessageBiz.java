package com.yjs.webshop.biz;

import java.util.List;
import java.util.Map;

import com.yjs.webshop.entity.Message;

public interface MessageBiz {
	List<Message> selectmessage(String fromid);
	List<Message> selectallmessage();
	int updatereadmessage(String fromid);
	int insert(Message record);

    int insertSelective(Message record);
    
    /**
     * 根据发送者和接收者查询聊天记录
     * @param fromid 发送者ID
     * @param toid 接收者ID
     * @return 聊天记录列表
     */
    List<Message> selectMessagesBetweenUsers(String fromid, String toid);
    
    /**
     * 统计发送给指定用户的未读消息数量（按发送者分组）
     */
    List<Map<String, Object>> countUnreadMessagesByFromId(String toid);
    
    /**
     * 统计发送给指定用户的总未读消息数量
     */
    int countTotalUnreadMessages(String toid);
    
    /**
     * 获取与指定客户聊过天的所有商家ID列表
     * @param customerId 客户ID
     * @return 商家ID列表
     */
    List<String> selectSellerIdsByCustomerId(String customerId);
}

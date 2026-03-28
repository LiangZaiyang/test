package com.yjs.webshop.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.yjs.webshop.entity.Message;

public interface MessageMapper {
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
    List<Message> selectMessagesBetweenUsers(@Param("fromid") String fromid, @Param("toid") String toid);
    
    /**
     * 统计发送给指定用户的未读消息数量（按发送者分组）
     * @param toid 接收者ID（商家ID）
     * @return 返回Map，key为发送者ID，value为未读消息数量
     */
    List<Map<String, Object>> countUnreadMessagesByFromId(String toid);
    
    /**
     * 统计发送给指定用户的总未读消息数量
     * @param toid 接收者ID（商家ID）
     * @return 未读消息总数
     */
    int countTotalUnreadMessages(String toid);
    
    /**
     * 获取与指定客户聊过天的所有商家ID列表
     * @param customerId 客户ID
     * @return 商家ID列表
     */
    List<String> selectSellerIdsByCustomerId(String customerId);
}
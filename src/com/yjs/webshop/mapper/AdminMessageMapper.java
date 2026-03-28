package com.yjs.webshop.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.yjs.webshop.entity.AdminMessage;

public interface AdminMessageMapper {
    /**
     * 根据发送者和接收者查询消息列表
     * @param fromid 发送者ID
     * @param toid 接收者ID
     */
    List<AdminMessage> selectMessages(@Param("fromid") String fromid, @Param("toid") String toid);
    
    /**
     * 查询所有消息
     */
    List<AdminMessage> selectAllMessages();
    
    /**
     * 根据接收者ID查询所有消息（用于显示客户列表）
     */
    List<AdminMessage> selectMessagesByToId(String toid);
    
    /**
     * 插入消息
     */
    int insert(AdminMessage record);
    
    /**
     * 选择性插入消息
     */
    int insertSelective(AdminMessage record);
    
    /**
     * 更新消息为已读状态（根据发送者ID）
     */
    int updateReadMessage(String fromid);
    
    /**
     * 更新接收者收到的消息为已读状态（根据接收者ID和发送者ID）
     */
    int updateReadMessageByToId(@Param("toid") String toid, @Param("fromid") String fromid);
    
    /**
     * 统计发送给指定用户的未读消息数量（按发送者分组）
     */
    List<Map<String, Object>> countUnreadMessagesByFromId(String toid);
    
    /**
     * 统计发送给指定用户的总未读消息数量
     */
    int countTotalUnreadMessages(String toid);
}


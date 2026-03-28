package com.yjs.webshop.biz.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yjs.webshop.biz.AdminMessageBiz;
import com.yjs.webshop.entity.AdminMessage;
import com.yjs.webshop.mapper.AdminMessageMapper;

@Service(value="AdminMessageBiz")
public class AdminMessageBizImpl implements AdminMessageBiz {
    @Autowired
    AdminMessageMapper adminMessageMapper;

    @Override
    public List<AdminMessage> selectMessages(String fromid, String toid) {
        return adminMessageMapper.selectMessages(fromid, toid);
    }

    @Override
    public List<AdminMessage> selectAllMessages() {
        return adminMessageMapper.selectAllMessages();
    }

    @Override
    public List<AdminMessage> selectMessagesByToId(String toid) {
        return adminMessageMapper.selectMessagesByToId(toid);
    }

    @Override
    public int insert(AdminMessage record) {
        return adminMessageMapper.insert(record);
    }

    @Override
    public int insertSelective(AdminMessage record) {
        return adminMessageMapper.insertSelective(record);
    }

    @Override
    public int updateReadMessage(String fromid) {
        return adminMessageMapper.updateReadMessage(fromid);
    }

    @Override
    public int updateReadMessageByToId(String toid, String fromid) {
        return adminMessageMapper.updateReadMessageByToId(toid, fromid);
    }

    @Override
    public List<Map<String, Object>> countUnreadMessagesByFromId(String toid) {
        return adminMessageMapper.countUnreadMessagesByFromId(toid);
    }

    @Override
    public int countTotalUnreadMessages(String toid) {
        return adminMessageMapper.countTotalUnreadMessages(toid);
    }
}


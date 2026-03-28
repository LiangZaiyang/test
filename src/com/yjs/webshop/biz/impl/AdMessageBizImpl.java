package com.yjs.webshop.biz.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yjs.webshop.biz.AdMessageBiz;
import com.yjs.webshop.entity.AdminMessage;
import com.yjs.webshop.mapper.AdMessageMapper;

@Service(value="AdMessageBiz")
public class AdMessageBizImpl implements AdMessageBiz {
    @Autowired
    AdMessageMapper adMessageMapper;

    @Override
    public List<AdminMessage> selectMessages(String fromid, String toid) {
        return adMessageMapper.selectMessages(fromid, toid);
    }

    @Override
    public List<AdminMessage> selectAllMessages() {
        return adMessageMapper.selectAllMessages();
    }

    @Override
    public List<AdminMessage> selectMessagesByToId(String toid) {
        return adMessageMapper.selectMessagesByToId(toid);
    }

    @Override
    public int insert(AdminMessage record) {
        return adMessageMapper.insert(record);
    }

    @Override
    public int insertSelective(AdminMessage record) {
        return adMessageMapper.insertSelective(record);
    }

    @Override
    public int updateReadMessage(String fromid) {
        return adMessageMapper.updateReadMessage(fromid);
    }

    @Override
    public int updateReadMessageByToId(String toid, String fromid) {
        return adMessageMapper.updateReadMessageByToId(toid, fromid);
    }

    @Override
    public List<Map<String, Object>> countUnreadMessagesByFromId(String toid) {
        return adMessageMapper.countUnreadMessagesByFromId(toid);
    }

    @Override
    public int countTotalUnreadMessages(String toid) {
        return adMessageMapper.countTotalUnreadMessages(toid);
    }
}


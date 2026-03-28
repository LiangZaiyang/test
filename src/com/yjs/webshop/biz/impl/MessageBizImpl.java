package com.yjs.webshop.biz.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yjs.webshop.biz.MessageBiz;
import com.yjs.webshop.entity.Message;
import com.yjs.webshop.mapper.MessageMapper;
@Service(value="MessageBiz")
public class MessageBizImpl implements MessageBiz{
	@Autowired
	MessageMapper messageMapper;

	@Override
	public int insert(Message record) {
		// TODO Auto-generated method stub
		return messageMapper.insert(record);
	}

	@Override
	public int insertSelective(Message record) {
		// TODO Auto-generated method stub
		return messageMapper.insertSelective(record);
	}

	@Override
	public List<Message> selectmessage(String fromid) {
		// TODO Auto-generated method stub
		return messageMapper.selectmessage(fromid);
	}

	@Override
	public List<Message> selectallmessage() {
		// TODO Auto-generated method stub
		return messageMapper.selectallmessage();
	}

	@Override
	public int updatereadmessage(String fromid) {
		// TODO Auto-generated method stub
		return messageMapper.updatereadmessage(fromid);
	}

	@Override
	public List<Message> selectMessagesBetweenUsers(String fromid, String toid) {
		return messageMapper.selectMessagesBetweenUsers(fromid, toid);
	}

	@Override
	public List<Map<String, Object>> countUnreadMessagesByFromId(String toid) {
		return messageMapper.countUnreadMessagesByFromId(toid);
	}

	@Override
	public int countTotalUnreadMessages(String toid) {
		return messageMapper.countTotalUnreadMessages(toid);
	}

	@Override
	public List<String> selectSellerIdsByCustomerId(String customerId) {
		return messageMapper.selectSellerIdsByCustomerId(customerId);
	}

}

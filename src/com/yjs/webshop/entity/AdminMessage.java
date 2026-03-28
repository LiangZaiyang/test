package com.yjs.webshop.entity;

import java.util.Date;

public class AdminMessage {
    private Integer messageid;
    private String fromid;
    private String toid;
    private String context;
    private String type;
    private Date time;
    
    // 关联对象
    private User fromUser;
    private User toUser;
    
    public Integer getMessageid() {
        return messageid;
    }
    
    public void setMessageid(Integer messageid) {
        this.messageid = messageid;
    }
    
    public String getFromid() {
        return fromid;
    }
    
    public void setFromid(String fromid) {
        this.fromid = fromid == null ? null : fromid.trim();
    }
    
    public String getToid() {
        return toid;
    }
    
    public void setToid(String toid) {
        this.toid = toid == null ? null : toid.trim();
    }
    
    public String getContext() {
        return context;
    }
    
    public void setContext(String context) {
        this.context = context == null ? null : context.trim();
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type == null ? null : type.trim();
    }
    
    public Date getTime() {
        return time;
    }
    
    public void setTime(Date time) {
        this.time = time;
    }
    
    public User getFromUser() {
        return fromUser;
    }
    
    public void setFromUser(User fromUser) {
        this.fromUser = fromUser;
    }
    
    public User getToUser() {
        return toUser;
    }
    
    public void setToUser(User toUser) {
        this.toUser = toUser;
    }
}


package org.example.websocket.model;

import java.util.Date;
import java.util.List;

public class Message {
    // 消息类型
    private String type;
    
    // 消息内容
    private String content;
    
    // 发送时间
    private Date timestamp;
    
    // 发送者
    private String sender;
    
    // 接收者
    private String receiver;
    
    // 用户列表
    private List<String> userList;
    
    public Message() {
    }
    
    public Message(String type, String content) {
        this.type = type;
        this.content = content;
        this.timestamp = new Date();
    }
    
    public Message(String type, String content, String sender) {
        this.type = type;
        this.content = content;
        this.sender = sender;
        this.timestamp = new Date();
    }
    
    public Message(String type, String content, String sender, String receiver) {
        this.type = type;
        this.content = content;
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = new Date();
    }
    
    // getter和setter方法
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Date getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getSender() {
        return sender;
    }
    
    public void setSender(String sender) {
        this.sender = sender;
    }
    
    public String getReceiver() {
        return receiver;
    }
    
    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }
    
    public List<String> getUserList() {
        return userList;
    }
    
    public void setUserList(List<String> userList) {
        this.userList = userList;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "type='" + type + '\'' +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                ", userList=" + userList +
                '}';
    }
}
package org.example.websocket.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.websocket.model.Message;

public class MessageUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 将Message对象转换为JSON字符串
     * @param message
     * @return
     */
    public static String toJson(Message message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return "{}";
        }
    }
    
    /**
     * 将JSON字符串转换为Message对象
     * @param json
     * @return
     */
    public static Message fromJson(String json) {
        try {
            return objectMapper.readValue(json, Message.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 创建系统消息
     * @param content
     * @return
     */
    public static String createSystemMessage(String content) {
        Message message = new Message("system", content);
        return toJson(message);
    }
    
    /**
     * 创建欢迎消息
     * @param username
     * @return
     */
    public static String createWelcomeMessage(String username) {
        Message message = new Message("welcome", "欢迎 " + username + " 加入聊天室", "系统");
        return toJson(message);
    }
    
    /**
     * 创建聊天消息
     * @param content
     * @param sender
     * @return
     */
    public static String createChatMessage(String content, String sender) {
        Message message = new Message("chat", content, sender);
        return toJson(message);
    }
    
    /**
     * 创建在线人数消息
     * @param count
     * @return
     */
    public static String createOnlineCountMessage(int count) {
        Message message = new Message("onlineCount", String.valueOf(count), "系统");
        return toJson(message);
    }
}
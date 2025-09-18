package org.example.websocket.config;

import org.example.websocket.service.WebSocketServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.CloseStatus;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    // 存储所有连接的会话
    private static List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();
    // 存储用户名映射
    private static Map<String, String> userNames = new ConcurrentHashMap<>();
    // 存储用户是否已经发送过欢迎消息的标记
    private static Map<String, Boolean> userWelcomed = new ConcurrentHashMap<>();
    // 存储消息记录，用于撤回功能
    private static Map<String, ObjectNode> messageStore = new ConcurrentHashMap<>();
    // 存储已读状态
    private static Map<String, Set<String>> messageReadStatus = new ConcurrentHashMap<>();
    private static ObjectMapper objectMapper = new ObjectMapper();
    

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        System.out.println("初始化ServerEndpointExporter");
        return new ServerEndpointExporter();
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        System.out.println("注册WebSocket处理器");
        registry.addHandler(new TextWebSocketHandler() {
            @Override
            public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                System.out.println("WebSocket连接已建立: " + session.getId());
                sessions.add(session);
                
                // 不再分配默认用户名，等待用户自己设置
                userNames.put(session.getId(), "未知用户");
                userWelcomed.put(session.getId(), false); // 初始化欢迎标记为false
                
                // 发送欢迎消息，包含当前用户列表（排除当前用户）
                ObjectNode welcomeMsg = objectMapper.createObjectNode();
                welcomeMsg.put("type", "welcome");
                welcomeMsg.put("content", "欢迎加入聊天室");
                welcomeMsg.put("sender", "系统");
                
                // 添加当前在线用户列表（排除新用户自己的默认名称）
                List<String> userList = getUserListExcludeSession(session);
                welcomeMsg.set("userList", objectMapper.valueToTree(userList));
                
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(welcomeMsg)));
                
                
                // 广播更新后的用户列表
                broadcastUserList();
            }

            @Override
            protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
                System.out.println("收到消息: " + message.getPayload());
                
                try {
                    // 尝试解析JSON消息
                    JsonNode jsonNode = objectMapper.readTree(message.getPayload());
                    String type = jsonNode.has("type") ? jsonNode.get("type").asText() : "unknown";
                    
                    switch (type) {
                        case "chat":
                            if (jsonNode.has("content")) {
                                // 处理聊天消息
                                String content = jsonNode.get("content").asText();
                                String sender = jsonNode.has("sender") ? jsonNode.get("sender").asText() : userNames.getOrDefault(session.getId(), "用户");
                                
                                // 更新用户名映射
                                if (jsonNode.has("sender")) {
                                    userNames.put(session.getId(), jsonNode.get("sender").asText());
                                    sender = jsonNode.get("sender").asText();
                                }
                                
                                // 创建广播消息
                                ObjectNode broadcastMsg = objectMapper.createObjectNode();
                                broadcastMsg.put("type", "chat");
                                broadcastMsg.put("content", content);
                                broadcastMsg.put("sender", sender);
                                // 添加消息ID用于撤回功能
                                String messageId = UUID.randomUUID().toString();
                                broadcastMsg.put("messageId", messageId);
                                // 添加时间戳
                                broadcastMsg.put("timestamp", System.currentTimeMillis());
                                
                                // 存储消息
                                messageStore.put(messageId, broadcastMsg);
                                // 初始化已读状态
                                messageReadStatus.put(messageId, new HashSet<>());
                                
                                // 给发送者发送确认消息（不显示在消息列表中）
                                ObjectNode confirmMsg = objectMapper.createObjectNode();
                                confirmMsg.put("type", "chat_confirm");
                                confirmMsg.put("content", content);
                                confirmMsg.put("sender", sender);
                                confirmMsg.put("messageId", messageId);
                                confirmMsg.put("timestamp", System.currentTimeMillis());
                                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(confirmMsg)));
                                
                                // 广播给其他用户（不包括发送者）
                                broadcastMessageToOthers(objectMapper.writeValueAsString(broadcastMsg), session);
                            }
                            break;
                            
                        case "setName":
                            // 处理用户设置用户名的消息
                            if (jsonNode.has("userName")) {
                                String userName = jsonNode.get("userName").asText();
                                String oldUserName = userNames.get(session.getId());
                                userNames.put(session.getId(), userName);
                                
                                // 发送确认消息
                                ObjectNode confirmMsg = objectMapper.createObjectNode();
                                confirmMsg.put("type", "welcome");
                                confirmMsg.put("content", "欢迎 " + userName + " 加入聊天室");
                                confirmMsg.put("sender", "系统");
                                
                                // 添加当前在线用户列表（包含当前用户）
                                List<String> userList = getUserList();
                                confirmMsg.set("userList", objectMapper.valueToTree(userList));
                                
                                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(confirmMsg)));
                                
                                // 广播更新后的用户列表
                                broadcastUserList();
                                
                                // 只有当用户名真正改变且用户尚未被欢迎过时才广播欢迎消息
                                Boolean hasBeenWelcomed = userWelcomed.get(session.getId());
                                if (hasBeenWelcomed != null && !hasBeenWelcomed) {
                                    // 标记用户已被欢迎
                                    userWelcomed.put(session.getId(), true);
                                    
                                    // 向其他用户广播新用户加入消息
                                    ObjectNode nameUpdateMsg = objectMapper.createObjectNode();
                                    nameUpdateMsg.put("type", "system");
                                    nameUpdateMsg.put("content", "用户 " + userName + " 加入了聊天室");
                                    nameUpdateMsg.put("sender", "系统");
                                    broadcastMessageToOthers(objectMapper.writeValueAsString(nameUpdateMsg), session);
                                }
                            }
                            break;
                            
                        case "welcome":
                            // 保持原有的处理逻辑，但不处理用户名设置
                            // 这个消息类型主要用于向客户端发送欢迎信息和用户列表
                            ObjectNode welcomeMsg = objectMapper.createObjectNode();
                            welcomeMsg.put("type", "welcome");
                            welcomeMsg.put("content", "欢迎加入聊天室");
                            welcomeMsg.put("sender", "系统");
                            
                            // 添加当前在线用户列表
                            List<String> userList = getUserList();
                            welcomeMsg.set("userList", objectMapper.valueToTree(userList));
                            
                            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(welcomeMsg)));
                            break;
                            
                        case "getUserList":
                            // 处理获取用户列表请求
                            sendUserList(session);
                            break;
                            
                        case "recall":
                            // 处理消息撤回
                            if (jsonNode.has("messageId")) {
                                String messageId = jsonNode.get("messageId").asText();
                                String requester = jsonNode.has("sender") ? jsonNode.get("sender").asText() : userNames.getOrDefault(session.getId(), "用户");
                                
                                // 检查消息是否存在
                                if (messageStore.containsKey(messageId)) {
                                    ObjectNode originalMessage = messageStore.get(messageId);
                                    String messageSender = originalMessage.get("sender").asText();
                                    
                                    // 只有发送者可以撤回自己的消息
                                    if (requester.equals(messageSender)) {
                                        // 检查是否在撤回时间限制内（5分钟）
                                        long messageTime = originalMessage.get("timestamp").asLong();
                                        long currentTime = System.currentTimeMillis();
                                        if (currentTime - messageTime <= 5 * 60 * 1000) {
                                            // 创建撤回消息
                                            ObjectNode recallMsg = objectMapper.createObjectNode();
                                            recallMsg.put("type", "recall");
                                            recallMsg.put("messageId", messageId);
                                            recallMsg.put("originalSender", messageSender);
                                            recallMsg.put("content", messageSender + " 撤回了一条消息");
                                            recallMsg.put("sender", "系统");
                                            
                                            // 从存储中移除消息
                                            messageStore.remove(messageId);
                                            messageReadStatus.remove(messageId);
                                            
                                            // 广播撤回消息给所有用户
                                            broadcastMessage(objectMapper.writeValueAsString(recallMsg), session);
                                        } else {
                                            // 超过撤回时间限制
                                            ObjectNode errorMsg = objectMapper.createObjectNode();
                                            errorMsg.put("type", "error");
                                            errorMsg.put("content", "消息发送已超过5分钟，无法撤回");
                                            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMsg)));
                                        }
                                    } else {
                                        // 非发送者尝试撤回消息
                                        ObjectNode errorMsg = objectMapper.createObjectNode();
                                        errorMsg.put("type", "error");
                                        errorMsg.put("content", "您只能撤回自己发送的消息");
                                        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMsg)));
                                    }
                                } else {
                                    // 消息不存在
                                    ObjectNode errorMsg = objectMapper.createObjectNode();
                                    errorMsg.put("type", "error");
                                    errorMsg.put("content", "要撤回的消息不存在");
                                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMsg)));
                                }
                            }
                            break;
                            
                        case "markAsRead":
                            // 处理消息已读标记
                            if (jsonNode.has("messageId")) {
                                String messageId = jsonNode.get("messageId").asText();
                                String reader = jsonNode.has("reader") ? jsonNode.get("reader").asText() : userNames.getOrDefault(session.getId(), "用户");
                                
                                // 标记消息为已读
                                if (messageReadStatus.containsKey(messageId)) {
                                    messageReadStatus.get(messageId).add(reader);
                                    
                                    // 通知消息发送者消息已被读取
                                    ObjectNode readNotification = objectMapper.createObjectNode();
                                    readNotification.put("type", "messageRead");
                                    readNotification.put("messageId", messageId);
                                    readNotification.put("reader", reader);
                                    
                                    // 广播给所有用户
                                    broadcastMessage(objectMapper.writeValueAsString(readNotification), session);
                                }
                            }
                            break;
                            
                        case "privateChatRequest":
                            // 处理私聊请求
                            if (jsonNode.has("from") && jsonNode.has("to")) {
                                String from = jsonNode.get("from").asText();
                                String to = jsonNode.get("to").asText();
                                
                                // 查找目标用户会话
                                WebSocketSession targetSession = null;
                                for (WebSocketSession s : sessions) {
                                    if (s.isOpen() && userNames.containsKey(s.getId())) {
                                        String userName = userNames.get(s.getId());
                                        if (to.equals(userName)) {
                                            targetSession = s;
                                            break;
                                        }
                                    }
                                }
                                
                                if (targetSession != null) {
                                    // 转发私聊请求给目标用户
                                    ObjectNode privateChatRequest = objectMapper.createObjectNode();
                                    privateChatRequest.put("type", "privateChatRequest");
                                    privateChatRequest.put("from", from);
                                    privateChatRequest.put("to", to);
                                    targetSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(privateChatRequest)));
                                } else {
                                    // 目标用户不在线
                                    ObjectNode errorMsg = objectMapper.createObjectNode();
                                    errorMsg.put("type", "error");
                                    errorMsg.put("content", "用户 " + to + " 不在线");
                                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMsg)));
                                }
                            }
                            break;
                            
                        case "privateChatResponse":
                            // 处理私聊响应
                            if (jsonNode.has("from") && jsonNode.has("to") && jsonNode.has("accepted")) {
                                String from = jsonNode.get("from").asText();
                                String to = jsonNode.get("to").asText();
                                boolean accepted = jsonNode.get("accepted").asBoolean();
                                
                                // 查找目标用户会话
                                WebSocketSession targetSession = null;
                                for (WebSocketSession s : sessions) {
                                    if (s.isOpen() && userNames.containsKey(s.getId())) {
                                        String userName = userNames.get(s.getId());
                                        if (to.equals(userName)) {
                                            targetSession = s;
                                            break;
                                        }
                                    }
                                }
                                
                                if (targetSession != null) {
                                    // 转发私聊响应给目标用户
                                    ObjectNode privateChatResponse = objectMapper.createObjectNode();
                                    privateChatResponse.put("type", "privateChatResponse");
                                    privateChatResponse.put("from", from);
                                    privateChatResponse.put("to", to);
                                    privateChatResponse.put("accepted", accepted);
                                    targetSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(privateChatResponse)));
                                }
                            }
                            break;
                            
                        case "privateMessage":
                            // 处理私聊消息
                            if (jsonNode.has("from") && jsonNode.has("to") && jsonNode.has("content")) {
                                String from = jsonNode.get("from").asText();
                                String to = jsonNode.get("to").asText();
                                String content = jsonNode.get("content").asText();
                                
                                // 查找目标用户会话
                                WebSocketSession targetSession = null;
                                for (WebSocketSession s : sessions) {
                                    if (s.isOpen() && userNames.containsKey(s.getId())) {
                                        String userName = userNames.get(s.getId());
                                        if (to.equals(userName)) {
                                            targetSession = s;
                                            break;
                                        }
                                    }
                                }
                                
                                if (targetSession != null) {
                                    // 转发私聊消息给目标用户
                                    ObjectNode privateMessage = objectMapper.createObjectNode();
                                    privateMessage.put("type", "privateMessage");
                                    privateMessage.put("from", from);
                                    privateMessage.put("to", to);
                                    privateMessage.put("content", content);
                                    targetSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(privateMessage)));
                                } else {
                                    // 目标用户不在线
                                    ObjectNode errorMsg = objectMapper.createObjectNode();
                                    errorMsg.put("type", "error");
                                    errorMsg.put("content", "用户 " + to + " 不在线");
                                    
                                    // 发送错误信息给发送方
                                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMsg)));
                                }
                            }
                            break;
                            
                        default:
                            // 其他类型消息或非JSON消息，直接广播
                            broadcastMessageToOthers(message.getPayload(), session);
                    }
                } catch (Exception e) {
                    System.out.println("消息处理异常: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
                System.out.println("WebSocket连接已关闭: " + session.getId());
                String userName = userNames.getOrDefault(session.getId(), "未知用户");
                sessions.remove(session);
                userNames.remove(session.getId());
                userWelcomed.remove(session.getId());
                
                // 只有当用户不是"未知用户"时才广播离开消息
                if (!"未知用户".equals(userName)) {
                    // 广播用户离开消息
                    ObjectNode broadcastMsg = objectMapper.createObjectNode();
                    broadcastMsg.put("type", "system");
                    broadcastMsg.put("content", "用户 " + userName + " 离开了聊天室");
                    broadcastMsg.put("sender", "系统");
                    broadcastMessage(objectMapper.writeValueAsString(broadcastMsg), session);
                    
                    // 广播更新后的用户列表
                    broadcastUserList();
                }
            }
            
            
            // 获取当前用户列表
            private List<String> getUserList() {
                List<String> userList = new ArrayList<>();
                Set<String> uniqueUsers = new HashSet<>(); // 使用Set确保用户名唯一
                for (WebSocketSession s : sessions) {
                    if (s.isOpen()) {
                        // 添加所有用户的当前名称
                        if (userNames.containsKey(s.getId())) {
                            String userName = userNames.get(s.getId());
                            // 排除"未知用户"和确保用户名不会重复添加到列表中
                            if (!"未知用户".equals(userName) && !uniqueUsers.contains(userName)) {
                                uniqueUsers.add(userName);
                                userList.add(userName);
                            }
                        }
                    }
                }
                return userList;
            }
            
            // 获取当前用户列表（排除指定会话）
            private List<String> getUserListExcludeSession(WebSocketSession excludeSession) {
                List<String> userList = new ArrayList<>();
                Set<String> uniqueUsers = new HashSet<>(); // 使用Set确保用户名唯一
                for (WebSocketSession s : sessions) {
                    if (s.isOpen() && !s.getId().equals(excludeSession.getId())) {
                        // 添加所有用户的当前名称（排除指定会话）
                        if (userNames.containsKey(s.getId())) {
                            String userName = userNames.get(s.getId());
                            // 排除"未知用户"和确保用户名不会重复添加到列表中
                            if (!"未知用户".equals(userName) && !uniqueUsers.contains(userName)) {
                                uniqueUsers.add(userName);
                                userList.add(userName);
                            }
                        }
                    }
                }
                return userList;
            }
            
            // 广播消息给所有连接的客户端，除了发送者自己
            private void broadcastMessageToOthers(String message, WebSocketSession senderSession) throws Exception {
                for (WebSocketSession s : sessions) {
                    if (s.isOpen() && !s.getId().equals(senderSession.getId())) {
                        s.sendMessage(new TextMessage(message));
                    }
                }
            }
            
            // 广播消息给所有连接的客户端
            private void broadcastMessage(String message, WebSocketSession senderSession) throws Exception {
                for (WebSocketSession s : sessions) {
                    if (s.isOpen()) {
                        s.sendMessage(new TextMessage(message));
                    }
                }
            }
            
            // 发送用户列表给指定会话
            private void sendUserList(WebSocketSession session) throws Exception {
                ObjectNode userListMsg = objectMapper.createObjectNode();
                userListMsg.put("type", "userList");
                userListMsg.put("content", "当前在线用户");
                userListMsg.put("sender", "系统");
                
                List<String> userList = getUserList();
                userListMsg.set("userList", objectMapper.valueToTree(userList));
                
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(userListMsg)));
            }
            
            // 广播用户列表给所有连接的客户端
            private void broadcastUserList() throws Exception {
                ObjectNode userListMsg = objectMapper.createObjectNode();
                userListMsg.put("type", "userList");
                userListMsg.put("content", "当前在线用户");
                userListMsg.put("sender", "系统");
                
                List<String> userList = getUserList();
                userListMsg.set("userList", objectMapper.valueToTree(userList));
                
                System.out.println("广播用户列表: " + userList);
                
                for (WebSocketSession s : sessions) {
                    if (s.isOpen()) {
                        s.sendMessage(new TextMessage(objectMapper.writeValueAsString(userListMsg)));
                    }
                }
            }
        }, "/websocket-handler").setAllowedOrigins("*");
    }
}
package org.example.websocket.service;

import org.example.websocket.util.MessageUtils;
import org.example.websocket.model.Message;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

@ServerEndpoint("/websocket")
public class WebSocketServer {
    // concurrent包的线程安全Set，用来存放每个客户端对应的WebSocketServer对象。
    private static CopyOnWriteArraySet<WebSocketServer> webSocketSet = new CopyOnWriteArraySet<WebSocketServer>();

    // 与某个客户端的连接会话，需要通过它来给客户端发送数据
    private Session session;
    
    // 记录当前在线人数
    private static int onlineCount = 0;
    
    // 客户端用户名
    private String username;

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session) {
        System.out.println("WebSocket连接已打开，sessionId: " + session.getId());
        this.session = session;
        webSocketSet.add(this);
        addOnlineCount();
        System.out.println("有新连接加入！当前在线人数为" + getOnlineCount());
        
        // 发送欢迎消息给客户端
        try {
            // 创建包含用户列表的消息
            List<String> userList = new ArrayList<>();
            for (WebSocketServer server : webSocketSet) {
                if (server.username != null) {
                    userList.add(server.username);
                }
            }
            
            Message welcomeMsg = new Message("welcome", "欢迎加入聊天室", "系统");
            welcomeMsg.setUserList(userList);
            sendMessage(MessageUtils.toJson(welcomeMsg));
            
            // 广播有新用户加入的消息
            Message systemMsg = new Message("system", "有新用户加入，当前在线人数：" + getOnlineCount(), "系统");
            sendAllMessage(MessageUtils.toJson(systemMsg));
            
            // 广播更新后的用户列表
            broadcastUserList();
        } catch (Exception e) {
            System.out.println("发送欢迎消息失败");
            e.printStackTrace();
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        System.out.println("WebSocket连接已关闭，sessionId: " + this.session.getId());
        webSocketSet.remove(this);
        subOnlineCount();
        System.out.println("有一连接关闭！当前在线人数为" + getOnlineCount());
        
        // 广播用户离开的消息
        try {
            Message systemMsg = new Message("system", "有用户离开，当前在线人数：" + getOnlineCount(), "系统");
            sendAllMessage(MessageUtils.toJson(systemMsg));
            
            // 广播更新后的用户列表
            broadcastUserList();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("来自客户端的消息:" + message);
        
        // 解析客户端发送的JSON消息
        Message msg = MessageUtils.fromJson(message);
        if (msg == null) {
            // 如果不是JSON格式，按普通文本处理
            processTextMessage(message);
            return;
        }
        
        // 如果是新用户连接，设置用户名
        if (msg.getSender() != null) {
            this.username = msg.getSender();
        }
        
        // 根据消息类型进行处理
        switch (msg.getType()) {
            case "chat":
                // 聊天消息，广播给所有用户
                Message chatMsg = new Message("chat", msg.getContent(), msg.getSender() != null ? msg.getSender() : "用户");
                sendAllMessage(MessageUtils.toJson(chatMsg));
                break;
            case "onlineCount":
                // 查询在线人数
                try {
                    Message countMsg = new Message("onlineCount", String.valueOf(getOnlineCount()), "系统");
                    sendMessage(MessageUtils.toJson(countMsg));
                } catch (Exception e) {
                    System.out.println("发送在线人数失败");
                    e.printStackTrace();
                }
                break;
            case "getUserList":
                // 获取用户列表
                try {
                    broadcastUserList();
                } catch (Exception e) {
                    System.out.println("发送用户列表失败");
                    e.printStackTrace();
                }
                break;
            default:
                // 默认处理：回显消息
                try {
                    Message unknownMsg = new Message("system", "未知消息类型: " + msg.getType(), "系统");
                    sendMessage(MessageUtils.toJson(unknownMsg));
                } catch (Exception e) {
                    System.out.println("发送回显消息失败");
                    e.printStackTrace();
                }
        }
    }
    
    /**
     * 处理文本消息
     * @param message
     */
    private void processTextMessage(String message) {
        if (message.startsWith("@all ")) {
            // 群发消息，格式 @all 消息内容
            String content = message.substring(5);
            Message msg = new Message("chat", content, "用户");
            sendAllMessage(MessageUtils.toJson(msg));
        } else if (message.equals("@count")) {
            // 查询在线人数
            try {
                Message countMsg = new Message("onlineCount", String.valueOf(getOnlineCount()), "系统");
                sendMessage(MessageUtils.toJson(countMsg));
            } catch (Exception e) {
                System.out.println("发送在线人数失败");
                e.printStackTrace();
            }
        } else {
            // 默认处理：回显消息
            try {
                Message echoMsg = new Message("system", "已收到消息: " + message, "系统");
                sendMessage(MessageUtils.toJson(echoMsg));
            } catch (Exception e) {
                System.out.println("发送回显消息失败");
                e.printStackTrace();
            }
        }
    }

    /**
     * 发生错误时调用
     *
     * @param session
     * @param error
     */
    @OnError
    public void onError(Session session, Throwable error) {
        System.out.println("WebSocket发生错误，sessionId: " + session.getId());
        error.printStackTrace();
    }

    /**
     * 发送消息
     *
     * @param message
     * @throws Exception
     */
    public void sendMessage(String message) throws Exception {
        this.session.getBasicRemote().sendText(message);
    }
    
    /**
     * 发送消息给所有人
     * @param message
     */
    public void sendAllMessage(String message) {
        // 群发消息
        for (WebSocketServer item : webSocketSet) {
            try {
                item.sendMessage(message);
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
        }
    }
    
    /**
     * 广播用户列表
     */
    public void broadcastUserList() {
        List<String> userList = new ArrayList<>();
        for (WebSocketServer server : webSocketSet) {
            if (server.username != null) {
                userList.add(server.username);
            } else {
                userList.add("用户");
            }
        }
        
        Message userListMsg = new Message();
        userListMsg.setType("userList");
        userListMsg.setContent("当前在线用户");
        userListMsg.setSender("系统");
        userListMsg.setUserList(userList);
        
        sendAllMessage(MessageUtils.toJson(userListMsg));
    }
    
    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocketServer.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        WebSocketServer.onlineCount--;
    }
}
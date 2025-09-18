package com.example.snakegame.handler;

import com.example.snakegame.model.Direction;
import com.example.snakegame.model.GameState;
import com.example.snakegame.model.Snake;
import com.example.snakegame.service.GameService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {
    
    @Autowired
    private GameService gameService;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    private Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private Map<String, String> sessionToSnakeId = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("新玩家连接: " + session.getId());
        sessions.put(session.getId(), session);
        
        // 发送欢迎消息和初始游戏状态
        sendWelcomeMessage(session);
        sendGameState(session);
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            System.out.println("收到消息: " + payload);
            
            // 解析消息
            Map<String, Object> messageData = objectMapper.readValue(payload, Map.class);
            String type = (String) messageData.get("type");
            
            switch (type) {
                case "join":
                    handleJoin(session, messageData);
                    break;
                case "direction":
                    handleDirection(session, messageData);
                    break;
                case "start":
                    handleStartGame();
                    break;
                case "stop":
                    handleStopGame();
                    break;
                default:
                    session.sendMessage(new TextMessage("{\"type\":\"error\",\"message\":\"未知消息类型\"}"));
            }
        } catch (Exception e) {
            System.err.println("处理消息时出错: " + e.getMessage());
            e.printStackTrace();
            session.sendMessage(new TextMessage("{\"type\":\"error\",\"message\":\"消息处理错误: " + e.getMessage() + "\"}"));
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("玩家断开连接: " + session.getId());
        String snakeId = sessionToSnakeId.get(session.getId());
        if (snakeId != null) {
            gameService.removeSnake(snakeId);
            sessionToSnakeId.remove(session.getId());
        }
        sessions.remove(session.getId());
    }
    
    private void handleJoin(WebSocketSession session, Map<String, Object> messageData) throws Exception {
        String playerName = (String) messageData.get("name");
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "玩家" + session.getId().substring(0, 6);
        }
        
        // 创建新蛇
        Snake snake = gameService.addSnake(session.getId(), playerName);
        sessionToSnakeId.put(session.getId(), snake.getId());
        
        // 发送确认消息
        Map<String, Object> response = new ConcurrentHashMap<>();
        response.put("type", "joined");
        response.put("snakeId", snake.getId());
        response.put("name", snake.getName());
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
        
        // 广播更新后的游戏状态
        broadcastGameState();
    }
    
    private void handleDirection(WebSocketSession session, Map<String, Object> messageData) throws Exception {
        String directionStr = (String) messageData.get("direction");
        if (directionStr != null) {
            Direction direction = Direction.valueOf(directionStr.toUpperCase());
            
            String snakeId = sessionToSnakeId.get(session.getId());
            if (snakeId != null) {
                gameService.updateSnakeDirection(snakeId, direction);
            }
        }
    }
    
    private void handleStartGame() throws Exception {
        gameService.clearDeadSnakes();
        gameService.startGame();
        broadcastGameState();
    }
    
    private void handleStopGame() throws Exception {
        gameService.stopGame();
        broadcastGameState();
    }
    
    private void sendWelcomeMessage(WebSocketSession session) throws Exception {
        Map<String, Object> welcomeMessage = new ConcurrentHashMap<>();
        welcomeMessage.put("type", "welcome");
        welcomeMessage.put("message", "欢迎来到贪吃蛇多人游戏!");
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(welcomeMessage)));
    }
    
    private void sendGameState(WebSocketSession session) throws Exception {
        GameState gameState = gameService.getGameState();
        List<String> deadSnakes = gameService.getDeadSnakes();
        
        Map<String, Object> gameStateMessage = new ConcurrentHashMap<>();
        gameStateMessage.put("type", "gameState");
        gameStateMessage.put("state", gameState != null ? gameState : new GameState());
        gameStateMessage.put("deadSnakes", deadSnakes != null ? deadSnakes : new ConcurrentHashMap<>());
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(gameStateMessage)));
    }
    
    private void broadcastGameState() throws Exception {
        GameState gameState = gameService.getGameState();
        List<String> deadSnakes = gameService.getDeadSnakes();
        
        Map<String, Object> gameStateMessage = new ConcurrentHashMap<>();
        gameStateMessage.put("type", "gameState");
        gameStateMessage.put("state", gameState != null ? gameState : new GameState());
        gameStateMessage.put("deadSnakes", deadSnakes != null ? deadSnakes : new ConcurrentHashMap<>());
        String gameStateJson = objectMapper.writeValueAsString(gameStateMessage);
        
        for (WebSocketSession session : sessions.values()) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(gameStateJson));
            }
        }
    }
    
    public void broadcastGameUpdate() throws Exception {
        broadcastGameState();
    }
}
package com.example.snakegame.task;

import com.example.snakegame.handler.GameWebSocketHandler;
import com.example.snakegame.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GameTask {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private GameWebSocketHandler gameWebSocketHandler;
    
    @Scheduled(fixedRate = 200) // 每200毫秒更新一次游戏状态
    public void updateGame() {
        try {
            gameService.updateGame();
            gameWebSocketHandler.broadcastGameUpdate();
        } catch (Exception e) {
            System.err.println("游戏更新出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
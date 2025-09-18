package org.example.websocket.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "WebSocket服务器正在运行";
    }
    
    @GetMapping("/test")
    public String test() {
        return "WebSocket测试端点";
    }
}
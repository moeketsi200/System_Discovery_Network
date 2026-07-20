package com.sdn.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class MonitoringSocket {

    @MessageMapping("/monitoring/ping")
    @SendTo("/topic/monitoring")
    public String handlePing(String message) {
        return "Monitoring WebSocket Connected: " + message;
    }
}

package com.sdn.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class DiscoverySocket {

    @MessageMapping("/discovery/ping")
    @SendTo("/topic/discovery")
    public String handlePing(String message) {
        return "Discovery WebSocket Connected: " + message;
    }
}

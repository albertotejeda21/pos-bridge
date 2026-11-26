package com.example.pos_bridge.ws;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class BridgeWebSocketHandler extends TextWebSocketHandler {

    private final JsonMapper mapper;

    public BridgeWebSocketHandler(JsonMapper mapper) {
        this.mapper = mapper;
    }

    

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String jsonString = message.getPayload();
        JsonNode root = mapper.readTree(jsonString);

        if ("ping".equals(root.path("type").asText())) {
            session.sendMessage(new TextMessage("{\"type\":\"pong\"}"));
        }
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
    System.out.println("conectado "+session.getId());
}



}

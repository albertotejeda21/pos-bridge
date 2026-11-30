package com.example.pos_bridge.ws;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.jetty.JettyRequestUpgradeStrategy;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import com.example.pos_bridge.config.BridgeProperties;
import com.example.pos_bridge.security.TokenHandshakeInterceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.pos_bridge.config.BridgeProperties;
import com.example.pos_bridge.security.TokenHandshakeInterceptor;





@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebSocketConfig.class);
    private final BridgeWebSocketHandler handler;
    private final BridgeProperties props;

    private final TokenHandshakeInterceptor interceptor;

    public WebSocketConfig(BridgeWebSocketHandler handler, BridgeProperties props,
                        TokenHandshakeInterceptor interceptor) {
        this.handler = handler;
        this.props = props;
        this.interceptor = interceptor;
    }

        
                   // log.info("WebSocketConfig cargada");


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
         registry.addHandler(handler, "/ws")
         .addInterceptors(interceptor)
        .setAllowedOrigins(props.allowedOrigin());

    }
}

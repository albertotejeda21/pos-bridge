package com.example.pos_bridge.security;

import com.example.pos_bridge.ws.BridgeWebSocketHandler;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.pos_bridge.config.BridgeProperties;


@Component
public class TokenHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TokenHandshakeInterceptor.class);
    private final BridgeProperties props;

    public TokenHandshakeInterceptor(BridgeProperties props) {
        this.props = props;
    }


    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                WebSocketHandler wsHandler, Map<String, Object> attributes) {
    
    String received = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("token");
        
    boolean valid = received != null && MessageDigest.isEqual(received.getBytes(StandardCharsets.UTF_8),
                props.token().getBytes(StandardCharsets.UTF_8));

        if (!valid){
        log.warn("handshake rechazado: token ausente o invalido");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;

    
        }
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                            WebSocketHandler wsHandler, Exception exception) {
        // nada que hacer
    }
}
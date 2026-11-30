
package com.example.pos_bridge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bridge")
public record BridgeProperties(String allowedOrigin, String token) { }

package com.example.pos_bridge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bridge")
public record BridgeProperties(String allowedOrigin, String token, String  printerOutputDir) {


public BridgeProperties {
    if (printerOutputDir == null || printerOutputDir.isBlank()) {
        printerOutputDir = "./out";
    }
    
}

}

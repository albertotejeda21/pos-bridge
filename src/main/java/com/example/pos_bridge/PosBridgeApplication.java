package com.example.pos_bridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan

public class PosBridgeApplication {

	public static void main(String[] args) {
		SpringApplication.run(PosBridgeApplication.class, args);
	}

}

package com.farmerisland;

import com.farmerisland.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class EcoTraceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcoTraceApplication.class, args);
    }
}

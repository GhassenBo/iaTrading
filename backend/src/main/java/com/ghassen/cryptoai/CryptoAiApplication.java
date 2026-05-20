package com.ghassen.cryptoai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@ConfigurationPropertiesScan(basePackages = "com.ghassen.cryptoai.config")
public class CryptoAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CryptoAiApplication.class, args);
    }
}

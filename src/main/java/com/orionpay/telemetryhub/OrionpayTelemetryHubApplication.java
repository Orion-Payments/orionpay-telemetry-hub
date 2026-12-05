package com.orionpay.telemetryhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OrionpayTelemetryHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrionpayTelemetryHubApplication.class, args);
    }
}

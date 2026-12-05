package com.orionpay.telemetryhub.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record TelemetryEvent(
    String serviceName,  // Ex: "GATEWAY-C++", "SETTLEMENT-BATCH"
    String action,       // Ex: "TRANSACTION_AUTHORIZED", "CHART_GENERATED"
    Map<String, Object> payload,  // Dados dinâmicos
    String status,       // "SUCCESS" ou "ERROR"
    LocalDateTime timestamp
) {}

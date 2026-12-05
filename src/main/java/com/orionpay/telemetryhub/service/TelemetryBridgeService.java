package com.orionpay.telemetryhub.service;

import com.orionpay.telemetryhub.config.RabbitMQTelemetryConfig;
import com.orionpay.telemetryhub.dto.TelemetryEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TelemetryBridgeService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryBridgeService.class);
    private final SimpMessagingTemplate messagingTemplate;

    public TelemetryBridgeService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = RabbitMQTelemetryConfig.QUEUE_NAME)
    public void handleTelemetryEvent(TelemetryEvent event) {
        log.info("Received telemetry event: {}", event);
        // Retransmite imediatamente para o WebSocket
        messagingTemplate.convertAndSend("/topic/live-telemetry", event);
    }
}

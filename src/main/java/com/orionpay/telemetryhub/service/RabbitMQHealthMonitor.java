package com.orionpay.telemetryhub.service;

import com.orionpay.telemetryhub.config.RabbitMQTelemetryConfig;
import com.orionpay.telemetryhub.dto.SystemStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Monitora ativamente a saúde da conexão com o RabbitMQ
 * e notifica o frontend sobre o status via WebSockets.
 * Esta abordagem substitui os EventListeners.
 */
@Component
public class RabbitMQHealthMonitor {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQHealthMonitor.class);
    private static final String STATUS_TOPIC = "/topic/system-status";
    private static final String COMPONENT_NAME = "RabbitMQ-Connection";

    private final RabbitAdmin rabbitAdmin;
    private final SimpMessagingTemplate messagingTemplate;
    private final AtomicReference<SystemStatusEvent.Status> lastKnownStatus = new AtomicReference<>(SystemStatusEvent.Status.UP);

    @Autowired
    public RabbitMQHealthMonitor(RabbitAdmin rabbitAdmin, SimpMessagingTemplate messagingTemplate) {
        this.rabbitAdmin = rabbitAdmin;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Executa a cada 10 segundos para verificar a conexão com o RabbitMQ.
     */
    @Scheduled(fixedDelay = 10000)
    public void checkRabbitMQHealth() {
        try {
            // Tenta executar uma operação leve e não destrutiva.
            // Se a fila não existir, ele retorna null, não lança exceção.
            // A exceção só ocorre se a conexão falhar.
            rabbitAdmin.getQueueInfo(RabbitMQTelemetryConfig.QUEUE_NAME);

            // Se chegamos aqui, a conexão está OK.
            // Notificamos apenas se o estado anterior era DOWN.
            if (lastKnownStatus.compareAndSet(SystemStatusEvent.Status.DOWN, SystemStatusEvent.Status.UP)) {
                log.info("Conexão com RabbitMQ RESTABELECIDA. Notificando frontend.");
                notifyStatusChange(SystemStatusEvent.Status.UP, "Conexão com o serviço de telemetria restabelecida.");
            }

        } catch (AmqpException e) {
            // Se uma exceção AmqpException for lançada, a conexão caiu.
            // Notificamos apenas se o estado anterior era UP.
            if (lastKnownStatus.compareAndSet(SystemStatusEvent.Status.UP, SystemStatusEvent.Status.DOWN)) {
                log.error("Conexão com RabbitMQ PERDIDA. Notificando frontend. Causa: {}", e.getMessage());
                notifyStatusChange(SystemStatusEvent.Status.DOWN, "O serviço de telemetria perdeu a conexão com o broker de mensagens.");
            }
        }
    }

    private void notifyStatusChange(SystemStatusEvent.Status status, String message) {
        var statusEvent = new SystemStatusEvent(
                COMPONENT_NAME,
                status,
                message,
                Instant.now()
        );
        messagingTemplate.convertAndSend(STATUS_TOPIC, statusEvent);
    }
}

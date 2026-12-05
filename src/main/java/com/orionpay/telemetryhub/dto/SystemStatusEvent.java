package com.orionpay.telemetryhub.dto;

import java.time.Instant;

/**
 * Representa um evento de status de um componente do sistema.
 * Usado para notificar o frontend sobre a saúde da infraestrutura.
 *
 * @param component O nome do componente (ex: "RabbitMQ-Consumer").
 * @param status O estado atual do componente.
 * @param message Uma mensagem descritiva.
 * @param timestamp O momento em que o evento foi gerado.
 */
public record SystemStatusEvent(
    String component,
    Status status,
    String message,
    Instant timestamp
) {
    /**
     * Enum que define os possíveis estados de um componente.
     */
    public enum Status {
        /** O componente está operacional. */
        UP,
        /** O componente falhou e está inoperante. */
        DOWN,
        /** O componente está funcional, mas com problemas ou latência. */
        DEGRADED
    }
}

# OrionPay Telemetry Hub

Este microserviço funciona como um "Hub de Telemetria Real-Time" (BFF) para o ecossistema OrionPay. Ele consome eventos de telemetria de um tópico no RabbitMQ e retransmite-os via WebSockets (STOMP/SockJS) para um painel visual.

## Funcionalidades
- Consumo de eventos via RabbitMQ (exchange: `orionpay.telemetry.exchange`, queue: `telemetry.hub.queue`, routing key: `telemetry.#`).
- Retransmissão em tempo real via WebSockets no endpoint `/ws-orionpay-live`, canal `/topic/live-telemetry`.

## Dependências
- Java 21
- Spring Boot 3.x
- RabbitMQ
- WebSockets com STOMP/SockJS

## Como Executar
1. Certifique-se de que o RabbitMQ esteja rodando (padrão: localhost:5672).
2. Execute: `mvn spring-boot:run`
3. O serviço estará disponível na porta 8080.

## Integração com Outros Serviços
Para que outros serviços enviem mensagens para a exchange `orionpay.telemetry.exchange` e sejam capturadas pelo Hub:
- **Configuração no Serviço Enviador**: Cada serviço deve configurar um produtor RabbitMQ conectado à mesma instância do broker.
  - Use a exchange `orionpay.telemetry.exchange` (tipo Topic).
  - Envie mensagens com routing keys que combinem com `telemetry.#` (ex: `telemetry.gateway`, `telemetry.settlement`).
  - Serializar o `TelemetryEvent` em JSON usando Jackson (ou equivalente em C++).
- **Exemplo em Java (para Merchant-Service)**:
  ```java
  @Autowired
  private RabbitTemplate rabbitTemplate;

  public void sendTelemetryEvent(TelemetryEvent event) {
      rabbitTemplate.convertAndSend("orionpay.telemetry.exchange", "telemetry.merchant", event);
  }
  ```
- **Exemplo em C++ (para Gateway)**: Use uma biblioteca como `rabbitmq-c` ou `AMQP-CPP`. Crie um publisher que envie JSON para a exchange com routing key apropriada.
- **Considerações**: Garanta que o RabbitMQ esteja acessível via rede. Em produção, use autenticação e criptografia. O Hub escutará automaticamente devido ao binding configurado.

package com.orionpay.telemetryhub.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTelemetryConfig {

    public static final String EXCHANGE_NAME = "orionpay.telemetry.exchange";
    public static final String QUEUE_NAME = "telemetry.hub.queue";
    public static final String ROUTING_KEY = "telemetry.#";

    @Bean
    public TopicExchange telemetryExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue telemetryQueue() {
        return new Queue(QUEUE_NAME);
    }

    @Bean
    public Binding telemetryBinding(Queue telemetryQueue, TopicExchange telemetryExchange) {
        return BindingBuilder.bind(telemetryQueue).to(telemetryExchange).with(ROUTING_KEY);
    }

    /**
     * Bean necessário para o monitoramento ativo da conexão.
     * O RabbitAdmin fornece métodos para interagir com o broker.
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**
     * Cria um MessageConverter que usa o ObjectMapper autoconfigurado pelo Spring Boot.
     * Isso garante que módulos como o JSR-310 (para datas Java 8) sejam registrados.
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }
}

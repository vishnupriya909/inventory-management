package com.inventorymanagement.userservice.config;

import com.inventorymanagement.shared.constants.RabbitMQConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ─────────────────────────────────────────────────────────
    // Exchange
    // ─────────────────────────────────────────────────────────

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(RabbitMQConstants.USER_EXCHANGE);
    }

    // ─────────────────────────────────────────────────────────
    // Queues
    // ─────────────────────────────────────────────────────────

    @Bean
    public Queue userRegisteredQueue() {
        return QueueBuilder.durable(RabbitMQConstants.USER_REGISTERED_QUEUE).build();
    }

    @Bean
    public Queue passwordResetQueue() {
        return QueueBuilder.durable(RabbitMQConstants.USER_PASSWORD_RESET_QUEUE).build();
    }

    // ─────────────────────────────────────────────────────────
    // Bindings
    // ─────────────────────────────────────────────────────────

    @Bean
    public Binding userRegisteredBinding() {
        return BindingBuilder
                .bind(userRegisteredQueue())
                .to(userExchange())
                .with(RabbitMQConstants.USER_REGISTERED_KEY);
    }

    @Bean
    public Binding passwordResetBinding() {
        return BindingBuilder
                .bind(passwordResetQueue())
                .to(userExchange())
                .with(RabbitMQConstants.USER_PASSWORD_RESET_KEY);
    }

    // ─────────────────────────────────────────────────────────
    // JSON Message Converter
    // ─────────────────────────────────────────────────────────

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}

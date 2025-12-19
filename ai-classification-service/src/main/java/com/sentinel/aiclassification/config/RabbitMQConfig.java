package com.sentinel.aiclassification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for queues, exchanges, and message conversion.
 */
@SuppressWarnings("null") // JpaRepository.save() never returns null
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.pending}")
    private String pendingQueue;

    @Value("${rabbitmq.queue.classified}")
    private String classifiedQueue;

    @Value("${rabbitmq.exchange.ticket-events}")
    private String ticketEventsExchange;

    @Value("${rabbitmq.routing-key.classified}")
    private String classifiedRoutingKey;

    /**
     * Queue for consuming pending tickets.
     */
    @Bean
    public Queue pendingQueue() {
        return QueueBuilder.durable(pendingQueue)
                .withArgument("x-dead-letter-exchange", "ticket.dlx")
                .build();
    }

    /**
     * Queue for publishing classified tickets.
     */
    @Bean
    public Queue classifiedQueue() {
        return QueueBuilder.durable(classifiedQueue)
                .withArgument("x-dead-letter-exchange", "ticket.dlx")
                .build();
    }

    /**
     * Topic exchange for ticket events.
     */
    @Bean
    public TopicExchange ticketEventsExchange() {
        return new TopicExchange(ticketEventsExchange);
    }

    /**
     * Bind classified queue to exchange.
     */
    @Bean
    public Binding classifiedBinding() {
        return BindingBuilder
                .bind(classifiedQueue())
                .to(ticketEventsExchange())
                .with(classifiedRoutingKey);
    }

    /**
     * JSON message converter for RabbitMQ.
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate with JSON converter.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    /**
     * Listener container factory with JSON converter.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}

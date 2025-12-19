package com.sentinel.routing.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for routing service
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.classified}")
    private String classifiedQueue;

    @Value("${rabbitmq.queue.billing}")
    private String billingQueue;

    @Value("${rabbitmq.queue.tech}")
    private String techQueue;

    @Value("${rabbitmq.queue.general}")
    private String generalQueue;

    /**
     * Queue for consuming classified tickets
     */
    @Bean
    public Queue classifiedQueue() {
        return new Queue(classifiedQueue, true);
    }

    /**
     * Queue for billing department
     */
    @Bean
    public Queue billingQueue() {
        return new Queue(billingQueue, true);
    }

    /**
     * Queue for tech support department
     */
    @Bean
    public Queue techQueue() {
        return new Queue(techQueue, true);
    }

    /**
     * Queue for general support
     */
    @Bean
    public Queue generalQueue() {
        return new Queue(generalQueue, true);
    }

    /**
     * Message converter for JSON serialization/deserialization
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * RabbitTemplate for sending messages
     */
    @Bean
    @SuppressWarnings("null")
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    /**
     * Listener container factory with custom configuration
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setPrefetchCount(1);
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(3);
        return factory;
    }
}

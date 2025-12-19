package com.sentinel.query.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

    public static final String EXCHANGE_TICKET = "ticket.exchange";

    public static final String QUEUE_TICKET_CREATED_QUERY = "query.ticket.created";
    public static final String QUEUE_TICKET_UPDATED_QUERY = "query.ticket.updated";

    public static final String ROUTING_KEY_CREATED = "ticket.created";
    public static final String ROUTING_KEY_UPDATED = "ticket.updated";

    @Bean
    public TopicExchange ticketExchange() {
        return new TopicExchange(EXCHANGE_TICKET);
    }

    @Bean
    public Queue ticketCreatedQueue() {
        return new Queue(QUEUE_TICKET_CREATED_QUERY);
    }

    @Bean
    public Queue ticketUpdatedQueue() {
        return new Queue(QUEUE_TICKET_UPDATED_QUERY);
    }

    @Bean
    public Binding bindingCreated(Queue ticketCreatedQueue, TopicExchange ticketExchange) {
        return BindingBuilder.bind(ticketCreatedQueue).to(ticketExchange).with(ROUTING_KEY_CREATED);
    }

    @Bean
    public Binding bindingUpdated(Queue ticketUpdatedQueue, TopicExchange ticketExchange) {
        return BindingBuilder.bind(ticketUpdatedQueue).to(ticketExchange).with(ROUTING_KEY_UPDATED);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}

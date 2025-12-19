package com.sentinel.aiclassification.messaging;

import com.sentinel.aiclassification.event.TicketClassifiedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ publisher for classified ticket events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.queue.classified}")
    private String classifiedQueue;

    /**
     * Publish a TicketClassified event to the classified queue.
     *
     * @param event the ticket classified event
     */
    public void publishClassifiedEvent(TicketClassifiedEvent event) {
        log.info("Publishing TicketClassified event for ticket: {}", event.getTicketId());

        try {
            rabbitTemplate.convertAndSend(classifiedQueue, event);
            log.info("Successfully published TicketClassified event for ticket: {}",
                    event.getTicketId());
        } catch (Exception e) {
            log.error("Failed to publish TicketClassified event for ticket: {}",
                    event.getTicketId(), e);
            throw e;
        }
    }
}

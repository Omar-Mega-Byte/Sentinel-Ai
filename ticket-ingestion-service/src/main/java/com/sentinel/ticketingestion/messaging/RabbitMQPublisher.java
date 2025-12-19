package com.sentinel.ticketingestion.messaging;

import com.sentinel.ticketingestion.event.TicketCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.queue.pending}")
    private String pendingQueue;

    public void publishTicketCreatedEvent(TicketCreatedEvent event) {
        try {
            log.debug("Publishing TicketCreatedEvent to queue: {}, ticketId: {}, correlationId: {}",
                    pendingQueue, event.getTicketId(), event.getCorrelationId());

            rabbitTemplate.convertAndSend(pendingQueue, event, message -> {
                message.getMessageProperties().setCorrelationId(event.getCorrelationId());
                message.getMessageProperties().setContentType("application/json");
                return message;
            });

            log.info("Successfully published TicketCreatedEvent for ticket ID: {}", event.getTicketId());
        } catch (Exception e) {
            log.error("Failed to publish TicketCreatedEvent for ticket ID: {}, error: {}",
                    event.getTicketId(), e.getMessage(), e);
            throw new RuntimeException("Failed to publish ticket event", e);
        }
    }
}

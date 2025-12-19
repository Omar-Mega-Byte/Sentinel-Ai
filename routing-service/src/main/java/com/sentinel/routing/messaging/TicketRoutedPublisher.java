package com.sentinel.routing.messaging;

import com.sentinel.routing.dto.TicketRoutedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ message publisher for routed tickets
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TicketRoutedPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Publish routed ticket event to target queue
     * 
     * @param event       Ticket routed event
     * @param targetQueue Target queue name
     */
    public void publishRoutedEvent(TicketRoutedEvent event, String targetQueue) {
        try {
            log.info("Publishing TicketRouted event to queue {}: ticketId={}",
                    targetQueue, event.getTicketId());

            rabbitTemplate.convertAndSend(targetQueue, event);

            log.info("Successfully published event for ticket {} to {}",
                    event.getTicketId(), targetQueue);
        } catch (Exception e) {
            log.error("Failed to publish event for ticket {} to queue {}: {}",
                    event.getTicketId(), targetQueue, e.getMessage(), e);
            throw new RuntimeException("Failed to publish routed event", e);
        }
    }
}

package com.sentinel.routing.messaging;

import com.sentinel.routing.client.TicketIngestionClient;
import com.sentinel.routing.dto.TicketClassifiedEvent;
import com.sentinel.routing.dto.TicketRoutedEvent;
import com.sentinel.routing.model.RoutingDecision;
import com.sentinel.routing.service.TicketRoutingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ message listener for classified tickets
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TicketClassifiedListener {

    private final TicketRoutingService ticketRoutingService;
    private final TicketRoutedPublisher ticketRoutedPublisher;
    private final TicketIngestionClient ticketIngestionClient;

    /**
     * Listen for classified ticket events and route them to appropriate queues
     * 
     * @param event Ticket classified event
     */
    @RabbitListener(queues = "${rabbitmq.queue.classified}")
    public void handleTicketClassified(TicketClassifiedEvent event) {
        try {
            log.info("Received TicketClassified event: ticketId={}, category={}, confidence={}",
                    event.getTicketId(), event.getCategory(), event.getConfidence());

            // 1. Determine target queue based on routing logic
            String targetQueue = ticketRoutingService.determineTargetQueue(
                    event.getCategory(),
                    event.getConfidence());

            // 2. Save routing decision to database
            RoutingDecision decision = ticketRoutingService.saveRoutingDecision(
                    event.getTicketId(),
                    event.getCategory(),
                    event.getConfidence(),
                    targetQueue);

            // 3. Publish routed event to target queue
            TicketRoutedEvent routedEvent = TicketRoutedEvent.create(
                    event.getTicketId(),
                    targetQueue,
                    event.getCategory(),
                    event.getConfidence());
            ticketRoutedPublisher.publishRoutedEvent(routedEvent, targetQueue);

            // 4. Update ticket status in Ticket Ingestion Service
            ticketIngestionClient.updateTicketStatus(event.getTicketId(), "ROUTED");

            log.info("Successfully routed ticket {} to queue {}", event.getTicketId(), targetQueue);

        } catch (Exception e) {
            log.error("Failed to process TicketClassified event for ticket {}: {}",
                    event.getTicketId(), e.getMessage(), e);
            // Exception will trigger retry mechanism configured in RabbitMQ
            throw new RuntimeException("Failed to route ticket", e);
        }
    }
}

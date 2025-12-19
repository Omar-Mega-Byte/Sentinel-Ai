package com.sentinel.aiclassification.messaging;

import com.sentinel.aiclassification.event.TicketCreatedEvent;
import com.sentinel.aiclassification.service.ClassificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ consumer for pending ticket events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQConsumer {

    private final ClassificationService classificationService;

    /**
     * Listen for TicketCreated events from the pending queue.
     *
     * @param event the ticket created event
     */
    @RabbitListener(queues = "${rabbitmq.queue.pending}")
    public void handleTicketCreated(TicketCreatedEvent event) {
        log.info("Received TicketCreated event for ticket: {}", event.getTicketId());

        try {
            classificationService.processTicketClassification(event.getTicketId());
            log.info("Successfully processed classification for ticket: {}", event.getTicketId());
        } catch (com.sentinel.aiclassification.exception.GroqApiException e) {
            if (e.getCause() instanceof org.springframework.web.reactive.function.client.WebClientResponseException.BadRequest
                    ||
                    e.getCause() instanceof org.springframework.web.reactive.function.client.WebClientResponseException.Unauthorized
                    ||
                    e.getCause() instanceof org.springframework.web.reactive.function.client.WebClientResponseException.Forbidden) {

                log.error("Non-recoverable Groq API error for ticket {}: {}. NOT retrying.", event.getTicketId(),
                        e.getMessage());
                // Swallow exception to prevent infinite retry loop for bad requests
            } else {
                log.error("Recoverable error processing ticket {}: {}", event.getTicketId(), e.getMessage());
                throw e; // Rethrow to trigger retry
            }
        } catch (Exception e) {
            log.error("Error processing ticket {}: {}", event.getTicketId(), e.getMessage(), e);
            // Exception will be caught by RabbitMQ and trigger retry/DLQ
            throw e;
        }
    }
}

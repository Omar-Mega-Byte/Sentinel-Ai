package com.sentinel.query.event;

import com.sentinel.query.config.RabbitMQConfig;
import com.sentinel.query.service.TicketQueryService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TicketEventListener {

    private final TicketQueryService service;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TICKET_CREATED_QUERY)
    public void onTicketCreated(TicketCreatedEvent event) {
        log.info("Received TicketCreatedEvent: {}", event);
        service.handleTicketCreated(event.getId(), event.getTitle(), event.getDescription(), event.getStatus(),
                event.getPriority(), event.getCustomerId(), event.getCreatedAt());
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TICKET_UPDATED_QUERY)
    public void onTicketUpdated(TicketUpdatedEvent event) {
        log.info("Received TicketUpdatedEvent: {}", event);
        service.handleTicketUpdated(event.getId(), event.getStatus(), event.getPriority(), event.getCategory());
    }

    @Data
    public static class TicketCreatedEvent {
        private UUID id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private String customerId;
        private LocalDateTime createdAt;
    }

    @Data
    public static class TicketUpdatedEvent {
        private UUID id;
        private String status;
        private String priority;
        private String category;
    }
}

package com.sentinel.routing.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for routing service
 */
@Configuration
@ConfigurationProperties(prefix = "routing")
@Data
public class RoutingProperties {

    /**
     * Confidence threshold for routing decisions (default: 0.6)
     * Tickets with confidence >= threshold go to specific department queues
     * Tickets with confidence < threshold go to general queue
     */
    private double confidenceThreshold = 0.6;

    /**
     * Ticket Ingestion Service configuration
     */
    private TicketIngestionService ticketIngestionService = new TicketIngestionService();

    @Data
    public static class TicketIngestionService {
        private String url = "http://localhost:8081";
    }
}

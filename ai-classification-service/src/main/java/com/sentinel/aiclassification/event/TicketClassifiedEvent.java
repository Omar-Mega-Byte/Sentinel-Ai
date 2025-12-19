package com.sentinel.aiclassification.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event representing a classified ticket.
 * Published to RabbitMQ ticket.classified queue.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketClassifiedEvent {

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("ticketId")
    private Long ticketId;

    @JsonProperty("category")
    private String category;

    @JsonProperty("confidence")
    private BigDecimal confidence;

    @JsonProperty("modelVersion")
    private String modelVersion;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}

package com.sentinel.routing.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event DTO for publishing messages to department queues
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketRoutedEvent {

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("ticketId")
    private Long ticketId;

    @JsonProperty("targetQueue")
    private String targetQueue;

    @JsonProperty("category")
    private String category;

    @JsonProperty("confidence")
    private Double confidence;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    public static TicketRoutedEvent create(Long ticketId, String targetQueue, String category, Double confidence) {
        return TicketRoutedEvent.builder()
                .eventType("TicketRouted")
                .ticketId(ticketId)
                .targetQueue(targetQueue)
                .category(category)
                .confidence(confidence)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

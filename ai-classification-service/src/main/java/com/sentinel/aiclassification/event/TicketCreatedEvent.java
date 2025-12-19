package com.sentinel.aiclassification.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event representing a newly created ticket.
 * Consumed from RabbitMQ ticket.pending queue.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketCreatedEvent {

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("ticketId")
    private Long ticketId;

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("description")
    private String description;

    @JsonProperty("userEmail")
    private String userEmail;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}

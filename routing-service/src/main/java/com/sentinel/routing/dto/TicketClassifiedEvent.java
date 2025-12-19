package com.sentinel.routing.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event DTO for consumed messages from ticket.classified queue
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketClassifiedEvent {

    @NotBlank(message = "Event type is required")
    @JsonProperty("eventType")
    private String eventType;

    @NotNull(message = "Ticket ID is required")
    @JsonProperty("ticketId")
    private Long ticketId;

    @NotBlank(message = "Category is required")
    @JsonProperty("category")
    private String category;

    @NotNull(message = "Confidence is required")
    @DecimalMin(value = "0.0", message = "Confidence must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Confidence must be at most 1.0")
    @JsonProperty("confidence")
    private Double confidence;

    @JsonProperty("modelVersion")
    private String modelVersion;

    @NotNull(message = "Timestamp is required")
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}

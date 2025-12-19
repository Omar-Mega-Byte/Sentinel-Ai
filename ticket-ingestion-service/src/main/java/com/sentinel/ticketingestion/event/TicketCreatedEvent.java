package com.sentinel.ticketingestion.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketCreatedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Builder.Default
    private String eventType = "TicketCreated";
    private Long ticketId;
    private String subject;
    private String description;
    private String userEmail;
    private LocalDateTime timestamp;
    private String correlationId;
}

package com.sentinel.ticketingestion.dto;

import com.sentinel.ticketingestion.model.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload containing ticket details")
public class TicketResponse {

    @Schema(description = "Unique ticket identifier", example = "123")
    private Long id;

    @Schema(description = "Brief summary of the issue", example = "Cannot access my account")
    private String subject;

    @Schema(description = "Detailed description of the issue")
    private String description;

    @Schema(description = "User's email address", example = "user@example.com")
    private String userEmail;

    @Schema(description = "Current status of the ticket", example = "PENDING")
    private TicketStatus status;

    @Schema(description = "Timestamp when ticket was created", example = "2025-12-05T15:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when ticket was last updated", example = "2025-12-05T15:30:00")
    private LocalDateTime updatedAt;
}

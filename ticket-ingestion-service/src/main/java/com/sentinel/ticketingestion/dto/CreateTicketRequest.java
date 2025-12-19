package com.sentinel.ticketingestion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating a new support ticket")
public class CreateTicketRequest {

    @NotBlank(message = "Subject is required and cannot be blank")
    @Size(min = 5, max = 200, message = "Subject must be between 5 and 200 characters")
    @Schema(description = "Brief summary of the issue", example = "Cannot access my account")
    private String subject;

    @NotBlank(message = "Description is required and cannot be blank")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    @Schema(description = "Detailed description of the issue", example = "I forgot my password and the reset link is not working")
    private String description;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Schema(description = "User's email address for contact", example = "user@example.com")
    private String userEmail;
}

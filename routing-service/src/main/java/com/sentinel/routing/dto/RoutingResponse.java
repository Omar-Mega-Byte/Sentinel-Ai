package com.sentinel.routing.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for GET /api/routing/{ticketId}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoutingResponse {

    @JsonProperty("ticketId")
    private Long ticketId;

    @JsonProperty("category")
    private String category;

    @JsonProperty("confidenceScore")
    private BigDecimal confidenceScore;

    @JsonProperty("targetQueue")
    private String targetQueue;

    @JsonProperty("routedAt")
    private LocalDateTime routedAt;
}

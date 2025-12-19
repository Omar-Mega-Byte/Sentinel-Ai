package com.sentinel.routing.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for GET /api/routing/stats
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoutingStatsResponse {

    @JsonProperty("totalRouted")
    private Long totalRouted;

    @JsonProperty("billingCount")
    private Long billingCount;

    @JsonProperty("techCount")
    private Long techCount;

    @JsonProperty("generalCount")
    private Long generalCount;

    @JsonProperty("avgConfidence")
    private BigDecimal avgConfidence;
}

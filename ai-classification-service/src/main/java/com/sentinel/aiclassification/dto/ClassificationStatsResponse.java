package com.sentinel.aiclassification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Response DTO for classification statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassificationStatsResponse {

    @JsonProperty("totalClassifications")
    private Long totalClassifications;

    @JsonProperty("categoryDistribution")
    private Map<String, Long> categoryDistribution;

    @JsonProperty("averageConfidence")
    private BigDecimal averageConfidence;

    @JsonProperty("averageProcessingTimeMs")
    private Double averageProcessingTimeMs;
}

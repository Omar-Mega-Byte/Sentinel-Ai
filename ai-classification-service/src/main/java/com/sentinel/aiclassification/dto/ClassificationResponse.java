package com.sentinel.aiclassification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for classification queries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassificationResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("ticketId")
    private Long ticketId;

    @JsonProperty("category")
    private String category;

    @JsonProperty("confidence")
    private BigDecimal confidence;

    @JsonProperty("modelVersion")
    private String modelVersion;

    @JsonProperty("processingTimeMs")
    private Integer processingTimeMs;

    @JsonProperty("classifiedAt")
    private LocalDateTime classifiedAt;
}

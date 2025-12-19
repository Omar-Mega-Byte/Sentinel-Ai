package com.sentinel.aiclassification.controller;

import com.sentinel.aiclassification.dto.ClassificationResponse;
import com.sentinel.aiclassification.dto.ClassificationStatsResponse;
import com.sentinel.aiclassification.service.ClassificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for classification queries.
 */
@RestController
@RequestMapping("/api/classifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Classification", description = "Ticket classification API")
public class ClassificationController {

    private final ClassificationService classificationService;

    /**
     * Get classification result for a specific ticket.
     *
     * @param ticketId the ticket ID
     * @return classification response
     */
    @GetMapping("/{ticketId}")
    @Operation(summary = "Get classification by ticket ID", description = "Retrieve the most recent classification result for a ticket")
    public ResponseEntity<ClassificationResponse> getClassification(
            @PathVariable Long ticketId) {
        log.info("GET /api/classifications/{}", ticketId);
        ClassificationResponse response = classificationService.getClassification(ticketId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get classification statistics.
     *
     * @return statistics response
     */
    @GetMapping("/stats")
    @Operation(summary = "Get classification statistics", description = "Retrieve overall classification statistics including category distribution and average confidence")
    public ResponseEntity<ClassificationStatsResponse> getStatistics() {
        log.info("GET /api/classifications/stats");
        ClassificationStatsResponse response = classificationService.getStatistics();
        return ResponseEntity.ok(response);
    }
}

package com.sentinel.routing.controller;

import com.sentinel.routing.dto.RoutingResponse;
import com.sentinel.routing.dto.RoutingStatsResponse;
import com.sentinel.routing.service.TicketRoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for routing operations
 */
@RestController
@RequestMapping("/api/routing")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Routing", description = "Ticket routing management API")
public class RoutingController {

    private final TicketRoutingService ticketRoutingService;

    /**
     * Get routing decision for a specific ticket
     */
    @GetMapping("/{ticketId}")
    @Operation(summary = "Get routing decision", description = "Retrieve routing decision for a specific ticket")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Routing decision found"),
            @ApiResponse(responseCode = "404", description = "Routing decision not found")
    })
    public ResponseEntity<RoutingResponse> getRoutingByTicketId(
            @Parameter(description = "Ticket ID", required = true) @PathVariable Long ticketId) {

        log.info("GET /api/routing/{}", ticketId);
        RoutingResponse response = ticketRoutingService.getRoutingByTicketId(ticketId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get routing statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get routing statistics", description = "Retrieve statistics about ticket routing")
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<RoutingStatsResponse> getRoutingStats() {
        log.info("GET /api/routing/stats");
        RoutingStatsResponse stats = ticketRoutingService.getRoutingStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the routing service is healthy")
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "routing-service");
        return ResponseEntity.ok(health);
    }
}

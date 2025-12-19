package com.sentinel.routing.controller;

import com.sentinel.routing.dto.RoutingResponse;
import com.sentinel.routing.dto.RoutingStatsResponse;
import com.sentinel.routing.exception.RoutingNotFoundException;
import com.sentinel.routing.service.TicketRoutingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RoutingController
 */
@WebMvcTest(RoutingController.class)
@DisplayName("Routing Controller Integration Tests")
class RoutingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TicketRoutingService ticketRoutingService;

    @Test
    @DisplayName("GET /api/routing/{ticketId} should return routing decision")
    void shouldReturnRoutingDecision() throws Exception {
        // Given
        Long ticketId = 123L;
        RoutingResponse response = RoutingResponse.builder()
                .ticketId(ticketId)
                .category("Billing")
                .confidenceScore(new BigDecimal("0.85"))
                .targetQueue("ticket.billing")
                .routedAt(LocalDateTime.now())
                .build();

        when(ticketRoutingService.getRoutingByTicketId(ticketId)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/routing/{ticketId}", ticketId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ticketId").value(ticketId))
                .andExpect(jsonPath("$.category").value("Billing"))
                .andExpect(jsonPath("$.confidenceScore").value(0.85))
                .andExpect(jsonPath("$.targetQueue").value("ticket.billing"));
    }

    @Test
    @DisplayName("GET /api/routing/{ticketId} should return 404 when not found")
    void shouldReturn404WhenRoutingNotFound() throws Exception {
        // Given
        Long ticketId = 999L;
        when(ticketRoutingService.getRoutingByTicketId(ticketId))
                .thenThrow(new RoutingNotFoundException("Routing decision not found for ticket ID: " + ticketId));

        // When & Then
        mockMvc.perform(get("/api/routing/{ticketId}", ticketId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("GET /api/routing/stats should return routing statistics")
    void shouldReturnRoutingStats() throws Exception {
        // Given
        RoutingStatsResponse stats = RoutingStatsResponse.builder()
                .totalRouted(100L)
                .billingCount(40L)
                .techCount(35L)
                .generalCount(25L)
                .avgConfidence(new BigDecimal("0.72"))
                .build();

        when(ticketRoutingService.getRoutingStats()).thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/routing/stats"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalRouted").value(100))
                .andExpect(jsonPath("$.billingCount").value(40))
                .andExpect(jsonPath("$.techCount").value(35))
                .andExpect(jsonPath("$.generalCount").value(25))
                .andExpect(jsonPath("$.avgConfidence").value(0.72));
    }

    @Test
    @DisplayName("GET /api/routing/health should return healthy status")
    void shouldReturnHealthyStatus() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/routing/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("routing-service"));
    }
}

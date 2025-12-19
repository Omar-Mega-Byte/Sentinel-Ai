package com.sentinel.routing.service;

import com.sentinel.routing.config.RoutingProperties;
import com.sentinel.routing.repository.RoutingDecisionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TicketRoutingService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Ticket Routing Service Tests")
class TicketRoutingServiceTest {

    @Mock
    private RoutingDecisionRepository routingDecisionRepository;

    @Mock
    private RoutingProperties routingProperties;

    @InjectMocks
    private TicketRoutingService ticketRoutingService;

    private static final String BILLING_QUEUE = "ticket.billing";
    private static final String TECH_QUEUE = "ticket.tech";
    private static final String GENERAL_QUEUE = "ticket.general";
    private static final double CONFIDENCE_THRESHOLD = 0.6;

    @BeforeEach
    void setUp() {
        when(routingProperties.getConfidenceThreshold()).thenReturn(CONFIDENCE_THRESHOLD);

        // Set queue names using reflection
        ReflectionTestUtils.setField(ticketRoutingService, "billingQueue", BILLING_QUEUE);
        ReflectionTestUtils.setField(ticketRoutingService, "techQueue", TECH_QUEUE);
        ReflectionTestUtils.setField(ticketRoutingService, "generalQueue", GENERAL_QUEUE);
    }

    @Test
    @DisplayName("Should route high confidence Billing ticket to billing queue")
    void shouldRouteHighConfidenceBillingToQueue() {
        // Given
        String category = "Billing";
        double confidence = 0.85;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(BILLING_QUEUE);
    }

    @Test
    @DisplayName("Should route high confidence Tech Support ticket to tech queue")
    void shouldRouteHighConfidenceTechToQueue() {
        // Given
        String category = "Tech Support";
        double confidence = 0.92;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(TECH_QUEUE);
    }

    @Test
    @DisplayName("Should route low confidence ticket to general queue")
    void shouldRouteLowConfidenceToGeneral() {
        // Given
        String category = "Billing";
        double confidence = 0.45;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(GENERAL_QUEUE);
    }

    @Test
    @DisplayName("Should route General category to general queue regardless of confidence")
    void shouldRouteGeneralCategoryToGeneral() {
        // Given
        String category = "General";
        double confidence = 0.95;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(GENERAL_QUEUE);
    }

    @Test
    @DisplayName("Should route ticket at threshold boundary to specific queue")
    void shouldRouteThresholdBoundaryToSpecificQueue() {
        // Given
        String category = "Billing";
        double confidence = 0.6; // Exactly at threshold

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(BILLING_QUEUE);
    }

    @Test
    @DisplayName("Should route ticket just below threshold to general queue")
    void shouldRouteJustBelowThresholdToGeneral() {
        // Given
        String category = "Tech Support";
        double confidence = 0.59; // Just below threshold

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(GENERAL_QUEUE);
    }

    @Test
    @DisplayName("Should route unknown category to general queue")
    void shouldRouteUnknownCategoryToGeneral() {
        // Given
        String category = "Unknown";
        double confidence = 0.85;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(GENERAL_QUEUE);
    }

    @Test
    @DisplayName("Should handle case-insensitive General category")
    void shouldHandleCaseInsensitiveGeneral() {
        // Given
        String category = "general";
        double confidence = 0.95;

        // When
        String targetQueue = ticketRoutingService.determineTargetQueue(category, confidence);

        // Then
        assertThat(targetQueue).isEqualTo(GENERAL_QUEUE);
    }
}

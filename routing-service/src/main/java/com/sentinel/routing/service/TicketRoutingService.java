package com.sentinel.routing.service;

import com.sentinel.routing.config.RoutingProperties;
import com.sentinel.routing.dto.RoutingResponse;
import com.sentinel.routing.dto.RoutingStatsResponse;
import com.sentinel.routing.exception.RoutingNotFoundException;
import com.sentinel.routing.model.RoutingDecision;
import com.sentinel.routing.repository.RoutingDecisionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Core routing logic service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketRoutingService {

    private final RoutingDecisionRepository routingDecisionRepository;
    private final RoutingProperties routingProperties;

    @Value("${rabbitmq.queue.billing}")
    private String billingQueue;

    @Value("${rabbitmq.queue.tech}")
    private String techQueue;

    @Value("${rabbitmq.queue.general}")
    private String generalQueue;

    /**
     * Determine target queue based on category and confidence score
     * 
     * @param category   Classification category (Billing, Tech Support, General)
     * @param confidence AI confidence score (0.0-1.0)
     * @return Target queue name
     */
    public String determineTargetQueue(String category, double confidence) {
        double threshold = routingProperties.getConfidenceThreshold();

        log.info("Determining target queue for category: {}, confidence: {}, threshold: {}",
                category, confidence, threshold);

        // Low confidence or General category always goes to general queue
        if (confidence < threshold || "General".equalsIgnoreCase(category)) {
            log.info("Routing to general queue (low confidence or general category)");
            return generalQueue;
        }

        // High confidence routing based on category
        // Normalize category for flexible matching (e.g., "Tech Support" ->
        // "TECH_SUPPORT")
        String normalizedCategory = category.toUpperCase().replace(" ", "_");

        String targetQueue = switch (normalizedCategory) {
            case "BILLING" -> billingQueue;
            case "TECH_SUPPORT" -> techQueue;
            default -> generalQueue;
        };

        log.info("Routing to queue: {}", targetQueue);
        return targetQueue;
    }

    /**
     * Save routing decision to database
     */
    @Transactional
    public RoutingDecision saveRoutingDecision(Long ticketId, String category,
            double confidence, String targetQueue) {
        log.info("Saving routing decision for ticket {}: category={}, confidence={}, queue={}",
                ticketId, category, confidence, targetQueue);

        RoutingDecision decision = new RoutingDecision();
        decision.setTicketId(ticketId);
        decision.setCategory(category);
        decision.setConfidenceScore(BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP));
        decision.setTargetQueue(targetQueue);

        RoutingDecision saved = routingDecisionRepository.save(decision);
        log.info("Routing decision saved with ID: {}", saved.getId());

        return saved;
    }

    /**
     * Get routing decision by ticket ID
     */
    @Transactional(readOnly = true)
    public RoutingResponse getRoutingByTicketId(Long ticketId) {
        log.info("Fetching routing decision for ticket: {}", ticketId);

        RoutingDecision decision = routingDecisionRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new RoutingNotFoundException(
                        "Routing decision not found for ticket ID: " + ticketId));

        return RoutingResponse.builder()
                .ticketId(decision.getTicketId())
                .category(decision.getCategory())
                .confidenceScore(decision.getConfidenceScore())
                .targetQueue(decision.getTargetQueue())
                .routedAt(decision.getRoutedAt())
                .build();
    }

    /**
     * Get routing statistics
     */
    @Transactional(readOnly = true)
    public RoutingStatsResponse getRoutingStats() {
        log.info("Fetching routing statistics");

        Long totalRouted = routingDecisionRepository.countTotalRoutingDecisions();
        Long billingCount = routingDecisionRepository.countByTargetQueue(billingQueue);
        Long techCount = routingDecisionRepository.countByTargetQueue(techQueue);
        Long generalCount = routingDecisionRepository.countByTargetQueue(generalQueue);
        BigDecimal avgConfidence = routingDecisionRepository.findAverageConfidenceScore();

        if (avgConfidence == null) {
            avgConfidence = BigDecimal.ZERO;
        }

        return RoutingStatsResponse.builder()
                .totalRouted(totalRouted != null ? totalRouted : 0L)
                .billingCount(billingCount != null ? billingCount : 0L)
                .techCount(techCount != null ? techCount : 0L)
                .generalCount(generalCount != null ? generalCount : 0L)
                .avgConfidence(avgConfidence.setScale(2, RoundingMode.HALF_UP))
                .build();
    }
}

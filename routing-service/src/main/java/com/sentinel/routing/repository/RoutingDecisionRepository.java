package com.sentinel.routing.repository;

import com.sentinel.routing.model.RoutingDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoutingDecisionRepository extends JpaRepository<RoutingDecision, Long> {

    /**
     * Find routing decision by ticket ID
     */
    Optional<RoutingDecision> findByTicketId(Long ticketId);

    /**
     * Find all routing decisions for a specific target queue
     */
    List<RoutingDecision> findByTargetQueue(String targetQueue);

    /**
     * Count routing decisions by target queue
     */
    Long countByTargetQueue(String targetQueue);

    /**
     * Calculate average confidence score across all routing decisions
     */
    @Query("SELECT AVG(r.confidenceScore) FROM RoutingDecision r")
    BigDecimal findAverageConfidenceScore();

    /**
     * Count total routing decisions
     */
    @Query("SELECT COUNT(r) FROM RoutingDecision r")
    Long countTotalRoutingDecisions();
}

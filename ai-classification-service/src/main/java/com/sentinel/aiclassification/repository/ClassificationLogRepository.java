package com.sentinel.aiclassification.repository;

import com.sentinel.aiclassification.model.ClassificationLog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository for ClassificationLog entity.
 */
@Repository
public interface ClassificationLogRepository extends JpaRepository<ClassificationLog, Long> {

    /**
     * Find the most recent classification log for a ticket.
     *
     * @param ticketId the ticket ID
     * @return the most recent classification log
     */
    Optional<ClassificationLog> findFirstByTicketIdOrderByCreatedAtDesc(Long ticketId);

    /**
     * Find all classification logs for a ticket.
     *
     * @param ticketId the ticket ID
     * @return list of classification logs
     */
    List<ClassificationLog> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    /**
     * Count classifications by category.
     *
     * @return map of category to count
     */
    @Query("SELECT c.category as category, COUNT(c) as count FROM ClassificationLog c GROUP BY c.category")
    List<Map<String, Object>> countByCategory();

    /**
     * Calculate average confidence score.
     *
     * @return average confidence score
     */
    @Query("SELECT AVG(c.confidenceScore) FROM ClassificationLog c WHERE c.confidenceScore IS NOT NULL")
    BigDecimal calculateAverageConfidence();

    /**
     * Calculate average processing time.
     *
     * @return average processing time in milliseconds
     */
    @Query("SELECT AVG(c.processingTimeMs) FROM ClassificationLog c WHERE c.processingTimeMs IS NOT NULL")
    Double calculateAverageProcessingTime();

    /**
     * Count total classifications.
     *
     * @return total count
     */
    @Query("SELECT COUNT(c) FROM ClassificationLog c")
    Long countTotal();
}

package com.sentinel.aiclassification.service;

import com.sentinel.aiclassification.dto.ClassificationResponse;
import com.sentinel.aiclassification.dto.ClassificationStatsResponse;
import com.sentinel.aiclassification.dto.TicketDto;
import com.sentinel.aiclassification.event.TicketClassifiedEvent;
import com.sentinel.aiclassification.messaging.RabbitMQPublisher;
import com.sentinel.aiclassification.model.ClassificationLog;
import com.sentinel.aiclassification.model.TicketCategory;
import com.sentinel.aiclassification.repository.ClassificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core service for ticket classification orchestration.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassificationService {

    private final GroqApiService groqApiService;
    private final TicketIngestionClient ticketIngestionClient;
    private final ClassificationLogRepository classificationLogRepository;
    private final RabbitMQPublisher rabbitMQPublisher;

    @Value("${groq.api.model}")
    private String modelVersion;

    /**
     * Process a ticket for classification.
     * This is the main orchestration method called by the RabbitMQ consumer.
     *
     * @param ticketId the ticket ID to classify
     */
    @Transactional
    @SuppressWarnings("null") // JpaRepository.save() never returns null
    public void processTicketClassification(Long ticketId) {
        log.info("Starting classification process for ticket: {}", ticketId);

        long startTime = System.currentTimeMillis();

        try {
            // Step 1: Fetch ticket details
            TicketDto ticket = ticketIngestionClient.getTicketById(ticketId);

            // Step 2: Call Groq AI for classification
            Map<String, Object> classificationResult = groqApiService.classifyTicket(
                    ticket.getSubject(),
                    ticket.getDescription());

            TicketCategory category = (TicketCategory) classificationResult.get("category");
            BigDecimal confidence = (BigDecimal) classificationResult.get("confidence");
            String rawResponse = (String) classificationResult.get("rawResponse");

            long processingTime = System.currentTimeMillis() - startTime;

            // Step 3: Build prompt for audit log
            String prompt = buildPrompt(ticket.getSubject(), ticket.getDescription());

            // Step 4: Save classification log
            ClassificationLog classificationLog = ClassificationLog.builder()
                    .ticketId(ticketId)
                    .prompt(prompt)
                    .aiResponse(rawResponse)
                    .category(category)
                    .confidenceScore(confidence)
                    .modelVersion(modelVersion)
                    .processingTimeMs((int) processingTime)
                    .build();

            classificationLogRepository.save(classificationLog);

            // Step 5: Publish classification event
            TicketClassifiedEvent event = TicketClassifiedEvent.builder()
                    .eventType("TicketClassified")
                    .ticketId(ticketId)
                    .category(category.name())
                    .confidence(confidence)
                    .modelVersion(modelVersion)
                    .timestamp(LocalDateTime.now())
                    .build();

            rabbitMQPublisher.publishClassifiedEvent(event);

            log.info("Successfully classified ticket {} as {} with confidence {}",
                    ticketId, category, confidence);

        } catch (Exception e) {
            log.error("Failed to classify ticket {}", ticketId, e);
            throw e; // Re-throw to trigger RabbitMQ retry/DLQ
        }
    }

    /**
     * Get classification result for a ticket.
     *
     * @param ticketId the ticket ID
     * @return classification response
     */
    public ClassificationResponse getClassification(Long ticketId) {
        ClassificationLog classificationLog = classificationLogRepository
                .findFirstByTicketIdOrderByCreatedAtDesc(ticketId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No classification found for ticket: " + ticketId));

        return ClassificationResponse.builder()
                .id(classificationLog.getId())
                .ticketId(classificationLog.getTicketId())
                .category(classificationLog.getCategory().name())
                .confidence(classificationLog.getConfidenceScore())
                .modelVersion(classificationLog.getModelVersion())
                .processingTimeMs(classificationLog.getProcessingTimeMs())
                .classifiedAt(classificationLog.getCreatedAt())
                .build();
    }

    /**
     * Get classification statistics.
     *
     * @return statistics response
     */
    public ClassificationStatsResponse getStatistics() {
        Long totalClassifications = classificationLogRepository.countTotal();

        // Get category distribution
        List<Map<String, Object>> categoryData = classificationLogRepository.countByCategory();
        Map<String, Long> categoryDistribution = new HashMap<>();
        for (Map<String, Object> entry : categoryData) {
            TicketCategory category = (TicketCategory) entry.get("category");
            Long count = ((Number) entry.get("count")).longValue();
            categoryDistribution.put(category.name(), count);
        }

        BigDecimal avgConfidence = classificationLogRepository.calculateAverageConfidence();
        Double avgProcessingTime = classificationLogRepository.calculateAverageProcessingTime();

        return ClassificationStatsResponse.builder()
                .totalClassifications(totalClassifications)
                .categoryDistribution(categoryDistribution)
                .averageConfidence(avgConfidence)
                .averageProcessingTimeMs(avgProcessingTime)
                .build();
    }

    /**
     * Build the prompt string for audit purposes.
     */
    private String buildPrompt(String subject, String description) {
        return String.format("Subject: %s\nDescription: %s",
                subject != null ? subject : "N/A",
                description != null ? description : "N/A");
    }
}

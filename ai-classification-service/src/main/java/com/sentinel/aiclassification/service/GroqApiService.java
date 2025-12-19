package com.sentinel.aiclassification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentinel.aiclassification.dto.GroqRequest;
import com.sentinel.aiclassification.dto.GroqResponse;
import com.sentinel.aiclassification.exception.GroqApiException;
import com.sentinel.aiclassification.model.TicketCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Service for interacting with Groq AI API.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GroqApiService {

    @Qualifier("groqWebClient")
    private final WebClient groqWebClient;

    private final ObjectMapper objectMapper;

    @Value("${groq.api.model}")
    private String model;

    @Value("${groq.api.temperature}")
    private double temperature;

    @Value("${groq.api.max-retries}")
    private int maxRetries;

    private static final String CLASSIFICATION_PROMPT_TEMPLATE = """
            You are a support ticket classification AI. Classify the following support ticket into one of these categories:
            - BILLING: Issues related to payments, invoices, subscriptions, refunds, or billing errors
            - TECH_SUPPORT: Technical issues, bugs, errors, system problems, or feature requests
            - GENERAL: General inquiries, questions, or issues that don't fit the above categories

            Respond ONLY with a valid JSON object in this exact format (no markdown, no code blocks):
            {"category": "BILLING|TECH_SUPPORT|GENERAL", "confidence": 0.0-1.0}

            Ticket Subject: %s
            Ticket Description: %s

            Classification:""";

    /**
     * Classify a ticket using Groq AI.
     *
     * @param subject     ticket subject
     * @param description ticket description
     * @return map containing category and confidence
     */
    @SuppressWarnings("null") // JpaRepository.save() never returns null
    public Map<String, Object> classifyTicket(String subject, String description) {
        String prompt = buildPrompt(subject, description);

        log.info("Sending classification request to Groq AI");
        log.debug("Prompt: {}", prompt);

        GroqRequest request = GroqRequest.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(100)
                .messages(List.of(
                        GroqRequest.Message.builder()
                                .role("user")
                                .content(prompt)
                                .build()))
                .build();

        try {
            log.info("Groq Request JSON: {}", objectMapper.writeValueAsString(request));
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize request for logging", e);
        }

        try {
            GroqResponse response = groqWebClient.post()
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(GroqResponse.class)
                    .retryWhen(Retry.backoff(maxRetries, Duration.ofSeconds(1))
                            .filter(throwable -> throwable instanceof WebClientResponseException.TooManyRequests
                                    || throwable instanceof WebClientResponseException.ServiceUnavailable))
                    .block();

            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                throw new GroqApiException("Empty response from Groq AI");
            }

            String content = response.getChoices().get(0).getMessage().getContent();
            log.debug("Groq AI response: {}", content);

            return parseClassificationResponse(content);

        } catch (WebClientResponseException e) {
            log.error("Groq API error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            log.info("Request that failed: {}", objectMapper.valueToTree(request));
            throw new GroqApiException(
                    "Groq API request failed: " + e.getMessage() + " body: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("Unexpected error calling Groq API", e);
            throw new GroqApiException("Failed to classify ticket: " + e.getMessage(), e);
        }
    }

    /**
     * Build the classification prompt.
     */
    private String buildPrompt(String subject, String description) {
        return String.format(CLASSIFICATION_PROMPT_TEMPLATE,
                subject != null ? subject : "N/A",
                description != null ? description : "N/A");
    }

    /**
     * Parse the AI response to extract category and confidence.
     */
    private Map<String, Object> parseClassificationResponse(String content) {
        try {
            // Clean the response (remove markdown code blocks if present)
            String cleanedContent = content.trim();
            if (cleanedContent.startsWith("```")) {
                cleanedContent = cleanedContent.replaceAll("```json\\s*", "")
                        .replaceAll("```\\s*", "")
                        .trim();
            }

            JsonNode jsonNode = objectMapper.readTree(cleanedContent);

            String categoryStr = jsonNode.get("category").asText();
            double confidence = jsonNode.get("confidence").asDouble();

            // Validate and normalize category
            TicketCategory category = TicketCategory.fromString(categoryStr);

            // Validate confidence
            if (confidence < 0.0 || confidence > 1.0) {
                log.warn("Invalid confidence score: {}, defaulting to 0.5", confidence);
                confidence = 0.5;
            }

            log.info("Classification result: category={}, confidence={}", category, confidence);

            return Map.of(
                    "category", category,
                    "confidence", BigDecimal.valueOf(confidence),
                    "rawResponse", content);

        } catch (JsonProcessingException e) {
            log.error("Failed to parse Groq AI response: {}", content, e);
            // Fallback to GENERAL with low confidence
            return Map.of(
                    "category", TicketCategory.GENERAL,
                    "confidence", BigDecimal.valueOf(0.3),
                    "rawResponse", content);
        }
    }
}

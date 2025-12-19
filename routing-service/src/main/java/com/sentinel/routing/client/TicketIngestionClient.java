package com.sentinel.routing.client;

import com.sentinel.routing.config.RoutingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * REST client for communicating with Ticket Ingestion Service
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TicketIngestionClient {

    private final RestTemplate restTemplate;
    private final RoutingProperties routingProperties;

    /**
     * Update ticket status in Ticket Ingestion Service
     * 
     * @param ticketId Ticket ID to update
     * @param status   New status (e.g., "ROUTED")
     */
    @SuppressWarnings("null")
    public void updateTicketStatus(Long ticketId, String status) {
        String url = routingProperties.getTicketIngestionService().getUrl()
                + "/api/tickets/" + ticketId + "/status";

        log.info("Updating ticket {} status to {} via {}", ticketId, status, url);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("status", status);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

            restTemplate.exchange(url, HttpMethod.PATCH, request, Void.class);

            log.info("Successfully updated ticket {} status to {}", ticketId, status);
        } catch (RestClientException e) {
            log.error("Failed to update ticket {} status: {}", ticketId, e.getMessage(), e);
            // Don't throw exception - routing should continue even if status update fails
            // This could be improved with retry logic or dead letter queue
        }
    }
}

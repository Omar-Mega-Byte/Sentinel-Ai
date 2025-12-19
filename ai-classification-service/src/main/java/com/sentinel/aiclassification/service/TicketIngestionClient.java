package com.sentinel.aiclassification.service;

import com.sentinel.aiclassification.dto.TicketDto;
import com.sentinel.aiclassification.exception.TicketFetchException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Client for fetching ticket details from Ticket Ingestion Service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketIngestionClient {

    @Qualifier("ticketIngestionWebClient")
    private final WebClient ticketIngestionWebClient;

    /**
     * Fetch ticket details by ID.
     *
     * @param ticketId the ticket ID
     * @return ticket details
     * @throws TicketFetchException if fetch fails
     */
    public TicketDto getTicketById(Long ticketId) {
        log.info("Fetching ticket details for ID: {}", ticketId);

        try {
            TicketDto ticket = ticketIngestionWebClient.get()
                    .uri("/api/tickets/{id}", ticketId)
                    .retrieve()
                    .bodyToMono(TicketDto.class)
                    .block();

            if (ticket == null) {
                throw new TicketFetchException("Ticket not found: " + ticketId);
            }

            log.info("Successfully fetched ticket: {}", ticketId);
            return ticket;

        } catch (WebClientResponseException.NotFound e) {
            log.error("Ticket not found: {}", ticketId);
            throw new TicketFetchException("Ticket not found: " + ticketId, e);
        } catch (WebClientResponseException e) {
            log.error("Error fetching ticket {}: {} - {}",
                    ticketId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new TicketFetchException(
                    "Failed to fetch ticket " + ticketId + ": " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching ticket {}", ticketId, e);
            throw new TicketFetchException(
                    "Unexpected error fetching ticket " + ticketId + ": " + e.getMessage(), e);
        }
    }
}

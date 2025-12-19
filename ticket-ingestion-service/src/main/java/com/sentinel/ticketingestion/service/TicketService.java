package com.sentinel.ticketingestion.service;

import com.sentinel.ticketingestion.dto.CreateTicketRequest;
import com.sentinel.ticketingestion.dto.TicketResponse;
import com.sentinel.ticketingestion.event.TicketCreatedEvent;
import com.sentinel.ticketingestion.exception.TicketNotFoundException;
import com.sentinel.ticketingestion.messaging.RabbitMQPublisher;
import com.sentinel.ticketingestion.model.Ticket;
import com.sentinel.ticketingestion.model.TicketStatus;
import com.sentinel.ticketingestion.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketService {

        private final TicketRepository ticketRepository;
        private final RabbitMQPublisher rabbitMQPublisher;

        @Transactional
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        public TicketResponse createTicket(CreateTicketRequest request) {
                String correlationId = UUID.randomUUID().toString();
                log.info("Creating ticket with correlationId: {}", correlationId);

                // Create and save ticket
                Ticket ticket = Ticket.builder()
                                .subject(request.getSubject())
                                .description(request.getDescription())
                                .userEmail(request.getUserEmail())
                                .status(TicketStatus.PENDING)
                                .build();

                Ticket savedTicket = ticketRepository.save(ticket);
                log.info("Ticket created with ID: {}, correlationId: {}", savedTicket.getId(), correlationId);

                // Publish event to RabbitMQ
                TicketCreatedEvent event = TicketCreatedEvent.builder()
                                .ticketId(savedTicket.getId())
                                .subject(savedTicket.getSubject())
                                .description(savedTicket.getDescription())
                                .userEmail(savedTicket.getUserEmail())
                                .timestamp(LocalDateTime.now())
                                .correlationId(correlationId)
                                .build();

                rabbitMQPublisher.publishTicketCreatedEvent(event);
                log.info("TicketCreatedEvent published for ticket ID: {}, correlationId: {}", savedTicket.getId(),
                                correlationId);

                return mapToResponse(savedTicket);
        }

        @SuppressWarnings("null") // JpaRepository.save() never returns null
        @Transactional(readOnly = true)
        public TicketResponse getTicketById(Long id) {
                log.debug("Fetching ticket with ID: {}", id);
                Ticket ticket = ticketRepository.findById(id)
                                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + id));
                return mapToResponse(ticket);
        }

        @SuppressWarnings("null") // JpaRepository.save() never returns null
        @Transactional
        public TicketResponse updateTicketStatus(Long id, TicketStatus status) {
                log.info("Updating ticket {} status to {}", id, status);
                Ticket ticket = ticketRepository.findById(id)
                                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + id));

                ticket.setStatus(status);
                Ticket savedTicket = ticketRepository.save(ticket);
                log.info("Ticket {} status updated to {}", id, status);
                return mapToResponse(savedTicket);
        }

        private TicketResponse mapToResponse(Ticket ticket) {
                return TicketResponse.builder()
                                .id(ticket.getId())
                                .subject(ticket.getSubject())
                                .description(ticket.getDescription())
                                .userEmail(ticket.getUserEmail())
                                .status(ticket.getStatus())
                                .createdAt(ticket.getCreatedAt())
                                .updatedAt(ticket.getUpdatedAt())
                                .build();
        }
}

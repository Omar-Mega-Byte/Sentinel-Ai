package com.sentinel.ticketingestion.repository;

import com.sentinel.ticketingestion.model.Ticket;
import com.sentinel.ticketingestion.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByUserEmail(String userEmail);

    List<Ticket> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(TicketStatus status);
}

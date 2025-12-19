package com.sentinel.query.repository;

import com.sentinel.query.domain.TicketView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TicketViewRepository extends JpaRepository<TicketView, UUID> {
    List<TicketView> findByStatus(String status);

    List<TicketView> findByCustomerId(String customerId);
}

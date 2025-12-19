package com.sentinel.query.service;

import com.sentinel.query.domain.TicketView;
import com.sentinel.query.repository.TicketViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketQueryService {

    private final TicketViewRepository repository;

    @Transactional
    public void handleTicketCreated(UUID id, String title, String description, String status, String priority,
            String customerId, LocalDateTime createdAt) {
        log.info("Creating ticket view for id: {}", id);
        TicketView view = TicketView.builder()
                .id(id)
                .title(title)
                .description(description)
                .status(status)
                .priority(priority)
                .customerId(customerId)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        repository.save(view);
    }

    @Transactional
    public void handleTicketUpdated(UUID id, String status, String priority, String category) {
        log.info("Updating ticket view for id: {}", id);
        repository.findById(id).ifPresentOrElse(view -> {
            if (status != null)
                view.setStatus(status);
            if (priority != null)
                view.setPriority(priority);
            if (category != null)
                view.setCategory(category);
            view.setUpdatedAt(LocalDateTime.now());
            repository.save(view);
        }, () -> log.warn("Ticket not found for update: {}", id));
    }

    public List<TicketView> getAllTickets() {
        return repository.findAll();
    }

    public TicketView getTicketById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Ticket not found"));
    }
}

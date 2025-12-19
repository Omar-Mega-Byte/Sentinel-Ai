package com.sentinel.query.controller;

import com.sentinel.query.domain.TicketView;
import com.sentinel.query.service.TicketQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketQueryController {

    private final TicketQueryService service;

    @GetMapping
    public ResponseEntity<List<TicketView>> getAllTickets() {
        return ResponseEntity.ok(service.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketView> getTicketById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getTicketById(id));
    }
}

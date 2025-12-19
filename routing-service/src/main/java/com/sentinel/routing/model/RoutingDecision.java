package com.sentinel.routing.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "routing_decisions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoutingDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @Column(name = "confidence_score", nullable = false, precision = 3, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "target_queue", nullable = false, length = 100)
    private String targetQueue;

    @Column(name = "routed_at", nullable = false)
    private LocalDateTime routedAt;

    @PrePersist
    protected void onCreate() {
        if (routedAt == null) {
            routedAt = LocalDateTime.now();
        }
    }
}

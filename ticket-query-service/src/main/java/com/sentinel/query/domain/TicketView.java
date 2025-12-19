package com.sentinel.query.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ticket_view")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketView {

    @Id
    private UUID id;

    private String title;
    private String description;
    private String status;
    private String priority;
    private String category;

    private String customerId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}

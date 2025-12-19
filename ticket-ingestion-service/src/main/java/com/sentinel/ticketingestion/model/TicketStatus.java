package com.sentinel.ticketingestion.model;

public enum TicketStatus {
    PENDING, // Just created, awaiting classification
    CLASSIFIED, // AI has classified the ticket
    ROUTED, // Routed to appropriate department queue
    RESOLVED // Ticket has been resolved
}

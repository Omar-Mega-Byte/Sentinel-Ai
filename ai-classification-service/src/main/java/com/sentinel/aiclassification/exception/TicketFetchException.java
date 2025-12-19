package com.sentinel.aiclassification.exception;

/**
 * Exception thrown when fetching ticket from Ticket Ingestion Service fails.
 */
public class TicketFetchException extends RuntimeException {

    public TicketFetchException(String message) {
        super(message);
    }

    public TicketFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}

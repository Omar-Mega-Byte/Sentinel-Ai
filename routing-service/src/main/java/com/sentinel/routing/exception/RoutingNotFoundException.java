package com.sentinel.routing.exception;

/**
 * Exception thrown when routing decision is not found
 */
public class RoutingNotFoundException extends RuntimeException {

    public RoutingNotFoundException(String message) {
        super(message);
    }

    public RoutingNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.sentinel.aiclassification.exception;

/**
 * Exception thrown when Groq AI API call fails.
 */
public class GroqApiException extends RuntimeException {

    public GroqApiException(String message) {
        super(message);
    }

    public GroqApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

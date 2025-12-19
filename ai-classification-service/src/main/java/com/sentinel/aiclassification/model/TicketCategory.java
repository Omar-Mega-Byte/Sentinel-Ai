package com.sentinel.aiclassification.model;

/**
 * Enum representing the possible categories for ticket classification.
 */
public enum TicketCategory {
    /**
     * Billing-related issues (payments, invoices, subscriptions)
     */
    BILLING,

    /**
     * Technical support issues (bugs, errors, system problems)
     */
    TECH_SUPPORT,

    /**
     * General inquiries and other issues
     */
    GENERAL;

    /**
     * Parse a string to TicketCategory enum.
     * Case-insensitive and handles variations.
     * 
     * @param value the string value to parse
     * @return the corresponding TicketCategory
     */
    public static TicketCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return GENERAL;
        }

        String normalized = value.trim().toUpperCase().replace(" ", "_");

        // Handle common variations
        return switch (normalized) {
            case "BILLING", "PAYMENT", "INVOICE", "SUBSCRIPTION" -> BILLING;
            case "TECH_SUPPORT", "TECHNICAL", "TECH", "SUPPORT", "BUG", "ERROR" -> TECH_SUPPORT;
            default -> GENERAL;
        };
    }
}

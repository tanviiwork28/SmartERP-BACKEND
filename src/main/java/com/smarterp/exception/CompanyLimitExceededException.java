package com.smarterp.exception;

/**
 * Thrown when a user attempts to create more companies than the allowed
 * maximum (5 per user). Mapped to HTTP 409 Conflict.
 */
public class CompanyLimitExceededException extends RuntimeException {

    public CompanyLimitExceededException(String message) {
        super(message);
    }
}

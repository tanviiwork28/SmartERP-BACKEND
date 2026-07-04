package com.smarterp.exception;

/**
 * Thrown for business-rule violations that are the caller's fault. Mapped to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

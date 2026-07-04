package com.smarterp.exception;

/**
 * Thrown when a resource cannot be deleted/modified because dependent records
 * exist (e.g. a ledger with posted transactions). Mapped to HTTP 409 Conflict.
 */
public class ResourceInUseException extends RuntimeException {

    public ResourceInUseException(String message) {
        super(message);
    }
}

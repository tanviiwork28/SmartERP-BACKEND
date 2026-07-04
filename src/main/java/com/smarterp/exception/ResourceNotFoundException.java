package com.smarterp.exception;

/**
 * Thrown when a requested entity does not exist. Mapped to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Convenience constructor: ResourceNotFoundException("User", "id", 42)
     * -> "User not found with id: '42'"
     */
    public ResourceNotFoundException(String resource, String field, Object value) {
        super("%s not found with %s: '%s'".formatted(resource, field, value));
    }
}

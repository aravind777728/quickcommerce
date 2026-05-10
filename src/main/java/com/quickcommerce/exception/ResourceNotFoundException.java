package com.quickcommerce.exception;

/**
 * ResourceNotFoundException — Thrown when a requested entity is not found.
 * Examples: User not found, Shop not found, Order not found.
 *
 * Extends RuntimeException so it doesn't need to be declared in method signatures.
 * The GlobalExceptionHandler catches this and returns a 404 HTTP response.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

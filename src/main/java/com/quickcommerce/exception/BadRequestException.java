package com.quickcommerce.exception;

/**
 * BadRequestException — Thrown for invalid business logic violations.
 * Examples: Duplicate email, insufficient stock, invalid role.
 *
 * The GlobalExceptionHandler catches this and returns a 400 HTTP response.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

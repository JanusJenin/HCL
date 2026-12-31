package com.janus.exam.common.exception;

/**
 * Thrown when client input fails business-level validation rules (HTTP 400).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

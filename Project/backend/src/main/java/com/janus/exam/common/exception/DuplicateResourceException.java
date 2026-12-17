package com.janus.exam.common.exception;

/**
 * Thrown when attempting to create or update a resource that violates a uniqueness rule (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

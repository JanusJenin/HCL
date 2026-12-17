package com.janus.exam.common.exception;

/**
 * Thrown when an operation is forbidden for the authenticated user (HTTP 403).
 */
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}

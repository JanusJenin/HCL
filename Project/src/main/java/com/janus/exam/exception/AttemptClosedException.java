package com.janus.exam.exception;

public class AttemptClosedException extends RuntimeException {
    public AttemptClosedException(String message) {
        super(message);
    }
}

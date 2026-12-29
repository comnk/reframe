package com.example.reframe.simulation.exceptions;

import org.springframework.http.HttpStatus;

// Anything that stops a configuration from being generated; the status says which kind of failure.
public class GenerationException extends RuntimeException {

    private final HttpStatus status;
    private final Long retryAfterSeconds;

    public GenerationException(HttpStatus status, String message, Long retryAfterSeconds) {
        super(message);
        this.status = status;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}

package com.sendistudio.base.app.handlers.exceptions;

import lombok.Getter;

/** Thrown by the rate limiter; the handler answers 429 with a Retry-After header. */
@Getter
public class TooManyRequestsException extends RuntimeException {

    private final long retryAfterSeconds;

    public TooManyRequestsException(long retryAfterSeconds) {
        super("Too many requests");
        this.retryAfterSeconds = retryAfterSeconds;
    }
}

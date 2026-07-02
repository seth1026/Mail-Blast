package com.mailblast.common.exception;

/**
 * Thrown when a daily rate limit is exceeded (e.g. Gmail 500/day limit).
 * Maps to HTTP 429 in {@link GlobalExceptionHandler}.
 */
public class RateLimitException extends RuntimeException {

    public RateLimitException(String message) {
        super(message);
    }

    public static RateLimitException gmailDailyLimit(String gmailEmail) {
        return new RateLimitException(
            String.format("Daily Gmail send limit reached for %s. Will resume tomorrow.", gmailEmail)
        );
    }
}

package com.mailblast.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * General-purpose business rule violation.
 * Maps to HTTP 400 by default, or the provided status.
 *
 * Use for domain logic errors (e.g. "cannot start a CANCELLED campaign").
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    // Convenience factories
    public static BusinessException conflict(String message) {
        return new BusinessException(message, HttpStatus.CONFLICT);
    }

    public static BusinessException unprocessable(String message) {
        return new BusinessException(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}

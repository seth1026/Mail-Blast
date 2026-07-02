package com.mailblast.common.exception;

/**
 * Thrown when a user attempts to access a resource outside their organization.
 * Maps to HTTP 403 in {@link GlobalExceptionHandler}.
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public static AccessDeniedException noAccess() {
        return new AccessDeniedException("You do not have access to this resource");
    }
}

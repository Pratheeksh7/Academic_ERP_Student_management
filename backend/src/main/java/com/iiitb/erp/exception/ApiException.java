package com.iiitb.erp.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * An expected error (bad input, not found, conflict). The GlobalExceptionHandler turns it
 * into a JSON response with the given status, so it never becomes a 500.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> fieldErrors;

    public ApiException(HttpStatus status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors == null ? Map.of() : fieldErrors;
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message, Map.of());
    }

    /** 400 tied to a form field, shown under that field in the React form. */
    public static ApiException badField(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message, Map.of(field, message));
    }

    /** 409 tied to a form field (duplicate value, capacity full ...). */
    public static ApiException conflict(String field, String message) {
        return new ApiException(HttpStatus.CONFLICT, message, Map.of(field, message));
    }

    public HttpStatus getStatus() { return status; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
}

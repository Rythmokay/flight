package org.flight.backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Raised when a request is well-formed but violates an airline business rule
 * (e.g. check-in window closed, fare sold out, booking already ticketed).
 */
public class BusinessRuleException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    public BusinessRuleException(String code, String message) {
        this(code, message, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    public BusinessRuleException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

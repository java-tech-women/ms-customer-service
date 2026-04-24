package com.system.customerservice.domain.exception;

public class BusinessRuleViolationException extends DomainException {
    public BusinessRuleViolationException(String message) {
        super(message, 422);
    }

    public BusinessRuleViolationException(String message, int status) {
        super(message, status);
    }
}

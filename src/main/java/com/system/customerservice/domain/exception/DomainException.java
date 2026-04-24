package com.system.customerservice.domain.exception;

import lombok.Getter;

@Getter
public class DomainException extends RuntimeException {
    private final int status;

    public DomainException(String message) {
        super(message);
        this.status = 422;
    }

    public DomainException(String message, int status) {
        super(message);
        this.status = status;
    }
}

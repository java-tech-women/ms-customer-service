package com.system.customerservice.domain.port.in;

import com.system.customerservice.domain.model.CustomerStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

public interface ValidateCustomerUseCase {
    ValidationResult execute(UUID id);

    @Data
    @Builder
    class ValidationResult {
        private UUID customerId;
        private boolean isAdult;
        private CustomerStatus status;
    }
}

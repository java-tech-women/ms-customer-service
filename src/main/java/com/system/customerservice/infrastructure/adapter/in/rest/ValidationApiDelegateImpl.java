package com.system.customerservice.infrastructure.adapter.in.rest;

import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerValidationResponse;
import com.system.customerservice.infrastructure.mapper.CustomerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ValidationApiDelegateImpl implements ValidationApiDelegate {

    private final ValidateCustomerUseCase validateUseCase;
    private final CustomerRestMapper mapper;

    @Override
    public ResponseEntity<CustomerValidationResponse> validateCustomer(UUID customerId) {
        ValidateCustomerUseCase.ValidationResult result = validateUseCase.execute(customerId);
        return ResponseEntity.ok(mapper.toValidationResponse(result));
    }
}

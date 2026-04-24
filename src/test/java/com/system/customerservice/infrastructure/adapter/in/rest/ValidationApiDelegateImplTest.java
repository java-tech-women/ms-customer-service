package com.system.customerservice.infrastructure.adapter.in.rest;

import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerValidationResponse;
import com.system.customerservice.infrastructure.mapper.CustomerRestMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationApiDelegateImplTest {

    @Mock private ValidateCustomerUseCase validateUseCase;
    @Mock private CustomerRestMapper mapper;

    @InjectMocks
    private ValidationApiDelegateImpl delegate;

    @Test
    void shouldValidateCustomerAndReturn200() {
        UUID id = UUID.randomUUID();
        ValidateCustomerUseCase.ValidationResult result = ValidateCustomerUseCase.ValidationResult.builder()
                .customerId(id)
                .isAdult(true)
                .status(CustomerStatus.A)
                .build();
        CustomerValidationResponse response = new CustomerValidationResponse();

        when(validateUseCase.execute(id)).thenReturn(result);
        when(mapper.toValidationResponse(result)).thenReturn(response);

        ResponseEntity<CustomerValidationResponse> httpResponse = delegate.validateCustomer(id);

        assertEquals(HttpStatus.OK, httpResponse.getStatusCode());
        assertSame(response, httpResponse.getBody());
    }
}

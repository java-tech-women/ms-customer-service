package com.system.customerservice.infrastructure.adapter.in.rest;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.in.CreateCustomerUseCase;
import com.system.customerservice.domain.port.in.GetCustomerByDocumentUseCase;
import com.system.customerservice.domain.port.in.InactivateCustomerUseCase;
import com.system.customerservice.domain.port.in.UpdateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CreateCustomerRequest;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerResponse;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.DocumentType;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.UpdateCustomerRequest;
import com.system.customerservice.infrastructure.mapper.CustomerRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomersApiDelegateImpl implements CustomersApiDelegate {

    private final CreateCustomerUseCase createUseCase;
    private final GetCustomerByDocumentUseCase getUseCase;
    private final UpdateCustomerUseCase updateUseCase;
    private final InactivateCustomerUseCase inactivateUseCase;
    private final CustomerRestMapper mapper;

    @Override
    public ResponseEntity<CustomerResponse> createCustomer(CreateCustomerRequest request) {
        Customer domain = mapper.toDomain(request);
        Customer saved = createUseCase.execute(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomerByDocument(DocumentType identificationType, String identificationNumber) {
        return getUseCase.execute(mapper.toDomain(identificationType), identificationNumber)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<CustomerResponse> updateCustomer(UUID customerId, UpdateCustomerRequest request) {
        Customer domain = mapper.toDomain(request);
        Customer updated = updateUseCase.execute(customerId, domain);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @Override
    public ResponseEntity<Void> inactivateCustomer(UUID customerId) {
        inactivateUseCase.execute(customerId);
        return ResponseEntity.noContent().build();
    }
}

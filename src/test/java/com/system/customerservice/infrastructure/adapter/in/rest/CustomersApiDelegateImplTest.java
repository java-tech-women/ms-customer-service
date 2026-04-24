package com.system.customerservice.infrastructure.adapter.in.rest;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.domain.port.in.CreateCustomerUseCase;
import com.system.customerservice.domain.port.in.GetCustomerByDocumentUseCase;
import com.system.customerservice.domain.port.in.InactivateCustomerUseCase;
import com.system.customerservice.domain.port.in.UpdateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CreateCustomerRequest;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerResponse;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.DocumentType;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.UpdateCustomerRequest;
import com.system.customerservice.infrastructure.mapper.CustomerRestMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomersApiDelegateImplTest {

    @Mock private CreateCustomerUseCase createUseCase;
    @Mock private GetCustomerByDocumentUseCase getUseCase;
    @Mock private UpdateCustomerUseCase updateUseCase;
    @Mock private InactivateCustomerUseCase inactivateUseCase;
    @Mock private CustomerRestMapper mapper;

    @InjectMocks
    private CustomersApiDelegateImpl delegate;

    @Test
    void shouldCreateCustomerAndReturn201() {
        CreateCustomerRequest request = new CreateCustomerRequest();
        Customer domain = new Customer();
        Customer saved = Customer.builder().id(UUID.randomUUID()).status(CustomerStatus.A).build();
        CustomerResponse response = new CustomerResponse();

        when(mapper.toDomain(request)).thenReturn(domain);
        when(createUseCase.execute(domain)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(response);

        ResponseEntity<CustomerResponse> result = delegate.createCustomer(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
    }

    @Test
    void shouldReturnCustomerWhenFoundByDocument() {
        DocumentType docType = DocumentType.CC;
        String docNumber = "12345";
        Customer domain = new Customer();
        CustomerResponse response = new CustomerResponse();

        when(mapper.toDomain(docType)).thenReturn(IdentificationType.CC);
        when(getUseCase.execute(IdentificationType.CC, docNumber)).thenReturn(Optional.of(domain));
        when(mapper.toResponse(domain)).thenReturn(response);

        ResponseEntity<CustomerResponse> result = delegate.getCustomerByDocument(docType, docNumber);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
    }

    @Test
    void shouldReturn404WhenCustomerNotFoundByDocument() {
        DocumentType docType = DocumentType.CC;
        String docNumber = "99999";

        when(mapper.toDomain(docType)).thenReturn(IdentificationType.CC);
        when(getUseCase.execute(IdentificationType.CC, docNumber)).thenReturn(Optional.empty());

        ResponseEntity<CustomerResponse> result = delegate.getCustomerByDocument(docType, docNumber);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
    }

    @Test
    void shouldUpdateCustomerAndReturn200() {
        UUID id = UUID.randomUUID();
        UpdateCustomerRequest request = new UpdateCustomerRequest();
        Customer domain = new Customer();
        Customer updated = Customer.builder().id(id).build();
        CustomerResponse response = new CustomerResponse();

        when(mapper.toDomain(request)).thenReturn(domain);
        when(updateUseCase.execute(id, domain)).thenReturn(updated);
        when(mapper.toResponse(updated)).thenReturn(response);

        ResponseEntity<CustomerResponse> result = delegate.updateCustomer(id, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
    }

    @Test
    void shouldInactivateCustomerAndReturn204() {
        UUID id = UUID.randomUUID();
        doNothing().when(inactivateUseCase).execute(id);

        ResponseEntity<Void> result = delegate.inactivateCustomer(id);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(inactivateUseCase).execute(id);
    }
}

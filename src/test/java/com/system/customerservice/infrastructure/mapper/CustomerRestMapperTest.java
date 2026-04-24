package com.system.customerservice.infrastructure.mapper;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CreateCustomerRequest;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerResponse;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerValidationResponse;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.DocumentType;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.UpdateCustomerRequest;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CustomerRestMapperTest {

    private final CustomerRestMapper mapper = Mappers.getMapper(CustomerRestMapper.class);

    @Test
    void shouldMapCreateRequestToDomain() {
        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");
        request.setDocumentType(DocumentType.CC);
        request.setDocumentNumber("12345");
        request.setBirthDate(LocalDate.of(1990, 1, 1));

        Customer domain = mapper.toDomain(request);

        assertEquals("John", domain.getFirstName());
        assertEquals("Doe", domain.getLastName());
        assertEquals("john@example.com", domain.getEmail());
        assertEquals(com.system.customerservice.domain.model.IdentificationType.CC, domain.getIdentificationType());
        assertEquals("12345", domain.getIdentificationNumber());
    }

    @Test
    void shouldMapUpdateRequestToDomain() {
        UpdateCustomerRequest request = new UpdateCustomerRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setEmail("jane@example.com");
        request.setDocumentType(DocumentType.CE);
        request.setDocumentNumber("67890");

        Customer domain = mapper.toDomain(request);

        assertEquals("Jane", domain.getFirstName());
        assertEquals("Smith", domain.getLastName());
        assertEquals("jane@example.com", domain.getEmail());
        assertEquals(IdentificationType.CE, domain.getIdentificationType());
    }

    @Test
    void shouldMapDomainToResponse() {
        Customer domain = Customer.builder()
                .id(UUID.randomUUID())
                .firstName("Jane")
                .status(CustomerStatus.A)
                .createdAt(LocalDateTime.now())
                .build();

        CustomerResponse response = mapper.toResponse(domain);

        assertEquals(domain.getId(), response.getId());
        assertEquals(domain.getFirstName(), response.getFirstName());
        assertEquals("A", response.getStatus().getValue());
    }

    @Test
    void shouldMapValidationResultToResponse() {
        UUID id = UUID.randomUUID();
        ValidateCustomerUseCase.ValidationResult result = ValidateCustomerUseCase.ValidationResult.builder()
                .customerId(id)
                .isAdult(true)
                .status(CustomerStatus.A)
                .build();

        CustomerValidationResponse response = mapper.toValidationResponse(result);

        assertEquals(id, response.getCustomerId());
        assertTrue(response.getIsAdult());
    }

    @Test
    void shouldReturnNullWhenMappingNullLocalDateTime() {
        assertNull(mapper.map((LocalDateTime) null));
    }

    @Test
    void shouldReturnNullWhenMappingNullOffsetDateTime() {
        assertNull(mapper.map((OffsetDateTime) null));
    }

    @Test
    void shouldReturnNullWhenDocumentTypeIsNull() {
        assertNull(mapper.toDomain((DocumentType) null));
    }

    @Test
    void shouldReturnNullWhenIdentificationTypeIsNull() {
        assertNull(mapper.toDto((IdentificationType) null));
    }

    @Test
    void shouldReturnNullWhenCustomerStatusDomainIsNull() {
        assertNull(mapper.toDto((CustomerStatus) null));
    }

    @Test
    void shouldReturnNullWhenDtoCustomerStatusIsNull() {
        assertNull(mapper.toDomain(
                (com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerStatus) null));
    }

    @Test
    void shouldConvertDtoCustomerStatusToDomain() {
        com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerStatus dtoStatus =
                com.system.customerservice.infrastructure.adapter.in.rest.dto.CustomerStatus.fromValue("A");
        CustomerStatus result = mapper.toDomain(dtoStatus);
        assertEquals(CustomerStatus.A, result);
    }

    @Test
    void shouldConvertLocalDateTimeToOffsetDateTime() {
        OffsetDateTime result = mapper.map(LocalDateTime.now());
        assertNotNull(result);
    }
}

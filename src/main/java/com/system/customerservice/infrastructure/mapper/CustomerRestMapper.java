package com.system.customerservice.infrastructure.mapper;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CustomerRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "identificationType", source = "documentType")
    @Mapping(target = "identificationNumber", source = "documentNumber")
    Customer toDomain(CreateCustomerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "identificationType", source = "documentType")
    @Mapping(target = "identificationNumber", source = "documentNumber")
    Customer toDomain(UpdateCustomerRequest request);

    @Mapping(target = "documentType", source = "identificationType")
    @Mapping(target = "documentNumber", source = "identificationNumber")
    CustomerResponse toResponse(Customer domain);

    List<CustomerResponse> toResponseList(List<Customer> domains);

    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "isAdult", source = "adult")
    CustomerValidationResponse toValidationResponse(ValidateCustomerUseCase.ValidationResult result);

    // Date conversion
    default java.time.OffsetDateTime map(java.time.LocalDateTime value) {
        if (value == null) return null;
        return value.atOffset(java.time.ZoneOffset.UTC);
    }

    default java.time.LocalDateTime map(java.time.OffsetDateTime value) {
        if (value == null) return null;
        return value.toLocalDateTime();
    }

    // Enums
    default com.system.customerservice.domain.model.IdentificationType toDomain(DocumentType type) {
        if (type == null) return null;
        return com.system.customerservice.domain.model.IdentificationType.valueOf(type.getValue());
    }

    default DocumentType toDto(com.system.customerservice.domain.model.IdentificationType type) {
        if (type == null) return null;
        return DocumentType.fromValue(type.name());
    }

    default com.system.customerservice.domain.model.CustomerStatus toDomain(CustomerStatus status) {
        if (status == null) return null;
        return com.system.customerservice.domain.model.CustomerStatus.valueOf(status.getValue());
    }

    default CustomerStatus toDto(com.system.customerservice.domain.model.CustomerStatus status) {
        if (status == null) return null;
        return CustomerStatus.fromValue(status.name());
    }
}

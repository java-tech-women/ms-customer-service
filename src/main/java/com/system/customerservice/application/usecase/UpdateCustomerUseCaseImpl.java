package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.exception.EntityNotFoundException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.in.UpdateCustomerUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import com.system.customerservice.domain.validation.CustomerValidationChain;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateCustomerUseCaseImpl implements UpdateCustomerUseCase {
    private final CustomerRepositoryPort repositoryPort;
    private final CustomerValidationChain validationChain;

    @Override
    @Transactional
    public Customer execute(UUID id, Customer updateData) {
        Customer existing = repositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        // Note: identificationType and identificationNumber are IMMUTABLE as per D-CS-002
        // We only allow updating names, email, and birthDate.

        // 1. Business Validation (Chain)
        validationChain.buildUpdateChain().validate(updateData);

        // 2. Email Uniqueness (if changed)
        if (repositoryPort.existsByEmailAndIdNot(updateData.getEmail(), id)) {
            throw new BusinessRuleViolationException("Email is already registered", 409);
        }

        existing.setFirstName(updateData.getFirstName());
        existing.setLastName(updateData.getLastName());
        existing.setEmail(updateData.getEmail());
        existing.setBirthDate(updateData.getBirthDate());

        return repositoryPort.save(existing);
    }
}

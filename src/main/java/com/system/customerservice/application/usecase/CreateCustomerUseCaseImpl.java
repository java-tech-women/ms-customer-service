package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.in.CreateCustomerUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import com.system.customerservice.domain.validation.CustomerValidationChain;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCustomerUseCaseImpl implements CreateCustomerUseCase {
    private final CustomerRepositoryPort repositoryPort;
    private final CustomerValidationChain validationChain;

    @Override
    @Transactional
    public Customer execute(Customer customer) {
        // 1. Business Validation (Chain)
        validationChain.buildCreateChain().validate(customer);

        // 2. Email Uniqueness
        if (repositoryPort.findByEmail(customer.getEmail()).isPresent()) {
            throw new BusinessRuleViolationException("Email is already registered", 409);
        }

        // 3. Identification Uniqueness
        if (repositoryPort.findByIdentification(customer.getIdentificationType(), customer.getIdentificationNumber()).isPresent()) {
            throw new BusinessRuleViolationException("Identification is already registered", 409);
        }

        // 4. Initial State
        customer.setStatus(CustomerStatus.A);

        return repositoryPort.save(customer);
    }
}

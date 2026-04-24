package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.EntityNotFoundException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.in.InactivateCustomerUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import com.system.customerservice.domain.validation.CustomerValidationChain;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InactivateCustomerUseCaseImpl implements InactivateCustomerUseCase {
    private final CustomerRepositoryPort repositoryPort;
    private final CustomerValidationChain validationChain;

    @Override
    @Transactional
    public void execute(UUID id) {
        Customer existing = repositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        // 1. Business Validation (Chain: Already Inactive? Has Products?)
        validationChain.buildInactivateChain().validate(existing);

        // 2. Logic: A -> I
        existing.setStatus(CustomerStatus.I);
        repositoryPort.save(existing);
    }
}

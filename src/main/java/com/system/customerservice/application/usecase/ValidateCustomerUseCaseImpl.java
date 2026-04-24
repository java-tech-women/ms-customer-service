package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.EntityNotFoundException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ValidateCustomerUseCaseImpl implements ValidateCustomerUseCase {
    private final CustomerRepositoryPort repositoryPort;

    @Override
    public ValidationResult execute(UUID id) {
        Customer customer = repositoryPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        boolean isAdult = customer.getBirthDate() != null && 
                Period.between(customer.getBirthDate(), LocalDate.now()).getYears() >= 18;

        return ValidationResult.builder()
                .customerId(customer.getId())
                .isAdult(isAdult)
                .status(customer.getStatus())
                .build();
    }
}

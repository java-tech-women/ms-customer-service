package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.domain.port.in.GetCustomerByDocumentUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetCustomerByDocumentUseCaseImpl implements GetCustomerByDocumentUseCase {
    private final CustomerRepositoryPort repositoryPort;

    @Override
    public Optional<Customer> execute(IdentificationType type, String number) {
        return repositoryPort.findByIdentification(type, number);
    }
}

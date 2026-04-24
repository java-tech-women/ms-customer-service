package com.system.customerservice.infrastructure.adapter.out.persistence;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import com.system.customerservice.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.system.customerservice.infrastructure.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomerJpaAdapter implements CustomerRepositoryPort {
    private final CustomerJpaRepository repository;
    private final CustomerMapper mapper;

    @Override
    public Customer save(Customer customer) {
        return mapper.toDomain(repository.save(mapper.toEntity(customer)));
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Customer> findByIdentification(IdentificationType type, String number) {
        return repository.findByIdentificationTypeAndIdentificationNumber(type, number).map(mapper::toDomain);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, UUID id) {
        return repository.existsByEmailAndIdNot(email, id);
    }
}

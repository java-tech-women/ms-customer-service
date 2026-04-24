package com.system.customerservice.domain.port.out;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {
    Customer save(Customer customer);
    Optional<Customer> findById(UUID id);
    Optional<Customer> findByIdentification(IdentificationType type, String number);
    Optional<Customer> findByEmail(String email);
    boolean existsByEmailAndIdNot(String email, UUID id);
}

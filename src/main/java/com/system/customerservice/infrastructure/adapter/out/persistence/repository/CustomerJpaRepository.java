package com.system.customerservice.infrastructure.adapter.out.persistence.repository;

import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, UUID> {
    Optional<CustomerEntity> findByIdentificationTypeAndIdentificationNumber(IdentificationType type, String number);
    Optional<CustomerEntity> findByEmail(String email);
    boolean existsByEmailAndIdNot(String email, UUID id);
}

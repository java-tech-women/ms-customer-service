package com.system.customerservice.infrastructure.adapter.out.persistence;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import com.system.customerservice.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.system.customerservice.infrastructure.mapper.CustomerMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerJpaAdapterTest {

    @Mock private CustomerJpaRepository repository;
    @Mock private CustomerMapper mapper;

    @InjectMocks
    private CustomerJpaAdapter adapter;

    @Test
    void shouldSaveCustomer() {
        Customer domain = new Customer();
        CustomerEntity entity = new CustomerEntity();
        CustomerEntity saved = new CustomerEntity();
        Customer result = new Customer();

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDomain(saved)).thenReturn(result);

        assertSame(result, adapter.save(domain));
    }

    @Test
    void shouldFindByIdWhenPresent() {
        UUID id = UUID.randomUUID();
        CustomerEntity entity = new CustomerEntity();
        Customer domain = new Customer();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Customer> result = adapter.findById(id);

        assertTrue(result.isPresent());
        assertSame(domain, result.get());
    }

    @Test
    void shouldReturnEmptyWhenFindByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(id).isEmpty());
    }

    @Test
    void shouldFindByIdentificationWhenPresent() {
        CustomerEntity entity = new CustomerEntity();
        Customer domain = new Customer();

        when(repository.findByIdentificationTypeAndIdentificationNumber(IdentificationType.CC, "123"))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Customer> result = adapter.findByIdentification(IdentificationType.CC, "123");

        assertTrue(result.isPresent());
        assertSame(domain, result.get());
    }

    @Test
    void shouldReturnEmptyWhenIdentificationNotFound() {
        when(repository.findByIdentificationTypeAndIdentificationNumber(IdentificationType.CC, "999"))
                .thenReturn(Optional.empty());

        assertTrue(adapter.findByIdentification(IdentificationType.CC, "999").isEmpty());
    }

    @Test
    void shouldFindByEmailWhenPresent() {
        CustomerEntity entity = new CustomerEntity();
        Customer domain = new Customer();

        when(repository.findByEmail("test@test.com")).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Customer> result = adapter.findByEmail("test@test.com");

        assertTrue(result.isPresent());
        assertSame(domain, result.get());
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        when(repository.findByEmail("none@test.com")).thenReturn(Optional.empty());

        assertTrue(adapter.findByEmail("none@test.com").isEmpty());
    }

    @Test
    void shouldReturnTrueForExistsByEmailAndIdNot() {
        UUID id = UUID.randomUUID();
        when(repository.existsByEmailAndIdNot("existing@test.com", id)).thenReturn(true);

        assertTrue(adapter.existsByEmailAndIdNot("existing@test.com", id));
    }

    @Test
    void shouldReturnFalseForExistsByEmailAndIdNot() {
        UUID id = UUID.randomUUID();
        when(repository.existsByEmailAndIdNot("free@test.com", id)).thenReturn(false);

        assertFalse(adapter.existsByEmailAndIdNot("free@test.com", id));
    }
}

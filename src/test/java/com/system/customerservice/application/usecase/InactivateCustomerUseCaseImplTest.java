package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import com.system.customerservice.domain.validation.BusinessRule;
import com.system.customerservice.domain.validation.CustomerValidationChain;
import org.junit.jupiter.api.BeforeEach;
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
class InactivateCustomerUseCaseImplTest {

    @Mock
    private CustomerRepositoryPort repositoryPort;

    @Mock
    private CustomerValidationChain validationChain;

    @Mock
    private BusinessRule mockRule;

    @InjectMocks
    private InactivateCustomerUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        lenient().when(validationChain.buildInactivateChain()).thenReturn(mockRule);
    }

    @Test
    void shouldInactivateCustomerSuccessfully() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder().id(id).status(CustomerStatus.A).build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(customer));

        useCase.execute(id);

        assertEquals(CustomerStatus.I, customer.getStatus());
        verify(mockRule).validate(customer);
        verify(repositoryPort).save(customer);
    }

    @Test
    void shouldThrowExceptionWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> useCase.execute(id));
    }
}

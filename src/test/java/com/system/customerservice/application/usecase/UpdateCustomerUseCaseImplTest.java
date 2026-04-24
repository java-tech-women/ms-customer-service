package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateCustomerUseCaseImplTest {

    @Mock
    private CustomerRepositoryPort repositoryPort;

    @Mock
    private CustomerValidationChain validationChain;

    @Mock
    private BusinessRule mockRule;

    @InjectMocks
    private UpdateCustomerUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        lenient().when(validationChain.buildUpdateChain()).thenReturn(mockRule);
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {
        UUID id = UUID.randomUUID();
        Customer existing = Customer.builder().id(id).email("old@example.com").build();
        Customer updateData = Customer.builder().firstName("New").lastName("Name").email("new@example.com").build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(existing));
        when(repositoryPort.existsByEmailAndIdNot("new@example.com", id)).thenReturn(false);
        when(repositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = useCase.execute(id, updateData);

        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("new@example.com", result.getEmail());
        verify(mockRule).validate(updateData);
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        UUID id = UUID.randomUUID();
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(id, new Customer()));
        assertEquals(404, exception.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyInUse() {
        UUID id = UUID.randomUUID();
        Customer existing = Customer.builder().id(id).build();
        Customer updateData = Customer.builder().email("taken@example.com").build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(existing));
        when(repositoryPort.existsByEmailAndIdNot("taken@example.com", id)).thenReturn(true);

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(id, updateData));
        assertEquals(409, exception.getStatus());
    }
}

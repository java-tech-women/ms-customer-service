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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCustomerUseCaseImplTest {

    @Mock
    private CustomerRepositoryPort repositoryPort;

    @Mock
    private CustomerValidationChain validationChain;

    @Mock
    private BusinessRule mockRule;

    @InjectMocks
    private CreateCustomerUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        // Setup validation chain mock to return a mock rule
        when(validationChain.buildCreateChain()).thenReturn(mockRule);
    }

    @Test
    void shouldCreateCustomerSuccessfully() {
        Customer customer = Customer.builder()
                .email("new@example.com")
                .identificationType(com.system.customerservice.domain.model.IdentificationType.CC)
                .identificationNumber("12345")
                .build();

        when(repositoryPort.findByEmail(anyString())).thenReturn(Optional.empty());
        when(repositoryPort.findByIdentification(any(), anyString())).thenReturn(Optional.empty());
        when(repositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = useCase.execute(customer);

        assertNotNull(result);
        assertEquals(CustomerStatus.A, result.getStatus());
        verify(mockRule).validate(customer);
        verify(repositoryPort).save(customer);
    }

    @Test
    void shouldThrowExceptionWhenEmailExists() {
        Customer customer = Customer.builder().email("exists@example.com").build();
        when(repositoryPort.findByEmail(anyString())).thenReturn(Optional.of(customer));

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(customer));
        assertEquals("Email is already registered", exception.getMessage());
        assertEquals(409, exception.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenIdentificationExists() {
        Customer customer = Customer.builder()
                .email("new@example.com")
                .identificationType(com.system.customerservice.domain.model.IdentificationType.CC)
                .identificationNumber("12345")
                .build();
        
        when(repositoryPort.findByEmail(anyString())).thenReturn(Optional.empty());
        when(repositoryPort.findByIdentification(any(), anyString())).thenReturn(Optional.of(customer));

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(customer));
        assertEquals("Identification is already registered", exception.getMessage());
    }
}

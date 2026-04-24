package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.exception.EntityNotFoundException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.in.ValidateCustomerUseCase;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidateCustomerUseCaseImplTest {

    @Mock
    private CustomerRepositoryPort repositoryPort;

    @InjectMocks
    private ValidateCustomerUseCaseImpl useCase;

    @Test
    void shouldReturnValidationResultForAdult() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(id)
                .status(CustomerStatus.A)
                .birthDate(LocalDate.now().minusYears(20))
                .build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(customer));

        ValidateCustomerUseCase.ValidationResult result = useCase.execute(id);

        assertTrue(result.isAdult());
        assertEquals(CustomerStatus.A, result.getStatus());
    }

    @Test
    void shouldReturnValidationResultForMinor() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(id)
                .status(CustomerStatus.A)
                .birthDate(LocalDate.now().minusYears(15))
                .build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(customer));

        ValidateCustomerUseCase.ValidationResult result = useCase.execute(id);

        assertFalse(result.isAdult());
    }

    @Test
    void shouldReturnNotAdultWhenBirthDateIsNull() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(id)
                .status(CustomerStatus.A)
                .birthDate(null)
                .build();

        when(repositoryPort.findById(id)).thenReturn(Optional.of(customer));

        ValidateCustomerUseCase.ValidationResult result = useCase.execute(id);

        assertFalse(result.isAdult());
    }

    @Test
    void shouldThrowEntityNotFoundExceptionWhenCustomerDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.execute(id));
    }
}

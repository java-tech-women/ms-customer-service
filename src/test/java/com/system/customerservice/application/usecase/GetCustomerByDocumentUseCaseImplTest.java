package com.system.customerservice.application.usecase;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;
import com.system.customerservice.domain.port.out.CustomerRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetCustomerByDocumentUseCaseImplTest {

    @Mock
    private CustomerRepositoryPort repositoryPort;

    @InjectMocks
    private GetCustomerByDocumentUseCaseImpl useCase;

    @Test
    void shouldReturnCustomerWhenFound() {
        Customer customer = Customer.builder().email("test@test.com").build();
        when(repositoryPort.findByIdentification(IdentificationType.CC, "12345"))
                .thenReturn(Optional.of(customer));

        Optional<Customer> result = useCase.execute(IdentificationType.CC, "12345");

        assertTrue(result.isPresent());
        assertEquals(customer, result.get());
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        when(repositoryPort.findByIdentification(IdentificationType.CC, "99999"))
                .thenReturn(Optional.empty());

        Optional<Customer> result = useCase.execute(IdentificationType.CC, "99999");

        assertTrue(result.isEmpty());
    }
}

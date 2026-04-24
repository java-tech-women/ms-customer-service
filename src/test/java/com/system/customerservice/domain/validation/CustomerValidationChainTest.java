package com.system.customerservice.domain.validation;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.port.out.ProductServicePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerValidationChainTest {

    @Mock private ProductServicePort productServicePort;

    private CustomerValidationChain chain;

    @BeforeEach
    void setUp() {
        chain = new CustomerValidationChain(productServicePort);
    }

    @Test
    void buildCreateChainShouldPassForValidCustomer() {
        Customer customer = Customer.builder()
                .birthDate(LocalDate.now().minusYears(20))
                .email("valid@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        assertDoesNotThrow(() -> chain.buildCreateChain().validate(customer));
    }

    @Test
    void buildCreateChainShouldFailForCustomerWithoutBirthDate() {
        Customer customer = Customer.builder().build();

        assertThrows(DomainException.class, () -> chain.buildCreateChain().validate(customer));
    }

    @Test
    void buildUpdateChainShouldPassForValidCustomer() {
        Customer customer = Customer.builder()
                .birthDate(LocalDate.now().minusYears(20))
                .email("valid@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        assertDoesNotThrow(() -> chain.buildUpdateChain().validate(customer));
    }

    @Test
    void buildUpdateChainShouldFailForInvalidEmail() {
        Customer customer = Customer.builder()
                .birthDate(LocalDate.now().minusYears(20))
                .email("not-an-email")
                .build();

        assertThrows(DomainException.class, () -> chain.buildUpdateChain().validate(customer));
    }

    @Test
    void buildInactivateChainShouldPassWhenActiveAndNoProducts() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(id)
                .status(CustomerStatus.A)
                .build();

        when(productServicePort.hasActiveProducts(id)).thenReturn(false);

        assertDoesNotThrow(() -> chain.buildInactivateChain().validate(customer));
    }

    @Test
    void buildInactivateChainShouldFailWhenAlreadyInactive() {
        Customer customer = Customer.builder()
                .status(CustomerStatus.I)
                .build();

        assertThrows(DomainException.class, () -> chain.buildInactivateChain().validate(customer));
    }

    @Test
    void buildInactivateChainShouldFailWhenCustomerHasActiveProducts() {
        UUID id = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(id)
                .status(CustomerStatus.A)
                .build();

        when(productServicePort.hasActiveProducts(id)).thenReturn(true);

        assertThrows(DomainException.class, () -> chain.buildInactivateChain().validate(customer));
    }
}

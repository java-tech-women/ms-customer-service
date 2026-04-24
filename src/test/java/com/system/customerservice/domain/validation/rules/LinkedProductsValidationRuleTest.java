package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.out.ProductServicePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class LinkedProductsValidationRuleTest {

    private ProductServicePort productServicePort;
    private LinkedProductsValidationRule rule;

    @BeforeEach
    void setUp() {
        productServicePort = Mockito.mock(ProductServicePort.class);
        rule = new LinkedProductsValidationRule(productServicePort);
    }

    @Test
    void shouldPassWhenNoActiveProductsExist() {
        when(productServicePort.hasActiveProducts(any(UUID.class))).thenReturn(false);
        Customer customer = Customer.builder().id(UUID.randomUUID()).build();

        assertDoesNotThrow(() -> rule.validate(customer));
    }

    @Test
    void shouldThrowExceptionWhenActiveProductsExist() {
        when(productServicePort.hasActiveProducts(any(UUID.class))).thenReturn(true);
        Customer customer = Customer.builder().id(UUID.randomUUID()).build();

        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertTrue(exception.getMessage().contains("cannot be inactivated because it has active products"));
        assertEquals(422, exception.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCustomerIdIsMissing() {
        Customer customer = Customer.builder().build();

        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Customer ID is required for product linkage check", exception.getMessage());
    }
}

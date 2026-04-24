package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NameLengthValidationRuleTest {

    private NameLengthValidationRule rule;

    @BeforeEach
    void setUp() {
        rule = new NameLengthValidationRule();
    }

    @Test
    void shouldPassWhenNamesAreValid() {
        Customer customer = Customer.builder()
                .firstName("John")
                .lastName("Doe")
                .build();
        assertDoesNotThrow(() -> rule.validate(customer));
    }

    @Test
    void shouldThrowExceptionWhenFirstNameIsShort() {
        Customer customer = Customer.builder()
                .firstName("J")
                .lastName("Doe")
                .build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertTrue(exception.getMessage().contains("must be at least 2 characters"));
    }

    @Test
    void shouldThrowExceptionWhenFirstNameIsNull() {
        Customer customer = Customer.builder()
                .firstName(null)
                .lastName("Doe")
                .build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertTrue(exception.getMessage().contains("must be at least 2 characters"));
    }

    @Test
    void shouldThrowExceptionWhenLastNameIsNull() {
        Customer customer = Customer.builder()
                .firstName("John")
                .lastName(null)
                .build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertTrue(exception.getMessage().contains("must be at least 2 characters"));
    }

    @Test
    void shouldThrowExceptionWhenLastNameIsShort() {
        Customer customer = Customer.builder()
                .firstName("John")
                .lastName("D")
                .build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertTrue(exception.getMessage().contains("must be at least 2 characters"));
    }
}

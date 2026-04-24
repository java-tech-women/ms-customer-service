package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EmailFormatValidationRuleTest {

    private EmailFormatValidationRule rule;

    @BeforeEach
    void setUp() {
        rule = new EmailFormatValidationRule();
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@example.com", "first.last@domain.co.uk", "user+label@gmail.com"})
    void shouldPassWhenEmailIsValid(String email) {
        Customer customer = Customer.builder().email(email).build();
        assertDoesNotThrow(() -> rule.validate(customer));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid-email", "@no-user.com", "user@.com", "user@domain"})
    void shouldThrowExceptionWhenEmailIsInvalid(String email) {
        Customer customer = Customer.builder().email(email).build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Invalid email format", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenEmailIsNull() {
        Customer customer = Customer.builder().build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Email is required", exception.getMessage());
    }
}

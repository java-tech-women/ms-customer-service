package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AgeValidationRuleTest {

    private AgeValidationRule rule;

    @BeforeEach
    void setUp() {
        rule = new AgeValidationRule();
    }

    @Test
    void shouldPassWhenCustomerIsAdult() {
        Customer customer = Customer.builder()
                .birthDate(LocalDate.now().minusYears(18))
                .build();

        assertDoesNotThrow(() -> rule.validate(customer));
    }

    @Test
    void shouldThrowExceptionWhenCustomerIsMinor() {
        Customer customer = Customer.builder()
                .birthDate(LocalDate.now().minusYears(17))
                .build();

        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Customer must be at least 18 years old", exception.getMessage());
        assertEquals(422, exception.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenBirthDateIsNull() {
        Customer customer = Customer.builder().build();

        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Birth date is required", exception.getMessage());
    }
}

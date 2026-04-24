package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ActiveStatusValidationRuleTest {

    private ActiveStatusValidationRule rule;

    @BeforeEach
    void setUp() {
        rule = new ActiveStatusValidationRule();
    }

    @Test
    void shouldPassWhenStatusIsActive() {
        Customer customer = Customer.builder().status(CustomerStatus.A).build();
        assertDoesNotThrow(() -> rule.validate(customer));
    }

    @Test
    void shouldThrowExceptionWhenStatusIsInactive() {
        Customer customer = Customer.builder().status(CustomerStatus.I).build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Customer is already inactive", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenStatusIsNull() {
        Customer customer = Customer.builder().build();
        DomainException exception = assertThrows(DomainException.class, () -> rule.validate(customer));
        assertEquals("Customer status is missing", exception.getMessage());
    }
}

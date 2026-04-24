package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.validation.AbstractBusinessRule;

import java.time.LocalDate;
import java.time.Period;

public class AgeValidationRule extends AbstractBusinessRule {
    @Override
    public void validate(Customer customer) {
        if (customer.getBirthDate() == null) {
            throw new BusinessRuleViolationException("Birth date is required");
        }
        if (customer.getBirthDate().isAfter(LocalDate.now().minusYears(18))) {
            throw new BusinessRuleViolationException("Customer must be at least 18 years old");
        }
        next(customer);
    }
}

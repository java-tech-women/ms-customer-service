package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.validation.AbstractBusinessRule;

public class NameLengthValidationRule extends AbstractBusinessRule {
    @Override
    public void validate(Customer customer) {
        if (customer.getFirstName() == null || customer.getFirstName().trim().length() < 2 ||
            customer.getLastName() == null || customer.getLastName().trim().length() < 2) {
            throw new BusinessRuleViolationException("firstName/lastName must be at least 2 characters");
        }
        next(customer);
    }
}

package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.CustomerStatus;
import com.system.customerservice.domain.validation.AbstractBusinessRule;

public class ActiveStatusValidationRule extends AbstractBusinessRule {
    @Override
    public void validate(Customer customer) {
        if (customer.getStatus() == null) {
            throw new BusinessRuleViolationException("Customer status is missing");
        }
        if (customer.getStatus() == CustomerStatus.I) {
            throw new BusinessRuleViolationException("Customer is already inactive");
        }
        next(customer);
    }
}

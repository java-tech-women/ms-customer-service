package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.validation.AbstractBusinessRule;

import java.util.regex.Pattern;

public class EmailFormatValidationRule extends AbstractBusinessRule {
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_REGEX);

    @Override
    public void validate(Customer customer) {
        if (customer.getEmail() == null) {
            throw new BusinessRuleViolationException("Email is required");
        }
        if (!PATTERN.matcher(customer.getEmail()).matches()) {
            throw new BusinessRuleViolationException("Invalid email format");
        }
        next(customer);
    }
}

package com.system.customerservice.domain.validation.rules;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.port.out.ProductServicePort;
import com.system.customerservice.domain.validation.AbstractBusinessRule;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LinkedProductsValidationRule extends AbstractBusinessRule {
    private final ProductServicePort productServicePort;

    @Override
    public void validate(Customer customer) {
        if (customer.getId() == null) {
            throw new BusinessRuleViolationException("Customer ID is required for product linkage check");
        }
        if (productServicePort.hasActiveProducts(customer.getId())) {
            throw new BusinessRuleViolationException("Customer cannot be inactivated because it has active products");
        }
        next(customer);
    }
}

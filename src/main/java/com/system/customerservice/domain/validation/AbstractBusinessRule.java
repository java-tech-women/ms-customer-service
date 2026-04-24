package com.system.customerservice.domain.validation;

import com.system.customerservice.domain.model.Customer;

public abstract class AbstractBusinessRule implements BusinessRule {
    protected BusinessRule next;

    @Override
    public void setNext(BusinessRule next) {
        this.next = next;
    }

    protected void next(Customer customer) {
        if (next != null) {
            next.validate(customer);
        }
    }
}

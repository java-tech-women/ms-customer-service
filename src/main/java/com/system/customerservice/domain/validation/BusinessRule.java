package com.system.customerservice.domain.validation;

import com.system.customerservice.domain.model.Customer;

public interface BusinessRule {
    void setNext(BusinessRule next);
    void validate(Customer customer);
}

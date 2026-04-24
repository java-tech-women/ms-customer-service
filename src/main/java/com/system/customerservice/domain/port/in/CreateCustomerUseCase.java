package com.system.customerservice.domain.port.in;

import com.system.customerservice.domain.model.Customer;

public interface CreateCustomerUseCase {
    Customer execute(Customer customer);
}

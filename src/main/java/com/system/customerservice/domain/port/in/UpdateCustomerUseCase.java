package com.system.customerservice.domain.port.in;

import com.system.customerservice.domain.model.Customer;

import java.util.UUID;

public interface UpdateCustomerUseCase {
    Customer execute(UUID id, Customer customer);
}

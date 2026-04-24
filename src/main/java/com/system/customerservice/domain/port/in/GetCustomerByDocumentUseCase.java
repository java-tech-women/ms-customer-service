package com.system.customerservice.domain.port.in;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.domain.model.IdentificationType;

import java.util.Optional;

public interface GetCustomerByDocumentUseCase {
    Optional<Customer> execute(IdentificationType type, String number);
}

package com.system.customerservice.domain.port.in;

import java.util.UUID;

public interface InactivateCustomerUseCase {
    void execute(UUID id);
}

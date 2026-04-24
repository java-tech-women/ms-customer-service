package com.system.customerservice.domain.port.out;

import java.util.UUID;

public interface ProductServicePort {
    boolean hasActiveProducts(UUID customerId);
}

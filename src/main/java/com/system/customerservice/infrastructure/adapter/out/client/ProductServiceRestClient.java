package com.system.customerservice.infrastructure.adapter.out.client;

import com.system.customerservice.domain.port.out.ProductServicePort;
import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class ProductServiceRestClient implements ProductServicePort {

    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackHasActiveProducts")
    public boolean hasActiveProducts(UUID customerId) {
        log.info("Checking active products for customer {} (STUB)", customerId);
        // STUB logic: returns false for now. 
        // In real implementation, this would call ms-product-service via RestTemplate/WebClient
        return false;
    }

    public boolean fallbackHasActiveProducts(UUID customerId, Throwable t) {
        log.error("Circuit Breaker triggered for product service check: {}", t.getMessage());
        // ADR-CS-007: Si el circuito está abierto, fallamos (política conservadora).
        throw new BusinessRuleViolationException(
                "Cannot verify products at this time. Please try again later.", 503);
    }
}

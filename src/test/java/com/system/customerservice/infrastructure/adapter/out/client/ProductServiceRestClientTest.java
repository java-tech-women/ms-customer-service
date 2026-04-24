package com.system.customerservice.infrastructure.adapter.out.client;

import com.system.customerservice.domain.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceRestClientTest {

    private final ProductServiceRestClient client = new ProductServiceRestClient();

    @Test
    void shouldReturnFalseForHasActiveProducts() {
        assertFalse(client.hasActiveProducts(UUID.randomUUID()));
    }

    @Test
    void shouldThrowBusinessRuleViolationOnFallback() {
        UUID id = UUID.randomUUID();
        RuntimeException cause = new RuntimeException("Service unavailable");

        BusinessRuleViolationException ex = assertThrows(
                BusinessRuleViolationException.class,
                () -> client.fallbackHasActiveProducts(id, cause)
        );

        assertEquals(503, ex.getStatus());
        assertTrue(ex.getMessage().contains("Cannot verify products"));
    }
}

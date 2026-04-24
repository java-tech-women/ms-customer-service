package com.system.customerservice.infrastructure.config;

import com.system.customerservice.domain.exception.DomainException;
import com.system.customerservice.infrastructure.adapter.in.rest.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleDomainException() {
        DomainException ex = new DomainException("Business error", 422);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/customers");
        
        ResponseEntity<ErrorResponse> response = handler.handleDomainException(ex, request);

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Business error", response.getBody().getMessage());
        assertEquals("/api/v1/customers", response.getBody().getPath());
    }

    @Test
    void shouldHandleBadRequest() {
        MissingServletRequestParameterException ex =
                new MissingServletRequestParameterException("identificationType", "String");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/customers");

        ResponseEntity<ErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("/api/v1/customers", response.getBody().getPath());
    }

    @Test
    void shouldHandleGenericException() {
        Exception ex = new Exception("Unexpected error");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/customers");

        ResponseEntity<ErrorResponse> response = handler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Unexpected"));
        assertEquals("/api/v1/customers", response.getBody().getPath());
    }
}

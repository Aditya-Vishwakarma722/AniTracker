package com.codersHub.AniTracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleDuplicateResourceExceptionReturnsConflict() {
        DuplicateResourceException exception =
                new DuplicateResourceException("Email is already registered");

        ResponseEntity<ErrorResponse> response =
                handler.handleDuplicateResourceException(exception);

        assertEquals(409, response.getStatusCode().value());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Email is already registered", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
    }
}

package com.codersHub.AniTracker.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("test-only-jwt-secret-key-for-unit-tests-123456", 60_000);

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken("user-1", "test@example.com");

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("user-1", jwtService.extractUserId(token));
    }

    @Test
    void invalidTokenIsRejected() {
        assertFalse(jwtService.isTokenValid("not-a-valid-token"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expiredJwtService =
                new JwtService("test-only-jwt-secret-key-for-unit-tests-123456", -1_000);
        String token = expiredJwtService.generateToken("user-1", "test@example.com");

        assertFalse(jwtService.isTokenValid(token));
    }
}

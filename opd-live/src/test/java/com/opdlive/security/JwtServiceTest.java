package com.opdlive.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import io.jsonwebtoken.JwtException;

// Simple unit test: no Spring context and no MySQL needed
class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("test-secret-key-for-unit-test-at-least-32-chars", 60000);

    private final UserDetails user =
            User.withUsername("admin@opdlive.com").password("x").roles("ADMIN").build();

    @Test
    void tokenContainsEmailAndIsValid() {
        String token = jwtService.generateToken(user);

        assertEquals("admin@opdlive.com", jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken(user) + "x";

        assertThrows(JwtException.class, () -> jwtService.extractEmail(token));
    }
}

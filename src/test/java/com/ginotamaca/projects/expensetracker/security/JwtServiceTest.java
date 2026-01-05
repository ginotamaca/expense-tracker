package com.ginotamaca.projects.expensetracker.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        String secret = "test-secret-key-that-is-at-least-32-characters-long";
        jwtService = new JwtService(secret, 86400000L);
    }

    @Test
    void generateToken_shouldCreateValidToken() {
        String userId = "user-123";
        String username = "testuser";

        String token = jwtService.generateToken(userId, username);

        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void validateAndParse_withValidToken_shouldReturnClaims() {
        String userId = "user-123";
        String username = "testuser";
        String token = jwtService.generateToken(userId, username);

        Optional<Claims> claims = jwtService.validateAndParse(token);

        assertThat(claims).isPresent();
        assertThat(jwtService.extractUserId(claims.get())).isEqualTo(userId);
        assertThat(jwtService.extractUsername(claims.get())).isEqualTo(username);
    }

    @Test
    void validateAndParse_withInvalidToken_shouldReturnEmpty() {
        Optional<Claims> claims = jwtService.validateAndParse("invalid.token.here");

        assertThat(claims).isEmpty();
    }
}

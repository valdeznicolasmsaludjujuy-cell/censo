package com.censoms.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "clave-de-prueba-con-mas-de-32-bytes!!";

    private final JwtService service = new JwtService(SECRET, 3_600_000L, 604_800_000L);
    private final UserDetails user = new User("user@test.com", "pwd", List.of());

    @Test
    void accessAndRefreshTokensAreDistinguishable() {
        String access = service.generateAccessToken(user);
        String refresh = service.generateRefreshToken(user);

        assertEquals(JwtService.TYPE_ACCESS, service.extractTokenType(access));
        assertEquals(JwtService.TYPE_REFRESH, service.extractTokenType(refresh));
        assertTrue(service.isAccessTokenValid(access, user));
        assertFalse(service.isAccessTokenValid(refresh, user));
        assertTrue(service.isRefreshTokenValid(refresh, user));
        assertFalse(service.isRefreshTokenValid(access, user));
        assertEquals("user@test.com", service.extractUsername(refresh));
    }

    @Test
    void expiredTokensAreRejected() {
        JwtService expiredService = new JwtService(SECRET, -1000L, -1000L);
        String access = expiredService.generateAccessToken(user);
        String refresh = expiredService.generateRefreshToken(user);

        assertFalse(service.isAccessTokenValid(access, user));
        assertFalse(service.isRefreshTokenValid(refresh, user));
    }
}

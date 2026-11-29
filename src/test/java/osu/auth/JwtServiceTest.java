package osu.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import osu.auth.repository.JwtBlacklistRepository;
import osu.auth.service.JwtService;
import osu.user.model.User;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class JwtServiceTest {
    private JwtService service;

    @BeforeEach
    void setUp() {
        service = new JwtService(mock(JwtBlacklistRepository.class));
        ReflectionTestUtils.setField(service, "secretKey", "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        ReflectionTestUtils.setField(service, "jwtExpiration", 3600000L);
        ReflectionTestUtils.setField(service, "refreshExpirationTime", 86400000L);
    }

    @Test
    void accessAndRefreshTokensHaveDistinctTypes() {
        User user = new User();
        user.setEmail("user@example.com");

        String access = service.generateToken(user);
        String refresh = service.generateRefreshToken(user);

        assertEquals("access", service.extractTokenType(access));
        assertEquals("refresh", service.extractTokenType(refresh));
        assertTrue(service.isRefreshToken(refresh));
        assertFalse(service.isRefreshToken(access));
        assertEquals("user@example.com", service.extractUsername(access));
    }

    @Test
    void rejectsMalformedToken() {
        assertFalse(service.isRefreshToken("not-a-jwt"));
        assertTrue(service.isRefreshTokenExpired("not-a-jwt"));
    }

    @Test
    void validTokenPassesIdentityAndExpirationCheck() {
        User user = new User();
        user.setEmail("user@example.com");
        String token = service.generateToken(user);

        assertTrue(service.isTokenValid(token, user));
    }
}

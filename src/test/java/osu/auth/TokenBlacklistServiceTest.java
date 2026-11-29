package osu.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.auth.repository.JwtBlacklistRepository;
import osu.auth.service.JwtService;
import osu.auth.service.TokenBlacklistService;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceTest {
    @Mock JwtBlacklistRepository repository;
    @Mock JwtService jwtService;
    private TokenBlacklistService service;

    @BeforeEach
    void setUp() {
        service = new TokenBlacklistService(repository, jwtService);
    }

    @Test
    void blacklistStoresNewToken() {
        when(repository.existsByToken("token")).thenReturn(false);
        when(jwtService.extractExpiration("token")).thenReturn(new Date(System.currentTimeMillis() + 60000));

        assertTrue(service.blacklistToken("token"));
        verify(repository).save(any());
    }

    @Test
    void blacklistIsIdempotentForExistingToken() {
        when(repository.existsByToken("token")).thenReturn(true);

        assertFalse(service.blacklistToken("token"));
        verify(repository, never()).save(any());
    }
}

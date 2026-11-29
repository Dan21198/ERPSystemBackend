package osu.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import osu.auth.model.LoginResponse;
import osu.auth.model.LoginUserDto;
import osu.auth.model.RegisterUserDto;
import osu.auth.service.AuthenticationServiceImpl;
import osu.auth.service.JwtService;
import osu.user.model.User;
import osu.user.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;

    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationServiceImpl(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    void signupAlwaysCreatesEnabledUserRoleAndHashesPassword() {
        RegisterUserDto dto = new RegisterUserDto();
        dto.setEmail("new@example.com");
        dto.setPassword("plainPassword");
        dto.setRole("ADMIN");
        dto.setIsActive(false);
        when(passwordEncoder.encode("plainPassword")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = service.signup(dto);

        assertEquals("new@example.com", created.getEmail());
        assertEquals("USER", created.getRole());
        assertEquals("hash", created.getPassword());
        assertTrue(created.isEnabled());
    }

    @Test
    void authenticateReturnsManagedUserAfterAuthentication() {
        LoginUserDto dto = new LoginUserDto();
        dto.setEmail("user@example.com");
        dto.setPassword("password");
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertSame(user, service.authenticate(dto));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void resetPasswordUsesAuthenticatedIdentityNotRequestEmail() {
        User authenticated = new User();
        authenticated.setEmail("owner@example.com");
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(authenticated));
        when(passwordEncoder.encode("newPassword")).thenReturn("newHash");
        when(userRepository.save(authenticated)).thenReturn(authenticated);

        assertTrue(service.resetPassword(authenticated, "oldPassword", "newPassword"));

        assertEquals("newHash", authenticated.getPassword());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void resetPasswordRejectsWrongCurrentPassword() {
        User authenticated = new User();
        authenticated.setEmail("owner@example.com");
        doThrow(new BadCredentialsException("bad")).when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.resetPassword(authenticated, "wrong", "newPassword"));
        assertEquals("Current password is incorrect", error.getMessage());
        verify(userRepository, never()).save(any());
    }
}

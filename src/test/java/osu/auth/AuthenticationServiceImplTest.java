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
import osu.auth.model.LoginUserDto;
import osu.auth.model.RegisterUserDto;
import osu.auth.service.EmailService;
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
    @Mock EmailService emailService;

    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationServiceImpl(userRepository, passwordEncoder, authenticationManager, jwtService,
                emailService);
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
    void changePasswordUsesAuthenticatedIdentityNotRequestEmail() {
        User authenticated = new User();
        authenticated.setEmail("owner@example.com");
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(authenticated));
        when(passwordEncoder.encode("newPassword")).thenReturn("newHash");
        when(userRepository.save(authenticated)).thenReturn(authenticated);

        assertTrue(service.changePassword(authenticated, "oldPassword", "newPassword"));

        assertEquals("newHash", authenticated.getPassword());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User authenticated = new User();
        authenticated.setEmail("owner@example.com");
        doThrow(new BadCredentialsException("bad")).when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        BadCredentialsException error = assertThrows(BadCredentialsException.class,
                () -> service.changePassword(authenticated, "wrong", "newPassword"));
        assertEquals("Current password is incorrect", error.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordGeneratesAndEmailsTemporaryPassword() {
        User user = new User();
        user.setEmail("owner@example.com");
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "hash:" + invocation.getArgument(0));
        when(userRepository.save(user)).thenReturn(user);

        service.resetPassword("owner@example.com");

        String encodedTemporaryPassword = user.getPassword();
        assertTrue(encodedTemporaryPassword.startsWith("hash:"));
        String temporaryPassword = encodedTemporaryPassword.substring("hash:".length());
        assertEquals(32, temporaryPassword.length());
        verify(emailService).sendGeneratedPasswordEmail("owner@example.com", temporaryPassword);
    }
}

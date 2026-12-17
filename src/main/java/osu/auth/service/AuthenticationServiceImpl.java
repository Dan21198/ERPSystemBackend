package osu.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import osu.auth.model.LoginResponse;
import osu.auth.model.LoginUserDto;
import osu.auth.model.RegisterUserDto;
import osu.user.model.User;
import osu.exception.BadRequestException;
import osu.exception.RecordNotFoundException;
import osu.user.repository.UserRepository;

@Service
public class AuthenticationServiceImpl implements AuthenticationService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    public AuthenticationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                     AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public User signup(RegisterUserDto input) {
        User user = new User()
                .setEmail(input.getEmail())
                .setPassword(passwordEncoder.encode(input.getPassword()))
                .setRole("USER")
                .setIsActive(true);

        return userRepository.save(user);
    }


    @Transactional(readOnly = true)
    public User authenticate(LoginUserDto input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        return userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new RecordNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public LoginResponse refreshToken(String refreshToken) {
        if (jwtService.isTokenBlacklisted(refreshToken)) {
            throw new BadRequestException("Refresh token has been revoked");
        }
        if (jwtService.isRefreshTokenExpired(refreshToken)) {
            throw new BadRequestException("Refresh token has expired");
        }

        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RecordNotFoundException("User not found"));

        String newJwtToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);
        long expirationTime = jwtService.getExpirationTime();

        return new LoginResponse()
                .setToken(newJwtToken)
                .setExpiresIn(expirationTime)
                .setRefreshToken(newRefreshToken);
    }

    @Override
    @Transactional
    public boolean resetPassword(User authenticatedUser, String currentPassword, String newPassword) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authenticatedUser.getUsername(), currentPassword)
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        User managedUser = userRepository.findByEmail(authenticatedUser.getUsername())
                .orElseThrow(() -> new RecordNotFoundException("User not found"));

        managedUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(managedUser);
        return true;
    }}
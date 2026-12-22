package com.codersHub.AniTracker.service;

import com.codersHub.AniTracker.dto.AuthResponse;
import com.codersHub.AniTracker.dto.LoginRequest;
import com.codersHub.AniTracker.dto.RegisterRequest;
import com.codersHub.AniTracker.entity.User;
import com.codersHub.AniTracker.exception.DuplicateResourceException;
import com.codersHub.AniTracker.exception.UnauthorizedException;
import com.codersHub.AniTracker.repository.UserRepository;
import com.codersHub.AniTracker.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("luffy");
        request.setEmail("Luffy@Example.com");
        request.setPassword("password123");
        request.setPreferredGenres(List.of("Action", "Adventure"));

        when(userRepository.existsByEmail("luffy@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("luffy")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-pw");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("user-1");
            return u;
        });
        when(jwtService.generateToken("user-1", "luffy@example.com")).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("user-1", response.getUserId());
        assertEquals("luffy", response.getUsername());
        assertEquals("luffy@example.com", response.getEmail());
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registerDuplicateEmailThrowsConflict() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("luffy");
        request.setEmail("luffy@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("luffy@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerDuplicateUsernameThrowsConflict() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("luffy");
        request.setEmail("luffy@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("luffy@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("luffy")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("Luffy@Example.com");
        request.setPassword("password123");

        User user = new User();
        user.setId("user-1");
        user.setUsername("luffy");
        user.setEmail("luffy@example.com");
        user.setPasswordHash("hashed-pw");

        when(userRepository.findByEmail("luffy@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed-pw")).thenReturn(true);
        when(jwtService.generateToken("user-1", "luffy@example.com")).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("user-1", response.getUserId());
    }

    @Test
    void loginWrongPasswordThrowsUnauthorized() {
        LoginRequest request = new LoginRequest();
        request.setEmail("luffy@example.com");
        request.setPassword("wrong-pass");

        User user = new User();
        user.setId("user-1");
        user.setEmail("luffy@example.com");
        user.setPasswordHash("hashed-pw");

        when(userRepository.findByEmail("luffy@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-pass", "hashed-pw")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}

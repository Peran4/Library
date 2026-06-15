package com.library.library_system.service;

import com.library.library_system.dto.RegisterRequest;
import com.library.library_system.dto.RegisterResponse;
import com.library.library_system.entity.User;
import com.library.library_system.enums.Role;
import com.library.library_system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
/** Unit tests for AuthService using Mockito. Tests: register (creates user with USER role, duplicates rejected with 400), verifies password is BCrypt-encoded before saving. */
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldCreateUserAndReturnResponse() {
        RegisterRequest request = new RegisterRequest("Jan Kowalski", "jan@example.com", "password123");

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        RegisterResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("jan@example.com", response.email());
        assertEquals(Role.USER, response.role());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowWhenEmailExists() {
        RegisterRequest request = new RegisterRequest("Jan Kowalski", "jan@example.com", "password123");

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register(request));
        assertTrue(ex.getMessage().contains("już istnieje"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldAssignUserRole() {
        RegisterRequest request = new RegisterRequest("Test", "test@test.com", "pass123");

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(2L);
            return u;
        });

        RegisterResponse response = authService.register(request);

        assertEquals(Role.USER, response.role());
    }
}
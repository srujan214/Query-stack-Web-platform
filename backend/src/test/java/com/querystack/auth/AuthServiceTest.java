package com.querystack.auth;

import com.querystack.common.Exceptions.DuplicateResourceException;
import com.querystack.security.JwtTokenProvider;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshSessionRepository refreshSessionRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private HttpServletResponse httpResponse;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                refreshSessionRepository,
                passwordEncoder,
                authenticationManager,
                tokenProvider
        );
    }

    @Test
    @DisplayName("Should register new user successfully")
    void testRegisterSuccess() {
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest();
        request.setUsername("newcoder");
        request.setEmail("newcoder@example.com");
        request.setPassword("Password123!");
        request.setFullName("New Coder");

        when(userRepository.existsByUsername("newcoder")).thenReturn(false);
        when(userRepository.existsByEmail("newcoder@example.com")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed_pass");

        User savedUser = User.builder()
                .id(1L)
                .username("newcoder")
                .email("newcoder@example.com")
                .fullName("New Coder")
                .role("ROLE_USER")
                .reputation(10)
                .level(1)
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(tokenProvider.generateTokenFromUserId(any(), any(), any())).thenReturn("mock.jwt.token");
        when(tokenProvider.getExpirationInMs()).thenReturn(900000L);

        AuthDtos.AuthResponse response = authService.register(request, httpResponse);

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.getAccessToken());
        assertEquals("newcoder", response.getUser().getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException if username already taken")
    void testRegisterDuplicateUsername() {
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest();
        request.setUsername("existinguser");
        request.setEmail("email@example.com");

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request, httpResponse));
        verify(userRepository, never()).save(any());
    }
}

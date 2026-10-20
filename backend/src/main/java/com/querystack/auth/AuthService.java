package com.querystack.auth;

import com.querystack.common.Exceptions.*;
import com.querystack.security.JwtTokenProvider;
import com.querystack.security.UserPrincipal;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshSessionRepository refreshSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Value("${querystack.security.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenExpirationMs;

    @Value("${querystack.security.jwt.cookie-name:querystack_refresh}")
    private String cookieName = "querystack_refresh";

    public AuthService(UserRepository userRepository,
                       RefreshSessionRepository refreshSessionRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.refreshSessionRepository = refreshSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .username(request.getUsername().toLowerCase().trim())
                .email(request.getEmail().toLowerCase().trim())
                .fullName(request.getFullName().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .avatarUrl("https://api.dicebear.com/7.x/bottts/svg?seed=" + request.getUsername())
                .bio("Curious developer learning and sharing on QueryStack.")
                .reputation(10)
                .xp(20)
                .level(1)
                .emailVerified(true)
                .isSuspended(false)
                .streakCount(1)
                .lastActiveAt(Instant.now())
                .build();

        User savedUser = userRepository.save(user);

        String accessToken = tokenProvider.generateTokenFromUserId(savedUser.getId(), savedUser.getUsername(), savedUser.getRole());
        createAndSetRefreshToken(savedUser, response, null, null);

        return AuthDtos.AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationInMs() / 1000)
                .user(mapToUserSummary(savedUser))
                .build();
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail().trim(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (Boolean.TRUE.equals(user.getIsSuspended())) {
            throw new ForbiddenException("Your account has been suspended. Please contact support or moderation.");
        }

        user.setLastActiveAt(Instant.now());
        userRepository.save(user);

        String accessToken = tokenProvider.generateToken(authentication);
        String userAgent = httpRequest.getHeader("User-Agent");
        String ipAddress = httpRequest.getRemoteAddr();

        createAndSetRefreshToken(user, httpResponse, userAgent, ipAddress);

        return AuthDtos.AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationInMs() / 1000)
                .user(mapToUserSummary(user))
                .build();
    }

    @Transactional
    public AuthDtos.AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = extractTokenFromCookie(request);
        if (refreshToken == null) {
            throw new UnauthorizedException("Refresh token cookie is missing");
        }

        RefreshSession session = refreshSessionRepository.findByTokenAndRevokedFalse(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Invalid or revoked refresh session"));

        if (session.getExpiresAt().isBefore(Instant.now())) {
            session.setRevoked(true);
            refreshSessionRepository.save(session);
            throw new UnauthorizedException("Refresh session has expired. Please log in again.");
        }

        session.setRevoked(true);
        refreshSessionRepository.save(session);

        User user = session.getUser();
        createAndSetRefreshToken(user, response, request.getHeader("User-Agent"), request.getRemoteAddr());

        String newAccessToken = tokenProvider.generateTokenFromUserId(user.getId(), user.getUsername(), user.getRole());

        return AuthDtos.AuthResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationInMs() / 1000)
                .user(mapToUserSummary(user))
                .build();
    }

    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = extractTokenFromCookie(request);
        if (refreshToken != null) {
            refreshSessionRepository.findByTokenAndRevokedFalse(refreshToken)
                    .ifPresent(session -> {
                        session.setRevoked(true);
                        refreshSessionRepository.save(session);
                    });
        }

        Cookie cookie = new Cookie(cookieName, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    @Transactional
    public void changePassword(Long userId, AuthDtos.ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password does not match");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        refreshSessionRepository.deleteByUserId(userId);
    }

    private void createAndSetRefreshToken(User user, HttpServletResponse response, String userAgent, String ip) {
        String tokenStr = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusMillis(refreshTokenExpirationMs);

        RefreshSession session = RefreshSession.builder()
                .user(user)
                .token(tokenStr)
                .userAgent(userAgent)
                .ipAddress(ip)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();

        refreshSessionRepository.save(session);

        Cookie cookie = new Cookie(cookieName, tokenStr);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge((int) (refreshTokenExpirationMs / 1000));
        response.addCookie(cookie);
    }

    private String extractTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public UserSummaryDto mapToUserSummary(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .reputation(user.getReputation())
                .level(user.getLevel())
                .role(user.getRole())
                .build();
    }
}

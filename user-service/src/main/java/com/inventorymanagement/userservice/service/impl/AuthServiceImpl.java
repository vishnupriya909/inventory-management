package com.inventorymanagement.userservice.service.impl;

import com.inventorymanagement.shared.enums.Role;
import com.inventorymanagement.shared.events.UserRegisteredEvent;
import com.inventorymanagement.shared.exception.BadRequestException;
import com.inventorymanagement.shared.exception.DuplicateResourceException;
import com.inventorymanagement.shared.exception.ResourceNotFoundException;
import com.inventorymanagement.shared.exception.UnauthorizedException;
import com.inventorymanagement.shared.jwt.JwtUtil;
import com.inventorymanagement.shared.constants.RabbitMQConstants;
import com.inventorymanagement.userservice.dto.request.*;
import com.inventorymanagement.userservice.dto.response.AuthResponse;
import com.inventorymanagement.userservice.entity.RefreshToken;
import com.inventorymanagement.userservice.entity.User;
import com.inventorymanagement.userservice.repository.RefreshTokenRepository;
import com.inventorymanagement.userservice.repository.UserRepository;
import com.inventorymanagement.userservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final RabbitTemplate rabbitTemplate;

    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshTokenExpiration;

    // ─────────────────────────────────────────────────────────
    // Register
    // ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Set<Role> roles = (request.getRoles() != null && !request.getRoles().isEmpty())
                ? request.getRoles()
                : Set.of(Role.ROLE_STAFF);

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .roles(roles)
                .build();

        user = userRepository.save(user);
        log.info("User registered: {}", user.getUsername());

        // Publish user registered event
        publishUserRegisteredEvent(user);

        return buildAuthResponse(user);
    }

    // ─────────────────────────────────────────────────────────
    // Login
    // ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Delegates to Spring Security (throws BadCredentialsException on failure)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByUsernameOrEmail(
                        request.getUsernameOrEmail(), request.getUsernameOrEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "usernameOrEmail",
                        request.getUsernameOrEmail()));

        // Revoke all previous refresh tokens for this user
        refreshTokenRepository.revokeAllUserTokens(user);

        // Update last login timestamp
        userRepository.updateLastLoginAt(user.getId(), LocalDateTime.now());

        log.info("User logged in: {}", user.getUsername());
        return buildAuthResponse(user);
    }

    // ─────────────────────────────────────────────────────────
    // Refresh Token
    // ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String token = request.getRefreshToken();

        if (!jwtUtil.isTokenValid(token) || !jwtUtil.isRefreshToken(token)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        RefreshToken storedToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not found"));

        if (!storedToken.isValid()) {
            throw new UnauthorizedException("Refresh token has been revoked or expired");
        }

        User user = storedToken.getUser();

        // Rotate: revoke old, issue new
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        log.info("Token refreshed for user: {}", user.getUsername());
        return buildAuthResponse(user);
    }

    // ─────────────────────────────────────────────────────────
    // Logout
    // ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            log.info("User logged out, token revoked for user: {}", token.getUser().getUsername());
        });
    }

    // ─────────────────────────────────────────────────────────
    // Change Password
    // ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens to force re-login on other devices
        refreshTokenRepository.revokeAllUserTokens(user);

        log.info("Password changed for user: {}", user.getUsername());
    }

    // ─────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getAuthority)
                .collect(Collectors.toList());

        String accessToken  = jwtUtil.generateAccessToken(user.getUsername(), user.getId(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername(), user.getId());

        // Persist refresh token
        RefreshToken persistedToken = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
                .build();
        refreshTokenRepository.save(persistedToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(user.getRoles())
                .build();
    }

    private void publishUserRegisteredEvent(User user) {
        try {
            UserRegisteredEvent event = UserRegisteredEvent.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .registeredAt(user.getCreatedAt())
                    .build();

            rabbitTemplate.convertAndSend(
                    RabbitMQConstants.USER_EXCHANGE,
                    RabbitMQConstants.USER_REGISTERED_KEY,
                    event
            );
            log.info("UserRegisteredEvent published for: {}", user.getUsername());
        } catch (Exception e) {
            // Non-critical — don't fail registration if messaging is down
            log.warn("Failed to publish UserRegisteredEvent: {}", e.getMessage());
        }
    }
}

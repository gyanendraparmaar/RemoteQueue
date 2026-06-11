package com.remotequeue.service;

import com.remotequeue.dto.request.LoginRequest;
import com.remotequeue.dto.request.RegisterRequest;
import com.remotequeue.dto.response.AuthResponse;
import com.remotequeue.dto.response.UserResponse;
import com.remotequeue.entity.User;
import com.remotequeue.enums.UserRole;
import com.remotequeue.exception.BusinessException;
import com.remotequeue.redis.RedisTokenStore;
import com.remotequeue.repository.UserRepository;
import com.remotequeue.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RedisTokenStore tokenStore;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered", HttpStatus.CONFLICT);
        }

        if (request.getRole() == UserRole.ADMIN || request.getRole() == UserRole.STAFF) {
            throw new BusinessException("Cannot self-register as ADMIN or STAFF");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .build();

        user = userRepository.save(user);
        return issueTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BusinessException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        return issueTokens(user);
    }

    public AuthResponse refresh(String refreshToken) {
        if (!jwtProvider.validateToken(refreshToken)) {
            throw new BusinessException("Invalid or expired refresh token", HttpStatus.UNAUTHORIZED);
        }

        Long userId = jwtProvider.getUserIdFromToken(refreshToken);
        String tokenId = jwtProvider.getTokenId(refreshToken);

        if (!tokenStore.isRefreshTokenValid(userId, tokenId)) {
            throw new BusinessException("Refresh token has been revoked", HttpStatus.UNAUTHORIZED);
        }

        tokenStore.deleteRefreshToken(userId, tokenId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.UNAUTHORIZED));

        return issueTokens(user);
    }

    public void logout(Long userId, String refreshToken) {
        if (jwtProvider.validateToken(refreshToken)) {
            String tokenId = jwtProvider.getTokenId(refreshToken);
            tokenStore.deleteRefreshToken(userId, tokenId);
        }
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId());
        String tokenId = jwtProvider.getTokenId(refreshToken);

        tokenStore.storeRefreshToken(user.getId(), tokenId, jwtProvider.getRefreshTokenExpirationMs());

        return AuthResponse.of(accessToken, refreshToken, UserResponse.from(user));
    }
}

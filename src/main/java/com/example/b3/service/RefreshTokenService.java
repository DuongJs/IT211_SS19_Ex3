package com.example.b3.service;

import com.example.b3.entity.RefreshToken;
import com.example.b3.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private static final long REFRESH_TOKEN_EXPIRATION_DAYS = 7;

    /**
     * Update createRefreshToken to handle deviceId precisely
     */
    @Transactional
    public RefreshToken createRefreshToken(Long userId, String clientDeviceId) {
        // Prepare a new tracking device ID if not provided
        String deviceId = (clientDeviceId != null && !clientDeviceId.isBlank()) 
                ? clientDeviceId 
                : UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .deviceId(deviceId)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plus(REFRESH_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS))
                .build();
        
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Disable session on a specific device
     */
    @Transactional
    public void deleteByUserIdAndDeviceId(Long userId, String deviceId) {
        refreshTokenRepository.deleteByUserIdAndDeviceId(userId, deviceId);
    }

    /**
     * Disable all sessions for the user across all devices
     */
    @Transactional
    public void deleteAllByUserId(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    /**
     * Scheduled job idea for automatic cleanup.
     * Use @Scheduled(cron = "0 0 2 * * ?") in the real scheduled tier to run daily at 2 AM.
     */
    @Transactional
    public void automaticallyCleanExpiredTokens() {
        // Idea: Auto cleanup expired tokens periodically to optimize memory and DB.
        refreshTokenRepository.deleteAllExpiredSince(Instant.now());
    }
}


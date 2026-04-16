package com.inventorymanagement.userservice.event;

import com.inventorymanagement.userservice.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupTask {

    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Runs nightly at 2am to purge expired and revoked refresh tokens.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Running scheduled refresh token cleanup...");
        refreshTokenRepository.deleteExpiredAndRevokedTokens();
        log.info("Refresh token cleanup complete.");
    }
}

package com.titu.job_recommendation.security;

import com.titu.job_recommendation.entity.UserAccount;
import com.titu.job_recommendation.entity.UserSession;
import com.titu.job_recommendation.repository.UserSessionRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Issues, validates, and revokes database-backed Bearer session tokens.
 * Only SHA-256 hashes are persisted in the database.
 */
@Service
public class TokenSessionService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final UserSessionRepository userSessionRepository;
    private final Duration tokenTtl;

    public TokenSessionService(
            UserSessionRepository userSessionRepository,
            @Value("${app.auth.token-ttl-hours:168}") long tokenTtlHours) {
        this.userSessionRepository = userSessionRepository;
        this.tokenTtl = Duration.ofHours(Math.max(1, tokenTtlHours));
    }

    public record IssuedToken(String rawToken, Instant expiresAt) {
    }

    @Transactional
    public IssuedToken issueToken(UserAccount user) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String tokenHash = sha256Hex(rawToken);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(tokenTtl);
        UserSession session = new UserSession(user, tokenHash, now, expiresAt);
        userSessionRepository.save(session);
        return new IssuedToken(rawToken, expiresAt);
    }

    @Transactional(readOnly = true)
    public Optional<AuthenticatedUser> authenticate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        String tokenHash = sha256Hex(rawToken.trim());
        return userSessionRepository.findActiveSessionWithUser(tokenHash)
                .filter(session -> !session.isRevoked() && session.getExpiresAt().isAfter(Instant.now()))
                .map(session -> {
                    UserAccount user = session.getUser();
                    return new AuthenticatedUser(user.getId(), user.getEmail(), user.getName());
                });
    }

    @Transactional
    public void revokeToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        String tokenHash = sha256Hex(rawToken.trim());
        userSessionRepository.findActiveSessionWithUser(tokenHash).ifPresent(session -> {
            session.setRevoked(true);
            userSessionRepository.save(session);
        });
    }

    static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable.", ex);
        }
    }
}

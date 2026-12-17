package com.titu.job_recommendation.model;

import java.time.Instant;

/**
 * Authentication response containing Bearer token, user summary, and saved profile.
 */
public record AuthResponse(
        String token,
        String tokenType,
        Instant expiresAt,
        UserSummaryResponse user,
        ProfileResponse profile) {
}

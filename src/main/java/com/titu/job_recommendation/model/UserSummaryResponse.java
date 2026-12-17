package com.titu.job_recommendation.model;

import java.time.Instant;

/**
 * Safe public projection of an authenticated user (never exposes password hash).
 */
public record UserSummaryResponse(
        Long id,
        String name,
        String email,
        Instant createdAt) {
}

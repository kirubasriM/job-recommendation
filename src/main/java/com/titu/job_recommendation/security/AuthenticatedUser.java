package com.titu.job_recommendation.security;

/**
 * Immutable authenticated user identity placed into the Spring SecurityContext.
 */
public record AuthenticatedUser(Long userId, String email, String name) {
}

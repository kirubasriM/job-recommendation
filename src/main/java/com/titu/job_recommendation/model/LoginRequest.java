package com.titu.job_recommendation.model;

/**
 * Request body for signing in with email and password.
 */
public record LoginRequest(String email, String password) {
}

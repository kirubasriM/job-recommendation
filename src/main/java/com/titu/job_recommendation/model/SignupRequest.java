package com.titu.job_recommendation.model;

/**
 * Request body for creating a new user account.
 */
public record SignupRequest(String name, String email, String password) {
}

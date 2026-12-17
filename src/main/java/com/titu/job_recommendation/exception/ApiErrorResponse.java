package com.titu.job_recommendation.exception;

import java.time.Instant;

/**
 * Standard JSON error body returned by the backend on validation or integration failures.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message) {
}

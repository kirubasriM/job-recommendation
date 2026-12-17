package com.titu.job_recommendation.model;

import java.time.Instant;

/**
 * Persisted candidate profile payload returned on login and profile fetch/update.
 */
public record ProfileResponse(
        String fullName,
        String email,
        String education,
        String technicalSkills,
        String programmingLanguages,
        String experienceLevel,
        String preferredJobRole,
        String preferredLocation,
        String experienceSummary,
        String projects,
        String certifications,
        String resumeSummary,
        ResumeExtractionResponse latestResume,
        Instant updatedAt) {
}

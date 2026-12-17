package com.titu.job_recommendation.model;

import java.time.Instant;

/**
 * Extracted resume metadata and structured career details returned to the candidate for review.
 */
public record ResumeExtractionResponse(
        Long id,
        String fileName,
        String contentType,
        long fileSizeBytes,
        Instant uploadedAt,
        String extractedName,
        String extractedEmail,
        String extractedEducation,
        String extractedSkills,
        String extractedProgrammingLanguages,
        String extractedExperienceLevel,
        String extractedPreferredRole,
        String extractedExperience,
        String extractedProjects,
        String extractedCertifications,
        String extractedSummary) {
}

package com.titu.job_recommendation.model;

/**
 * Editable candidate profile payload saved to the authenticated user's account.
 */
public record ProfileUpdateRequest(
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
        String resumeSummary) {
}

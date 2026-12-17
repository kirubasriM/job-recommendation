package com.titu.job_recommendation.controller;

import com.titu.job_recommendation.entity.UserProfile;
import com.titu.job_recommendation.model.RecommendationResponse;
import com.titu.job_recommendation.model.UserProfileRequest;
import com.titu.job_recommendation.security.AuthenticatedUser;
import com.titu.job_recommendation.service.ProfileService;
import com.titu.job_recommendation.service.RecommendationService;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint accepting candidate profile information and returning
 * Gemini AI job recommendations grounded in live Arbeitnow listings.
 * Enriches requests with saved database profile and resume details when authenticated.
 */
@RestController
@RequestMapping({"/api/recommendations", "/api/recommendations/"})
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final ObjectProvider<ProfileService> profileServiceProvider;

    public RecommendationController(
            RecommendationService recommendationService,
            ObjectProvider<ProfileService> profileServiceProvider) {
        this.recommendationService = recommendationService;
        this.profileServiceProvider = profileServiceProvider;
    }

    @PostMapping
    public RecommendationResponse recommendJobs(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody UserProfileRequest request) {
        UserProfileRequest effectiveProfile = enrichFromSavedProfile(principal, request);
        return recommendationService.recommendJobs(effectiveProfile);
    }

    private UserProfileRequest enrichFromSavedProfile(AuthenticatedUser principal, UserProfileRequest request) {
        ProfileService profileService = profileServiceProvider.getIfAvailable();
        if (principal == null || profileService == null) {
            return request;
        }

        Optional<UserProfile> savedOpt = profileService.findSavedProfile(principal.userId());
        if (savedOpt.isEmpty()) {
            return request;
        }

        UserProfile saved = savedOpt.get();
        UserProfileRequest merged = new UserProfileRequest();
        merged.setName(firstNonBlank(request != null ? request.getName() : null, saved.getFullName()));
        merged.setEducation(firstNonBlank(request != null ? request.getEducation() : null, saved.getEducation()));
        merged.setTechnicalSkills(
                firstNonBlank(request != null ? request.getTechnicalSkills() : null, saved.getTechnicalSkills()));
        merged.setProgrammingLanguages(firstNonBlank(
                request != null ? request.getProgrammingLanguages() : null, saved.getProgrammingLanguages()));
        merged.setExperienceLevel(
                firstNonBlank(request != null ? request.getExperienceLevel() : null, saved.getExperienceLevel()));
        merged.setPreferredJobRole(
                firstNonBlank(request != null ? request.getPreferredJobRole() : null, saved.getPreferredJobRole()));
        merged.setPreferredLocation(
                firstNonBlank(request != null ? request.getPreferredLocation() : null, saved.getPreferredLocation()));
        merged.setExperienceSummary(
                firstNonBlank(request != null ? request.getExperienceSummary() : null, saved.getExperienceSummary()));
        merged.setProjects(firstNonBlank(request != null ? request.getProjects() : null, saved.getProjects()));
        merged.setCertifications(
                firstNonBlank(request != null ? request.getCertifications() : null, saved.getCertifications()));
        merged.setResumeSummary(
                firstNonBlank(request != null ? request.getResumeSummary() : null, saved.getResumeSummary()));
        return merged;
    }

    private static String firstNonBlank(String primary, String fallback) {
        return primary != null && !primary.isBlank() ? primary : fallback;
    }
}

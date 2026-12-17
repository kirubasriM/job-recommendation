package com.titu.job_recommendation.controller;

import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.ProfileResponse;
import com.titu.job_recommendation.model.ProfileUpdateRequest;
import com.titu.job_recommendation.security.AuthenticatedUser;
import com.titu.job_recommendation.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Persistent user profile endpoints strictly scoped to the authenticated principal.
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse getProfile(@AuthenticationPrincipal AuthenticatedUser principal) {
        return profileService.getProfileForUser(requireUserId(principal));
    }

    @PutMapping
    public ProfileResponse updateProfile(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody ProfileUpdateRequest request) {
        return profileService.updateProfileForUser(requireUserId(principal), request);
    }

    private static Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        return principal.userId();
    }
}

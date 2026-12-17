package com.titu.job_recommendation.controller;

import com.titu.job_recommendation.model.RecommendationResponse;
import com.titu.job_recommendation.model.UserProfileRequest;
import com.titu.job_recommendation.service.RecommendationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint accepting candidate profile information and returning
 * Gemini AI job recommendations grounded in live Arbeitnow listings.
 */
@RestController
@RequestMapping({"/api/recommendations", "/api/recommendations/"})
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public RecommendationResponse recommendJobs(@RequestBody UserProfileRequest request) {
        return recommendationService.recommendJobs(request);
    }
}

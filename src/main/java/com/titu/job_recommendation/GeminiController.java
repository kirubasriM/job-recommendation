package com.titu.job_recommendation;

import com.titu.job_recommendation.service.GeminiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes a quick health/test endpoint for verifying Gemini connectivity.
 */
@RestController
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/api/gemini/test")
    public String testGemini() {
        return geminiService.generateText("Hello! I am building a Job Recommendation System.");
    }
}
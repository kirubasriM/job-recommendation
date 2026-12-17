package com.titu.job_recommendation.controller;

import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.ResumeExtractionResponse;
import com.titu.job_recommendation.security.AuthenticatedUser;
import com.titu.job_recommendation.service.ResumeParserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Authenticated endpoints for uploading PDF/DOCX resumes and reading the user's parsed resume.
 */
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeParserService resumeParserService;

    public ResumeController(ResumeParserService resumeParserService) {
        this.resumeParserService = resumeParserService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeExtractionResponse> uploadResume(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam("file") MultipartFile file) {
        ResumeExtractionResponse result = resumeParserService.uploadAndParse(requireUserId(principal), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/latest")
    public ResponseEntity<ResumeExtractionResponse> getLatestResume(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        ResumeExtractionResponse latest = resumeParserService.getLatestForUser(requireUserId(principal));
        if (latest == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(latest);
    }

    private static Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        return principal.userId();
    }
}

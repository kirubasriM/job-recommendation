package com.titu.job_recommendation.controller;

import com.titu.job_recommendation.model.AuthResponse;
import com.titu.job_recommendation.model.LoginRequest;
import com.titu.job_recommendation.model.SignupRequest;
import com.titu.job_recommendation.model.UserSummaryResponse;
import com.titu.job_recommendation.security.AuthenticatedUser;
import com.titu.job_recommendation.security.BearerTokenAuthFilter;
import com.titu.job_recommendation.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoints for Sign Up, Login, Logout, and current session inspection.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        String token = BearerTokenAuthFilter.extractBearerToken(request);
        authService.logout(token);
        return Map.of("message", "Signed out successfully.");
    }

    @GetMapping("/me")
    public UserSummaryResponse me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return authService.getCurrentUserSummary(principal);
    }
}

package com.titu.job_recommendation.service;

import com.titu.job_recommendation.entity.UserAccount;
import com.titu.job_recommendation.entity.UserProfile;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.AuthResponse;
import com.titu.job_recommendation.model.LoginRequest;
import com.titu.job_recommendation.model.ProfileResponse;
import com.titu.job_recommendation.model.SignupRequest;
import com.titu.job_recommendation.model.UserSummaryResponse;
import com.titu.job_recommendation.repository.UserAccountRepository;
import com.titu.job_recommendation.repository.UserProfileRepository;
import com.titu.job_recommendation.security.AuthenticatedUser;
import com.titu.job_recommendation.security.TokenSessionService;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user registration, credential verification, session token issuance, and logout.
 */
@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserAccountRepository userAccountRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenSessionService tokenSessionService;
    private final ProfileService profileService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder,
            TokenSessionService tokenSessionService,
            ProfileService profileService) {
        this.userAccountRepository = userAccountRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenSessionService = tokenSessionService;
        this.profileService = profileService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sign-up details are required.");
        }

        String name = normalizeName(request.name());
        String email = normalizeAndValidateEmail(request.email());
        validatePasswordStrength(request.password());

        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "An account with this email already exists. Please sign in instead.");
        }

        String hash = passwordEncoder.encode(request.password());
        UserAccount user = userAccountRepository.save(new UserAccount(name, email, hash));
        UserProfile initialProfile = userProfileRepository.save(new UserProfile(user));

        TokenSessionService.IssuedToken issued = tokenSessionService.issueToken(user);
        ProfileResponse profileResponse = profileService.toResponse(initialProfile, null);

        return new AuthResponse(
                issued.rawToken(),
                "Bearer",
                issued.expiresAt(),
                toUserSummary(user),
                profileResponse);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email and password are required.");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        TokenSessionService.IssuedToken issued = tokenSessionService.issueToken(user);
        ProfileResponse profileResponse = profileService.getProfileForUser(user.getId());

        return new AuthResponse(
                issued.rawToken(),
                "Bearer",
                issued.expiresAt(),
                toUserSummary(user),
                profileResponse);
    }

    @Transactional
    public void logout(String rawToken) {
        tokenSessionService.revokeToken(rawToken);
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUserSummary(AuthenticatedUser principal) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        UserAccount user = userAccountRepository.findById(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        return toUserSummary(user);
    }

    private static UserSummaryResponse toUserSummary(UserAccount user) {
        return new UserSummaryResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }

    private static String normalizeName(String rawName) {
        if (isBlank(rawName)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your full name.");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 120) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name must be between 2 and 120 characters.");
        }
        return trimmed;
    }

    private static String normalizeAndValidateEmail(String rawEmail) {
        if (isBlank(rawEmail)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your email address.");
        }
        String normalized = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 180 || !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter a valid email address.");
        }
        return normalized;
    }

    private static void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Password must be between 8 and 72 characters.");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Password must contain at least one letter and one number.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

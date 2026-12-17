package com.titu.job_recommendation.service;

import com.titu.job_recommendation.entity.ResumeDocument;
import com.titu.job_recommendation.entity.UserAccount;
import com.titu.job_recommendation.entity.UserProfile;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.ProfileResponse;
import com.titu.job_recommendation.model.ProfileUpdateRequest;
import com.titu.job_recommendation.model.ResumeExtractionResponse;
import com.titu.job_recommendation.repository.ResumeDocumentRepository;
import com.titu.job_recommendation.repository.UserAccountRepository;
import com.titu.job_recommendation.repository.UserProfileRepository;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages persistent candidate profiles scoped strictly to the authenticated user.
 */
@Service
public class ProfileService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserAccountRepository userAccountRepository;
    private final UserProfileRepository userProfileRepository;
    private final ResumeDocumentRepository resumeDocumentRepository;

    public ProfileService(
            UserAccountRepository userAccountRepository,
            UserProfileRepository userProfileRepository,
            ResumeDocumentRepository resumeDocumentRepository) {
        this.userAccountRepository = userAccountRepository;
        this.userProfileRepository = userProfileRepository;
        this.resumeDocumentRepository = resumeDocumentRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfileForUser(Long userId) {
        UserAccount user = requireUser(userId);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> new UserProfile(user));
        Optional<ResumeDocument> latestResume =
                resumeDocumentRepository.findTopByUserIdOrderByUploadedAtDescIdDesc(userId);
        return toResponse(profile, latestResume.orElse(null));
    }

    @Transactional
    public ProfileResponse updateProfileForUser(Long userId, ProfileUpdateRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Profile update details are required.");
        }

        UserAccount user = requireUser(userId);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> new UserProfile(user));

        String fullName = trimToNull(request.fullName(), 120);
        if (fullName == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Full name is required.");
        }

        String contactEmail = trimToNull(request.email(), 180);
        if (contactEmail != null && !EMAIL_PATTERN.matcher(contactEmail).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter a valid contact email address.");
        }

        profile.setFullName(fullName);
        profile.setEmail(contactEmail != null ? contactEmail : user.getEmail());
        profile.setEducation(trimToNull(request.education(), 250));
        profile.setTechnicalSkills(trimToNull(request.technicalSkills(), 2000));
        profile.setProgrammingLanguages(trimToNull(request.programmingLanguages(), 1000));
        profile.setExperienceLevel(trimToNull(request.experienceLevel(), 120));
        profile.setPreferredJobRole(trimToNull(request.preferredJobRole(), 180));
        profile.setPreferredLocation(trimToNull(request.preferredLocation(), 180));
        profile.setExperienceSummary(trimToNull(request.experienceSummary(), 4000));
        profile.setProjects(trimToNull(request.projects(), 4000));
        profile.setCertifications(trimToNull(request.certifications(), 2000));
        profile.setResumeSummary(trimToNull(request.resumeSummary(), 2000));

        user.setName(fullName);
        userAccountRepository.save(user);
        UserProfile saved = userProfileRepository.save(profile);

        Optional<ResumeDocument> latestResume =
                resumeDocumentRepository.findTopByUserIdOrderByUploadedAtDescIdDesc(userId);
        return toResponse(saved, latestResume.orElse(null));
    }

    @Transactional(readOnly = true)
    public Optional<UserProfile> findSavedProfile(Long userId) {
        return userProfileRepository.findByUserId(userId);
    }

    public static ResumeExtractionResponse toResumeResponse(ResumeDocument doc) {
        if (doc == null) {
            return null;
        }
        return new ResumeExtractionResponse(
                doc.getId(),
                doc.getOriginalFilename(),
                doc.getContentType(),
                doc.getFileSizeBytes(),
                doc.getUploadedAt(),
                doc.getExtractedName(),
                doc.getExtractedEmail(),
                doc.getExtractedEducation(),
                doc.getExtractedSkills(),
                doc.getExtractedProgrammingLanguages(),
                doc.getExtractedExperienceLevel(),
                doc.getExtractedPreferredRole(),
                doc.getExtractedExperience(),
                doc.getExtractedProjects(),
                doc.getExtractedCertifications(),
                doc.getExtractedSummary());
    }

    public ProfileResponse toResponse(UserProfile profile, ResumeDocument latestResume) {
        return new ProfileResponse(
                profile.getFullName(),
                profile.getEmail(),
                profile.getEducation(),
                profile.getTechnicalSkills(),
                profile.getProgrammingLanguages(),
                profile.getExperienceLevel(),
                profile.getPreferredJobRole(),
                profile.getPreferredLocation(),
                profile.getExperienceSummary(),
                profile.getProjects(),
                profile.getCertifications(),
                profile.getResumeSummary(),
                toResumeResponse(latestResume),
                profile.getUpdatedAt());
    }

    private UserAccount requireUser(Long userId) {
        return userAccountRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private static String trimToNull(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }
}

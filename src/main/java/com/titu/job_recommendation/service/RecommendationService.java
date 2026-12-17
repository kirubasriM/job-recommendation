package com.titu.job_recommendation.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.titu.job_recommendation.JobService;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.JobListing;
import com.titu.job_recommendation.model.RecommendationResponse;
import com.titu.job_recommendation.model.RecommendedJob;
import com.titu.job_recommendation.model.UserProfileRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Orchestrates live Arbeitnow job fetching, candidate shortlisting, and
 * Google Gemini AI profile-to-job matching.
 */
@Service
public class RecommendationService {

    private static final int MAX_CANDIDATE_JOBS_FOR_AI = 20;
    private static final int MAX_DESCRIPTION_CHARS = 700;
    private static final Set<String> STOP_WORDS = Set.of(
            "and", "or", "the", "for", "with", "in", "on", "at", "to", "of", "a", "an", "job", "role", "developer");

    private final JobService jobService;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            JobService jobService,
            GeminiService geminiService,
            ObjectMapper objectMapper) {
        this.jobService = jobService;
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    /**
     * Evaluates the user's profile against real Arbeitnow job listings using Gemini AI.
     */
    public RecommendationResponse recommendJobs(UserProfileRequest profile) {
        validateProfile(profile);

        List<JobListing> allJobs = jobService.fetchJobListings();
        if (allJobs.isEmpty()) {
            return new RecommendationResponse(
                    profile.getName().trim(),
                    "No active job listings were returned by the Arbeitnow API at this moment.",
                    0,
                    0,
                    false,
                    "The Arbeitnow Job API currently returned 0 listings. Please try again in a few minutes.",
                    List.of("Ensure your profile includes specific frameworks and tools for better matching once listings refresh."),
                    Collections.emptyList());
        }

        List<JobListing> candidates = shortlistCandidates(profile, allJobs);
        String prompt = buildPrompt(profile, candidates);
        String aiJson = geminiService.generateJson(prompt);
        AiRecommendationPayload aiPayload = parseAiResponse(aiJson);

        return buildGroundedResponse(profile, allJobs.size(), candidates, aiPayload);
    }

    private void validateProfile(UserProfileRequest profile) {
        if (profile == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Profile details are required.");
        }
        if (isBlank(profile.getName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your name.");
        }
        if (isBlank(profile.getEducation())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your education background.");
        }
        if (isBlank(profile.getTechnicalSkills()) && isBlank(profile.getProgrammingLanguages())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Please enter at least one technical skill or programming language.");
        }
        if (isBlank(profile.getPreferredJobRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your preferred job role.");
        }
    }

    /**
     * Pre-ranks all live Arbeitnow jobs using keyword and location overlap so the
     * most promising candidates fit cleanly into the Gemini prompt window.
     */
    List<JobListing> shortlistCandidates(UserProfileRequest profile, List<JobListing> allJobs) {
        Set<String> roleTokens = tokenize(profile.getPreferredJobRole());
        Set<String> skillTokens = new LinkedHashSet<>();
        skillTokens.addAll(tokenize(profile.getTechnicalSkills()));
        skillTokens.addAll(tokenize(profile.getProgrammingLanguages()));
        skillTokens.addAll(tokenize(profile.getProjects()));
        skillTokens.addAll(tokenize(profile.getCertifications()));
        String rawLocationLower = safeText(profile.getPreferredLocation()).toLowerCase(Locale.ROOT);
        Set<String> locationTokens = tokenize(profile.getPreferredLocation());
        boolean prefersRemote = locationTokens.contains("remote")
                || locationTokens.contains("anywhere")
                || locationTokens.contains("worldwide")
                || rawLocationLower.contains("work from home")
                || locationTokens.contains("wfh");

        List<ScoredJob> scored = new ArrayList<>(allJobs.size());
        for (JobListing job : allJobs) {
            int score = scoreJob(job, roleTokens, skillTokens, locationTokens, prefersRemote,
                    safeText(profile.getExperienceLevel()).toLowerCase(Locale.ROOT));
            scored.add(new ScoredJob(job, score));
        }

        scored.sort(Comparator.comparingInt(ScoredJob::score).reversed()
                .thenComparing(s -> s.job().getCreatedAt() != null ? s.job().getCreatedAt() : 0L,
                        Comparator.reverseOrder()));

        return scored.stream()
                .limit(MAX_CANDIDATE_JOBS_FOR_AI)
                .map(ScoredJob::job)
                .toList();
    }

    private int scoreJob(
            JobListing job,
            Set<String> roleTokens,
            Set<String> skillTokens,
            Set<String> locationTokens,
            boolean prefersRemote,
            String experienceLower) {
        int score = 0;
        String titleLower = safeText(job.getTitle()).toLowerCase(Locale.ROOT);
        String tagsLower = job.getTags() != null
                ? String.join(" ", job.getTags()).toLowerCase(Locale.ROOT)
                : "";
        String typesLower = job.getJobTypes() != null
                ? String.join(" ", job.getJobTypes()).toLowerCase(Locale.ROOT)
                : "";
        String locationLower = safeText(job.getLocation()).toLowerCase(Locale.ROOT);
        String descLower = job.plainTextDescription().toLowerCase(Locale.ROOT);

        for (String token : roleTokens) {
            if (titleLower.contains(token)) {
                score += 12;
            } else if (tagsLower.contains(token) || descLower.contains(token)) {
                score += 4;
            }
        }

        for (String skill : skillTokens) {
            if (titleLower.contains(skill)) {
                score += 8;
            }
            if (tagsLower.contains(skill)) {
                score += 6;
            }
            if (descLower.contains(skill)) {
                score += 3;
            }
        }

        if (prefersRemote && job.isRemote()) {
            score += 5;
        }
        for (String loc : locationTokens) {
            if (!loc.equals("remote") && locationLower.contains(loc)) {
                score += 6;
            }
        }

        if (experienceLower.contains("intern") || experienceLower.contains("entry")
                || experienceLower.contains("fresher") || experienceLower.contains("junior")) {
            if (titleLower.contains("intern") || titleLower.contains("junior")
                    || typesLower.contains("intern") || typesLower.contains("entry")) {
                score += 4;
            }
        } else if (experienceLower.contains("senior") || experienceLower.contains("lead")) {
            if (titleLower.contains("senior") || titleLower.contains("lead")
                    || typesLower.contains("experienced")) {
                score += 3;
            }
        }

        return score;
    }

    private String buildPrompt(UserProfileRequest profile, List<JobListing> candidates) {
        StringBuilder jobsBlock = new StringBuilder();
        for (int i = 0; i < candidates.size(); i++) {
            JobListing job = candidates.get(i);
            String snippet = job.plainTextDescription();
            if (snippet.length() > MAX_DESCRIPTION_CHARS) {
                snippet = snippet.substring(0, MAX_DESCRIPTION_CHARS) + "...";
            }
            jobsBlock.append("{\n")
                    .append("  \"jobIndex\": ").append(i).append(",\n")
                    .append("  \"title\": ").append(quoteJson(safeText(job.getTitle()))).append(",\n")
                    .append("  \"company\": ").append(quoteJson(safeText(job.getCompanyName()))).append(",\n")
                    .append("  \"location\": ").append(quoteJson(formatLocation(job))).append(",\n")
                    .append("  \"remote\": ").append(job.isRemote()).append(",\n")
                    .append("  \"tags\": ").append(quoteJson(job.getTags() != null ? String.join(", ", job.getTags()) : "")).append(",\n")
                    .append("  \"jobTypes\": ").append(quoteJson(job.getJobTypes() != null ? String.join(", ", job.getJobTypes()) : "")).append(",\n")
                    .append("  \"description\": ").append(quoteJson(snippet)).append("\n")
                    .append("}");
            if (i < candidates.size() - 1) {
                jobsBlock.append(",");
            }
            jobsBlock.append("\n");
        }

        return """
                You are a senior Technical Recruiter and AI Career Advisor.
                Compare the candidate profile below against ONLY the real job listings provided in the JSON array.

                CANDIDATE PROFILE:
                - Name: %s
                - Education: %s
                - Technical Skills: %s
                - Programming Languages: %s
                - Experience Level: %s
                - Preferred Job Role: %s
                - Preferred Location: %s
                - Experience Highlights: %s
                - Key Projects: %s
                - Certifications: %s
                - Resume Summary: %s

                REAL JOB LISTINGS (from Arbeitnow API):
                [
                %s
                ]

                STRICT RULES:
                1. NEVER invent, alter, or fabricate job listings. Only reference jobs from the list above using their exact "jobIndex" (0 to %d).
                2. Recommend up to 8 of the best-matching jobs, ordered from highest to lowest "matchPercentage".
                3. Calculate a realistic "matchPercentage" (0-100) considering skills, programming languages, role alignment, experience level, education, and location/remote fit.
                4. For each recommended job, list:
                   - "matchingSkills": skills/languages/strengths the candidate already has that match the job.
                   - "missingSkills": important skills, tools, experience, or spoken languages (e.g. German if required) mentioned in the job that the candidate is missing.
                   - "whyRecommended": 1-2 clear, encouraging sentences explaining why this job fits (or partial fit caveats).
                5. If the job feed does NOT contain strong matches for the candidate's preferred role/skills (for example, all realistic matches are below 40%%), set "hasRelevantMatches" to false, explain clearly in "statusMessage" that the current Arbeitnow feed has limited or no directly matching roles for their criteria, and include only closest transferable roles (or an empty array if none are even remotely relevant).
                6. Provide 4 to 5 practical, personalized "profileImprovements" to help the candidate close skill gaps and stand out.
                7. Provide a concise 2-sentence "profileSummary" summarizing the candidate's strengths and readiness.

                Return ONLY valid JSON with this exact structure:
                {
                  "profileSummary": "string",
                  "hasRelevantMatches": true,
                  "statusMessage": "string",
                  "profileImprovements": ["string"],
                  "recommendations": [
                    {
                      "jobIndex": 0,
                      "matchPercentage": 82,
                      "matchingSkills": ["Java", "Spring Boot"],
                      "missingSkills": ["Kubernetes"],
                      "whyRecommended": "string"
                    }
                  ]
                }
                """.formatted(
                safeText(profile.getName()),
                safeText(profile.getEducation()),
                fallbackText(profile.getTechnicalSkills(), "Not specified"),
                fallbackText(profile.getProgrammingLanguages(), "Not specified"),
                fallbackText(profile.getExperienceLevel(), "Not specified"),
                safeText(profile.getPreferredJobRole()),
                fallbackText(profile.getPreferredLocation(), "Flexible / Any"),
                fallbackText(profile.getExperienceSummary(), "Not provided"),
                fallbackText(profile.getProjects(), "Not provided"),
                fallbackText(profile.getCertifications(), "Not provided"),
                fallbackText(profile.getResumeSummary(), "Not provided"),
                jobsBlock.toString(),
                candidates.size() - 1);
    }

    private AiRecommendationPayload parseAiResponse(String aiJson) {
        try {
            AiRecommendationPayload payload = objectMapper.readValue(aiJson, AiRecommendationPayload.class);
            if (payload == null) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini AI returned an empty recommendation structure.");
            }
            return payload;
        } catch (JacksonException ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Unable to parse structured recommendations from Google Gemini. Please try again.",
                    ex);
        }
    }

    private RecommendationResponse buildGroundedResponse(
            UserProfileRequest profile,
            int totalJobsAnalyzed,
            List<JobListing> candidates,
            AiRecommendationPayload aiPayload) {

        List<RecommendedJob> groundedJobs = new ArrayList<>();
        Set<Integer> seenIndices = new HashSet<>();

        if (aiPayload.getRecommendations() != null) {
            for (AiJobMatch match : aiPayload.getRecommendations()) {
                if (match == null) {
                    continue;
                }
                int idx = match.getJobIndex();
                if (idx < 0 || idx >= candidates.size() || !seenIndices.add(idx)) {
                    continue;
                }

                JobListing realJob = candidates.get(idx);
                int clampedMatch = Math.max(0, Math.min(100, match.getMatchPercentage()));

                groundedJobs.add(new RecommendedJob(
                        safeText(realJob.getTitle()),
                        fallbackText(realJob.getCompanyName(), "Confidential Company"),
                        formatLocation(realJob),
                        realJob.isRemote(),
                        realJob.getJobTypes() != null ? realJob.getJobTypes() : Collections.emptyList(),
                        clampedMatch,
                        cleanList(match.getMatchingSkills()),
                        cleanList(match.getMissingSkills()),
                        fallbackText(match.getWhyRecommended(),
                                "Matches elements of your background and preferred job criteria."),
                        realJob.getUrl()));
            }
        }

        groundedJobs.sort(Comparator.comparingInt(RecommendedJob::getMatchPercentage).reversed());

        boolean hasRelevant = aiPayload.isHasRelevantMatches() && !groundedJobs.isEmpty();
        String statusMessage = aiPayload.getStatusMessage();
        if (groundedJobs.isEmpty()) {
            hasRelevant = false;
            if (isBlank(statusMessage)) {
                statusMessage = "The Arbeitnow API currently does not have closely matching openings for \""
                        + profile.getPreferredJobRole().trim()
                        + "\". Try broadening your location, preferred role, or adding related skills.";
            }
        } else if (isBlank(statusMessage)) {
            statusMessage = hasRelevant
                    ? "Found " + groundedJobs.size() + " AI-matched job opportunities from live Arbeitnow listings."
                    : "Only partial matches were found in the current Arbeitnow job feed.";
        }

        List<String> improvements = cleanList(aiPayload.getProfileImprovements());
        if (improvements.isEmpty()) {
            improvements = List.of(
                    "Build and deploy 1-2 portfolio projects showcasing your core technical stack.",
                    "Tailor your resume keywords to match the exact tools requested in target job descriptions.");
        }

        String summary = fallbackText(aiPayload.getProfileSummary(),
                profile.getName().trim() + " is targeting " + profile.getPreferredJobRole().trim()
                        + " roles with a background in " + profile.getEducation().trim() + ".");

        return new RecommendationResponse(
                profile.getName().trim(),
                summary,
                totalJobsAnalyzed,
                candidates.size(),
                hasRelevant,
                statusMessage,
                improvements,
                groundedJobs);
    }

    private static Set<String> tokenize(String input) {
        if (input == null || input.isBlank()) {
            return Collections.emptySet();
        }
        String[] parts = input.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+");
        Set<String> tokens = new LinkedHashSet<>();
        for (String part : parts) {
            if (part.length() >= 2 && !STOP_WORDS.contains(part)) {
                tokens.add(part);
            }
        }
        return tokens;
    }

    private static String formatLocation(JobListing job) {
        if (job.getLocation() != null && !job.getLocation().isBlank()) {
            return job.getLocation().trim();
        }
        return job.isRemote() ? "Remote" : "Location Not Specified";
    }

    private static List<String> cleanList(List<String> items) {
        if (items == null) {
            return Collections.emptyList();
        }
        return items.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }

    private static String quoteJson(String value) {
        String escaped = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", " ")
                .replace("\n", " ");
        return "\"" + escaped + "\"";
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String safeText(String s) {
        return s == null ? "" : s.trim();
    }

    private static String fallbackText(String s, String fallback) {
        return isBlank(s) ? fallback : s.trim();
    }

    private record ScoredJob(JobListing job, int score) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiRecommendationPayload {
        private String profileSummary;
        private boolean hasRelevantMatches;
        private String statusMessage;
        private List<String> profileImprovements;
        private List<AiJobMatch> recommendations;

        public String getProfileSummary() {
            return profileSummary;
        }

        public void setProfileSummary(String profileSummary) {
            this.profileSummary = profileSummary;
        }

        public boolean isHasRelevantMatches() {
            return hasRelevantMatches;
        }

        public void setHasRelevantMatches(boolean hasRelevantMatches) {
            this.hasRelevantMatches = hasRelevantMatches;
        }

        public String getStatusMessage() {
            return statusMessage;
        }

        public void setStatusMessage(String statusMessage) {
            this.statusMessage = statusMessage;
        }

        public List<String> getProfileImprovements() {
            return profileImprovements;
        }

        public void setProfileImprovements(List<String> profileImprovements) {
            this.profileImprovements = profileImprovements;
        }

        public List<AiJobMatch> getRecommendations() {
            return recommendations;
        }

        public void setRecommendations(List<AiJobMatch> recommendations) {
            this.recommendations = recommendations;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiJobMatch {
        private int jobIndex;
        private int matchPercentage;
        private List<String> matchingSkills;
        private List<String> missingSkills;
        private String whyRecommended;

        public int getJobIndex() {
            return jobIndex;
        }

        public void setJobIndex(int jobIndex) {
            this.jobIndex = jobIndex;
        }

        public int getMatchPercentage() {
            return matchPercentage;
        }

        public void setMatchPercentage(int matchPercentage) {
            this.matchPercentage = matchPercentage;
        }

        public List<String> getMatchingSkills() {
            return matchingSkills;
        }

        public void setMatchingSkills(List<String> matchingSkills) {
            this.matchingSkills = matchingSkills;
        }

        public List<String> getMissingSkills() {
            return missingSkills;
        }

        public void setMissingSkills(List<String> missingSkills) {
            this.missingSkills = missingSkills;
        }

        public String getWhyRecommended() {
            return whyRecommended;
        }

        public void setWhyRecommended(String whyRecommended) {
            this.whyRecommended = whyRecommended;
        }
    }
}

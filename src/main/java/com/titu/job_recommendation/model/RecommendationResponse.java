package com.titu.job_recommendation.model;

import java.util.List;

/**
 * Full response returned to the frontend with AI-powered job recommendations
 * and personalized profile improvement advice.
 */
public class RecommendationResponse {

    private String candidateName;
    private String profileSummary;
    private int totalJobsAnalyzed;
    private int candidateJobsEvaluated;
    private boolean hasRelevantMatches;
    private String statusMessage;
    private List<String> profileImprovements;
    private List<RecommendedJob> recommendedJobs;

    public RecommendationResponse() {
    }

    public RecommendationResponse(
            String candidateName,
            String profileSummary,
            int totalJobsAnalyzed,
            int candidateJobsEvaluated,
            boolean hasRelevantMatches,
            String statusMessage,
            List<String> profileImprovements,
            List<RecommendedJob> recommendedJobs) {
        this.candidateName = candidateName;
        this.profileSummary = profileSummary;
        this.totalJobsAnalyzed = totalJobsAnalyzed;
        this.candidateJobsEvaluated = candidateJobsEvaluated;
        this.hasRelevantMatches = hasRelevantMatches;
        this.statusMessage = statusMessage;
        this.profileImprovements = profileImprovements;
        this.recommendedJobs = recommendedJobs;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getProfileSummary() {
        return profileSummary;
    }

    public void setProfileSummary(String profileSummary) {
        this.profileSummary = profileSummary;
    }

    public int getTotalJobsAnalyzed() {
        return totalJobsAnalyzed;
    }

    public void setTotalJobsAnalyzed(int totalJobsAnalyzed) {
        this.totalJobsAnalyzed = totalJobsAnalyzed;
    }

    public int getCandidateJobsEvaluated() {
        return candidateJobsEvaluated;
    }

    public void setCandidateJobsEvaluated(int candidateJobsEvaluated) {
        this.candidateJobsEvaluated = candidateJobsEvaluated;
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

    public List<RecommendedJob> getRecommendedJobs() {
        return recommendedJobs;
    }

    public void setRecommendedJobs(List<RecommendedJob> recommendedJobs) {
        this.recommendedJobs = recommendedJobs;
    }
}

package com.titu.job_recommendation.model;

import java.util.List;

/**
 * Represents a single AI-evaluated job recommendation grounded in real Arbeitnow data.
 */
public class RecommendedJob {

    private String title;
    private String company;
    private String location;
    private boolean remote;
    private List<String> jobTypes;
    private int matchPercentage;
    private List<String> matchingSkills;
    private List<String> missingSkills;
    private String whyRecommended;
    private String applyUrl;

    public RecommendedJob() {
    }

    public RecommendedJob(
            String title,
            String company,
            String location,
            boolean remote,
            List<String> jobTypes,
            int matchPercentage,
            List<String> matchingSkills,
            List<String> missingSkills,
            String whyRecommended,
            String applyUrl) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.remote = remote;
        this.jobTypes = jobTypes;
        this.matchPercentage = matchPercentage;
        this.matchingSkills = matchingSkills;
        this.missingSkills = missingSkills;
        this.whyRecommended = whyRecommended;
        this.applyUrl = applyUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isRemote() {
        return remote;
    }

    public void setRemote(boolean remote) {
        this.remote = remote;
    }

    public List<String> getJobTypes() {
        return jobTypes;
    }

    public void setJobTypes(List<String> jobTypes) {
        this.jobTypes = jobTypes;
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

    public String getApplyUrl() {
        return applyUrl;
    }

    public void setApplyUrl(String applyUrl) {
        this.applyUrl = applyUrl;
    }
}

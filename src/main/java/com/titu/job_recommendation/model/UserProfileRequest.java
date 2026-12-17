package com.titu.job_recommendation.model;

/**
 * Request payload containing the user's profile and job preferences.
 */
public class UserProfileRequest {

    private String name;
    private String education;
    private String technicalSkills;
    private String programmingLanguages;
    private String experienceLevel;
    private String preferredJobRole;
    private String preferredLocation;
    private String experienceSummary;
    private String projects;
    private String certifications;
    private String resumeSummary;

    public UserProfileRequest() {
    }

    public UserProfileRequest(
            String name,
            String education,
            String technicalSkills,
            String programmingLanguages,
            String experienceLevel,
            String preferredJobRole,
            String preferredLocation) {
        this.name = name;
        this.education = education;
        this.technicalSkills = technicalSkills;
        this.programmingLanguages = programmingLanguages;
        this.experienceLevel = experienceLevel;
        this.preferredJobRole = preferredJobRole;
        this.preferredLocation = preferredLocation;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(String technicalSkills) {
        this.technicalSkills = technicalSkills;
    }

    public String getProgrammingLanguages() {
        return programmingLanguages;
    }

    public void setProgrammingLanguages(String programmingLanguages) {
        this.programmingLanguages = programmingLanguages;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getPreferredJobRole() {
        return preferredJobRole;
    }

    public void setPreferredJobRole(String preferredJobRole) {
        this.preferredJobRole = preferredJobRole;
    }

    public String getPreferredLocation() {
        return preferredLocation;
    }

    public void setPreferredLocation(String preferredLocation) {
        this.preferredLocation = preferredLocation;
    }

    public String getExperienceSummary() {
        return experienceSummary;
    }

    public void setExperienceSummary(String experienceSummary) {
        this.experienceSummary = experienceSummary;
    }

    public String getProjects() {
        return projects;
    }

    public void setProjects(String projects) {
        this.projects = projects;
    }

    public String getCertifications() {
        return certifications;
    }

    public void setCertifications(String certifications) {
        this.certifications = certifications;
    }

    public String getResumeSummary() {
        return resumeSummary;
    }

    public void setResumeSummary(String resumeSummary) {
        this.resumeSummary = resumeSummary;
    }
}

package com.titu.job_recommendation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Stores metadata and parsed structured resume details owned by a UserAccount.
 */
@Entity
@Table(name = "resume_documents")
public class ResumeDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "content_type", nullable = false, length = 150)
    private String contentType;

    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @Column(name = "extracted_name", length = 120)
    private String extractedName;

    @Column(name = "extracted_email", length = 180)
    private String extractedEmail;

    @Column(name = "extracted_education", length = 300)
    private String extractedEducation;

    @Column(name = "extracted_skills", length = 2000)
    private String extractedSkills;

    @Column(name = "extracted_programming_languages", length = 1000)
    private String extractedProgrammingLanguages;

    @Column(name = "extracted_experience_level", length = 120)
    private String extractedExperienceLevel;

    @Column(name = "extracted_preferred_role", length = 180)
    private String extractedPreferredRole;

    @Column(name = "extracted_experience", length = 4000)
    private String extractedExperience;

    @Column(name = "extracted_projects", length = 4000)
    private String extractedProjects;

    @Column(name = "extracted_certifications", length = 2000)
    private String extractedCertifications;

    @Column(name = "extracted_summary", length = 2000)
    private String extractedSummary;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    public ResumeDocument() {
    }

    @PrePersist
    void onUpload() {
        if (this.uploadedAt == null) {
            this.uploadedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public UserAccount getUser() {
        return user;
    }

    public void setUser(UserAccount user) {
        this.user = user;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getExtractedName() {
        return extractedName;
    }

    public void setExtractedName(String extractedName) {
        this.extractedName = extractedName;
    }

    public String getExtractedEmail() {
        return extractedEmail;
    }

    public void setExtractedEmail(String extractedEmail) {
        this.extractedEmail = extractedEmail;
    }

    public String getExtractedEducation() {
        return extractedEducation;
    }

    public void setExtractedEducation(String extractedEducation) {
        this.extractedEducation = extractedEducation;
    }

    public String getExtractedSkills() {
        return extractedSkills;
    }

    public void setExtractedSkills(String extractedSkills) {
        this.extractedSkills = extractedSkills;
    }

    public String getExtractedProgrammingLanguages() {
        return extractedProgrammingLanguages;
    }

    public void setExtractedProgrammingLanguages(String extractedProgrammingLanguages) {
        this.extractedProgrammingLanguages = extractedProgrammingLanguages;
    }

    public String getExtractedExperienceLevel() {
        return extractedExperienceLevel;
    }

    public void setExtractedExperienceLevel(String extractedExperienceLevel) {
        this.extractedExperienceLevel = extractedExperienceLevel;
    }

    public String getExtractedPreferredRole() {
        return extractedPreferredRole;
    }

    public void setExtractedPreferredRole(String extractedPreferredRole) {
        this.extractedPreferredRole = extractedPreferredRole;
    }

    public String getExtractedExperience() {
        return extractedExperience;
    }

    public void setExtractedExperience(String extractedExperience) {
        this.extractedExperience = extractedExperience;
    }

    public String getExtractedProjects() {
        return extractedProjects;
    }

    public void setExtractedProjects(String extractedProjects) {
        this.extractedProjects = extractedProjects;
    }

    public String getExtractedCertifications() {
        return extractedCertifications;
    }

    public void setExtractedCertifications(String extractedCertifications) {
        this.extractedCertifications = extractedCertifications;
    }

    public String getExtractedSummary() {
        return extractedSummary;
    }

    public void setExtractedSummary(String extractedSummary) {
        this.extractedSummary = extractedSummary;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}

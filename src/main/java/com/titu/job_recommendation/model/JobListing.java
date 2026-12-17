package com.titu.job_recommendation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Represents a single real job listing returned by the Arbeitnow Public Job API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class JobListing {

    private String slug;

    @JsonProperty("company_name")
    private String companyName;

    private String title;
    private String description;
    private boolean remote;
    private String url;
    private List<String> tags;

    @JsonProperty("job_types")
    private List<String> jobTypes;

    private String location;

    @JsonProperty("created_at")
    private Long createdAt;

    public JobListing() {
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isRemote() {
        return remote;
    }

    public void setRemote(boolean remote) {
        this.remote = remote;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getJobTypes() {
        return jobTypes;
    }

    public void setJobTypes(List<String> jobTypes) {
        this.jobTypes = jobTypes;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Converts the HTML job description into normalized plain text for AI evaluation.
     */
    public String plainTextDescription() {
        if (description == null || description.isBlank()) {
            return "";
        }
        String text = description
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(p|li|div|h[1-6])>", "\n")
                .replaceAll("<[^>]+>", " ")
                .replace("&amp;", "&")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replaceAll("[ \\t\\r\\n]+", " ")
                .trim();
        return text;
    }
}

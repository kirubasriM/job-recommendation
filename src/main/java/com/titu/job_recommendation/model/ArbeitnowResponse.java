package com.titu.job_recommendation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Wrapper for the Arbeitnow Job Board API response payload.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ArbeitnowResponse {

    private List<JobListing> data;

    public ArbeitnowResponse() {
    }

    public List<JobListing> getData() {
        return data;
    }

    public void setData(List<JobListing> data) {
        this.data = data;
    }
}

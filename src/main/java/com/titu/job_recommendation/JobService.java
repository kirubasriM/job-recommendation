package com.titu.job_recommendation;

import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.ArbeitnowResponse;
import com.titu.job_recommendation.model.JobListing;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Fetches and parses live job listings from the Arbeitnow Public Job API.
 */
@Service
public class JobService {

    private static final String ARBEITNOW_API_URL = "https://www.arbeitnow.com/api/job-board-api";
    private static final Duration CACHE_TTL = Duration.ofMinutes(3);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    private volatile List<JobListing> cachedJobs = Collections.emptyList();
    private volatile Instant lastFetchedAt = Instant.EPOCH;

    public JobService(ObjectMapper objectMapper) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    /**
     * Fetches the raw JSON payload from the Arbeitnow Public Job API.
     */
    public String getJobs() {
        try {
            String response = restClient.get()
                    .uri(ARBEITNOW_API_URL)
                    .retrieve()
                    .body(String.class);

            if (response == null || response.isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Arbeitnow Job API returned an empty response.");
            }
            return response;
        } catch (RestClientException ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Unable to fetch live jobs from Arbeitnow API right now. Please try again shortly.",
                    ex);
        }
    }

    /**
     * Returns parsed job listings from Arbeitnow, using a short in-memory cache
     * to avoid excessive external calls during consecutive searches.
     */
    public synchronized List<JobListing> fetchJobListings() {
        if (!cachedJobs.isEmpty() && Instant.now().isBefore(lastFetchedAt.plus(CACHE_TTL))) {
            return cachedJobs;
        }

        String rawJson = getJobs();
        try {
            ArbeitnowResponse parsed = objectMapper.readValue(rawJson, ArbeitnowResponse.class);
            if (parsed == null || parsed.getData() == null) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Arbeitnow Job API returned an unexpected payload structure.");
            }

            List<JobListing> validJobs = parsed.getData().stream()
                    .filter(job -> job.getTitle() != null && !job.getTitle().isBlank()
                            && job.getUrl() != null && !job.getUrl().isBlank())
                    .toList();

            cachedJobs = validJobs;
            lastFetchedAt = Instant.now();
            return validJobs;
        } catch (JacksonException ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Failed to parse job listings returned by Arbeitnow API.",
                    ex);
        }
    }
}
package com.titu.job_recommendation;

import com.titu.job_recommendation.model.JobListing;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes Arbeitnow job feed and service health endpoints.
 */
@RestController
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping(value = "/api/jobs", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getJobs() {
        return jobService.getJobs();
    }

    @GetMapping("/api/jobs/listings")
    public List<JobListing> getParsedJobListings(
            @RequestParam(defaultValue = "20") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return jobService.fetchJobListings().stream()
                .limit(safeLimit)
                .toList();
    }
}
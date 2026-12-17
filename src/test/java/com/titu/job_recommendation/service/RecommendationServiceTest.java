package com.titu.job_recommendation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.titu.job_recommendation.JobService;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.JobListing;
import com.titu.job_recommendation.model.RecommendationResponse;
import com.titu.job_recommendation.model.UserProfileRequest;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class RecommendationServiceTest {

    private JobService jobService;
    private GeminiService geminiService;
    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        jobService = mock(JobService.class);
        geminiService = mock(GeminiService.class);
        ObjectMapper objectMapper = JsonMapper.builder().build();
        recommendationService = new RecommendationService(jobService, geminiService, objectMapper);
    }

    @Test
    void recommendJobsGroundsResultsInRealListingsAndSortsByMatch() {
        JobListing javaJob = createJob(
                "Java Backend Developer",
                "Acme Cloud GmbH",
                "Berlin",
                true,
                "https://www.arbeitnow.com/jobs/acme-java",
                List.of("Java", "Spring Boot", "Docker"),
                "<p>We need a Java &amp; Spring Boot developer with Kubernetes experience.</p>");

        JobListing salesJob = createJob(
                "Enterprise Sales Manager",
                "SalesCorp",
                "Munich",
                false,
                "https://www.arbeitnow.com/jobs/salescorp",
                List.of("Sales"),
                "<p>B2B enterprise software sales.</p>");

        when(jobService.fetchJobListings()).thenReturn(List.of(salesJob, javaJob));
        when(geminiService.generateJson(anyString())).thenReturn("""
                {
                  "profileSummary": "Strong Java backend candidate.",
                  "hasRelevantMatches": true,
                  "statusMessage": "Found strong engineering matches.",
                  "profileImprovements": ["Learn Kubernetes basics", "Add CI/CD portfolio project"],
                  "recommendations": [
                    {
                      "jobIndex": 1,
                      "matchPercentage": 45,
                      "matchingSkills": ["Communication"],
                      "missingSkills": ["B2B Sales"],
                      "whyRecommended": "Partial transferable skills."
                    },
                    {
                      "jobIndex": 0,
                      "matchPercentage": 115,
                      "matchingSkills": ["Java", "Spring Boot"],
                      "missingSkills": ["Kubernetes"],
                      "whyRecommended": "Direct match for your Java and Spring Boot background."
                    },
                    {
                      "jobIndex": 99,
                      "matchPercentage": 95,
                      "matchingSkills": ["Fake"],
                      "missingSkills": [],
                      "whyRecommended": "Out-of-bounds index should be ignored."
                    }
                  ]
                }
                """);

        UserProfileRequest profile = new UserProfileRequest(
                "Priya",
                "B.Tech CSE",
                "Spring Boot, Docker",
                "Java, SQL",
                "Junior",
                "Java Backend Developer",
                "Remote");

        RecommendationResponse response = recommendationService.recommendJobs(profile);

        assertEquals("Priya", response.getCandidateName());
        assertEquals(2, response.getTotalJobsAnalyzed());
        assertTrue(response.isHasRelevantMatches());
        assertEquals(2, response.getRecommendedJobs().size());

        // Candidate shortlist puts javaJob at index 0; matchPercentage 115 clamped to 100
        assertEquals("Java Backend Developer", response.getRecommendedJobs().get(0).getTitle());
        assertEquals("Acme Cloud GmbH", response.getRecommendedJobs().get(0).getCompany());
        assertEquals("https://www.arbeitnow.com/jobs/acme-java", response.getRecommendedJobs().get(0).getApplyUrl());
        assertEquals(100, response.getRecommendedJobs().get(0).getMatchPercentage());
        assertEquals(List.of("Kubernetes"), response.getRecommendedJobs().get(0).getMissingSkills());
    }

    @Test
    void recommendJobsRejectsMissingRequiredFields() {
        UserProfileRequest invalid = new UserProfileRequest(
                "",
                "B.Tech",
                "Java",
                "Java",
                "Junior",
                "Backend Developer",
                "Remote");

        ApiException ex = assertThrows(ApiException.class, () -> recommendationService.recommendJobs(invalid));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void recommendJobsHandlesEmptyArbeitnowFeedGracefully() {
        when(jobService.fetchJobListings()).thenReturn(Collections.emptyList());

        UserProfileRequest profile = new UserProfileRequest(
                "Alex",
                "B.Sc CS",
                "Spring Boot",
                "Java",
                "Entry-Level",
                "Software Engineer",
                "Remote");

        RecommendationResponse response = recommendationService.recommendJobs(profile);

        assertFalse(response.isHasRelevantMatches());
        assertEquals(0, response.getTotalJobsAnalyzed());
        assertTrue(response.getRecommendedJobs().isEmpty());
    }

    @Test
    void recommendJobsForwardsAllSelectedPreferencesToGeminiPromptAndPrioritizesWorkFromHome() {
        JobListing onSiteRole = createJob(
                "Python Developer",
                "LocalCorp",
                "Berlin",
                false,
                "https://www.arbeitnow.com/jobs/local-python",
                List.of("Python"),
                "<p>Python developer onsite.</p>");

        JobListing wfhRole = createJob(
                "Python Developer",
                "RemoteAI",
                "Chennai",
                true,
                "https://www.arbeitnow.com/jobs/remote-python",
                List.of("Python", "SQL"),
                "<p>Entry-level Python Developer working from home.</p>");

        when(jobService.fetchJobListings()).thenReturn(List.of(onSiteRole, wfhRole));

        var promptCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        when(geminiService.generateJson(promptCaptor.capture())).thenReturn("""
                {
                  "profileSummary": "Entry-level Python developer.",
                  "hasRelevantMatches": true,
                  "statusMessage": "Found matching remote Python role.",
                  "profileImprovements": ["Build REST API projects"],
                  "recommendations": [
                    {
                      "jobIndex": 0,
                      "matchPercentage": 90,
                      "matchingSkills": ["Python", "SQL"],
                      "missingSkills": ["Docker"],
                      "whyRecommended": "Matches Python, SQL, Entry-Level and Work From Home."
                    }
                  ]
                }
                """);

        UserProfileRequest profile = new UserProfileRequest(
                "Karthik",
                "B.Tech Artificial Intelligence and Machine Learning",
                "Python, SQL, Pandas",
                "Python, SQL, TypeScript",
                "Entry-Level / Fresher (0–1 years)",
                "Python Developer",
                "Work From Home");

        RecommendationResponse response = recommendationService.recommendJobs(profile);

        String sentPrompt = promptCaptor.getValue();
        assertTrue(sentPrompt.contains("B.Tech Artificial Intelligence and Machine Learning"));
        assertTrue(sentPrompt.contains("Python, SQL, TypeScript"));
        assertTrue(sentPrompt.contains("Entry-Level / Fresher (0–1 years)"));
        assertTrue(sentPrompt.contains("Preferred Job Role: Python Developer"));
        assertTrue(sentPrompt.contains("Preferred Location: Work From Home"));

        // Work From Home remote job is shortlisted first at jobIndex 0
        assertEquals(1, response.getRecommendedJobs().size());
        assertEquals("https://www.arbeitnow.com/jobs/remote-python", response.getRecommendedJobs().get(0).getApplyUrl());
    }

    private static JobListing createJob(
            String title,
            String company,
            String location,
            boolean remote,
            String url,
            List<String> tags,
            String description) {
        JobListing job = new JobListing();
        job.setTitle(title);
        job.setCompanyName(company);
        job.setLocation(location);
        job.setRemote(remote);
        job.setUrl(url);
        job.setTags(tags);
        job.setJobTypes(List.of("Full Time"));
        job.setDescription(description);
        job.setCreatedAt(1797485428L);
        return job;
    }
}

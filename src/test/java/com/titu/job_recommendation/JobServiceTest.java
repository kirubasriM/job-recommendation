package com.titu.job_recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import com.titu.job_recommendation.model.JobListing;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class JobServiceTest {

    @Test
    void fetchJobListingsParsesArbeitnowPayloadAndStripsHtml() {
        JobService spyService = spy(new JobService(JsonMapper.builder().build()));
        String samplePayload = """
                {
                  "data": [
                    {
                      "slug": "java-engineer-1",
                      "company_name": "CloudWorks",
                      "title": "Java Engineer",
                      "description": "<p>Build <strong>Spring Boot</strong> APIs &amp; microservices.</p>",
                      "remote": true,
                      "url": "https://www.arbeitnow.com/jobs/cloudworks-java",
                      "tags": ["Java", "Backend"],
                      "job_types": ["Full Time"],
                      "location": "Berlin",
                      "created_at": 1797485428
                    },
                    {
                      "slug": "invalid-empty",
                      "company_name": "NoUrl",
                      "title": "",
                      "url": ""
                    }
                  ]
                }
                """;
        doReturn(samplePayload).when(spyService).getJobs();

        List<JobListing> jobs = spyService.fetchJobListings();

        assertEquals(1, jobs.size());
        JobListing job = jobs.get(0);
        assertEquals("Java Engineer", job.getTitle());
        assertEquals("CloudWorks", job.getCompanyName());
        assertTrue(job.isRemote());
        assertEquals("Build Spring Boot APIs & microservices.", job.plainTextDescription());
    }
}

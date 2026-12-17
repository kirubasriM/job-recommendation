package com.titu.job_recommendation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.titu.job_recommendation.config.CorsConfig;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.RecommendationResponse;
import com.titu.job_recommendation.model.RecommendedJob;
import com.titu.job_recommendation.security.BearerTokenAuthFilter;
import com.titu.job_recommendation.security.SecurityConfig;
import com.titu.job_recommendation.service.RecommendationService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RecommendationController.class)
@Import({CorsConfig.class, SecurityConfig.class, BearerTokenAuthFilter.class})
class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecommendationService recommendationService;

    @Test
    void postRecommendationsReturnsStructuredJson() throws Exception {
        RecommendedJob job = new RecommendedJob(
                "Java Developer",
                "Tech GmbH",
                "Berlin",
                true,
                List.of("Full Time"),
                88,
                List.of("Java", "Spring Boot"),
                List.of("Kubernetes"),
                "Strong backend skill alignment.",
                "https://www.arbeitnow.com/jobs/tech-java");

        RecommendationResponse mockResponse = new RecommendationResponse(
                "Priya",
                "Solid backend foundation.",
                300,
                20,
                true,
                "Found 1 AI-matched job opportunity.",
                List.of("Explore Kubernetes deployments."),
                List.of(job));

        when(recommendationService.recommendJobs(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/recommendations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Priya",
                                  "education": "B.Tech CSE",
                                  "technicalSkills": "Spring Boot, Docker",
                                  "programmingLanguages": "Java",
                                  "experienceLevel": "Junior",
                                  "preferredJobRole": "Java Developer",
                                  "preferredLocation": "Remote"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateName").value("Priya"))
                .andExpect(jsonPath("$.hasRelevantMatches").value(true))
                .andExpect(jsonPath("$.recommendedJobs[0].title").value("Java Developer"))
                .andExpect(jsonPath("$.recommendedJobs[0].matchPercentage").value(88))
                .andExpect(jsonPath("$.recommendedJobs[0].applyUrl").value("https://www.arbeitnow.com/jobs/tech-java"));
    }

    @Test
    void postRecommendationsMapsApiExceptionToErrorJson() throws Exception {
        when(recommendationService.recommendJobs(any()))
                .thenThrow(new ApiException(HttpStatus.BAD_REQUEST, "Please enter your name."));

        mockMvc.perform(post("/api/recommendations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Please enter your name."));
    }

    @Test
    void corsPreflightAllowsVercelOrigin() throws Exception {
        mockMvc.perform(options("/api/recommendations")
                        .header(HttpHeaders.ORIGIN, "https://careerai-app.vercel.app")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://careerai-app.vercel.app"));
    }

    @Test
    void postRecommendationsWithTrailingSlashReturnsStructuredJson() throws Exception {
        RecommendationResponse mockResponse = new RecommendationResponse(
                "Priya",
                "Solid backend foundation.",
                100,
                10,
                false,
                "No direct matches.",
                List.of("Add Spring Cloud."),
                List.of());

        when(recommendationService.recommendJobs(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/recommendations/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Priya",
                                  "education": "B.Tech CSE",
                                  "technicalSkills": "Spring Boot",
                                  "programmingLanguages": "Java",
                                  "experienceLevel": "Junior",
                                  "preferredJobRole": "Java Developer",
                                  "preferredLocation": "Remote"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateName").value("Priya"));
    }

    @Test
    void getRecommendationsReturnsMethodNotAllowedJson() throws Exception {
        mockMvc.perform(get("/api/recommendations"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void unknownEndpointReturnsNotFoundJson() throws Exception {
        mockMvc.perform(post("/api/does-not-exist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}

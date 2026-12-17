package com.titu.job_recommendation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.titu.job_recommendation.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class GeminiServiceTest {

    @Test
    void missingApiKeyThrowsServiceUnavailable() {
        GeminiService service = new GeminiService(() -> "");
        ApiException ex = assertThrows(ApiException.class, () -> service.generateText("hello"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        assertTrue(ex.getMessage().contains("GOOGLE_API_KEY"));
    }

    @Test
    void stripMarkdownFencesRemovesJsonCodeBlock() {
        String fenced = """
                ```json
                {"hasRelevantMatches": true}
                ```""";
        assertEquals("{\"hasRelevantMatches\": true}", GeminiService.stripMarkdownFences(fenced));
    }
}

package com.titu.job_recommendation.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.titu.job_recommendation.exception.ApiException;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Wrapper around the Google Gemini Java SDK reading the API key exclusively
 * from the GOOGLE_API_KEY environment variable.
 */
@Service
public class GeminiService {

    public static final String MODEL_NAME = "gemini-3.5-flash-lite";

    private final Supplier<String> apiKeySupplier;
    private volatile Client cachedClient;
    private volatile String cachedKey;

    @Autowired
    public GeminiService() {
        this(() -> System.getenv("GOOGLE_API_KEY"));
    }

    GeminiService(Supplier<String> apiKeySupplier) {
        this.apiKeySupplier = apiKeySupplier;
    }

    /**
     * Generates a plain-text response using the configured Gemini model.
     */
    public String generateText(String prompt) {
        return callGemini(prompt, null);
    }

    /**
     * Generates a structured JSON response using Gemini JSON mode and strips
     * any accidental markdown code fences.
     */
    public String generateJson(String prompt) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .temperature(0.2f)
                .responseMimeType("application/json")
                .build();

        String raw = callGemini(prompt, config);
        return stripMarkdownFences(raw);
    }

    private String callGemini(String prompt, GenerateContentConfig config) {
        Client client = getOrCreateClient();
        try {
            GenerateContentResponse response = client.models.generateContent(MODEL_NAME, prompt, config);
            String text = response != null ? response.text() : null;
            if (text == null || text.isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Google Gemini returned an empty response. Please try again.");
            }
            return text.trim();
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Google Gemini request failed: " + ex.getMessage(),
                    ex);
        }
    }

    private Client getOrCreateClient() {
        String apiKey = apiKeySupplier.get();
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "GOOGLE_API_KEY environment variable is not set. Please set GOOGLE_API_KEY and restart the server.");
        }

        if (cachedClient == null || !apiKey.equals(cachedKey)) {
            synchronized (this) {
                if (cachedClient == null || !apiKey.equals(cachedKey)) {
                    cachedClient = Client.builder().apiKey(apiKey.trim()).build();
                    cachedKey = apiKey;
                }
            }
        }
        return cachedClient;
    }

    static String stripMarkdownFences(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}

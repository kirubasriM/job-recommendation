package com.titu.job_recommendation;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.titu.job_recommendation.model.JobListing;
import com.titu.job_recommendation.service.GeminiService;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class CareerAiAuthProfileResumeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GeminiService geminiService;

    @MockitoBean
    private JobService jobService;

    @Test
    void signupValidationLoginAndLogoutLifecycleWorks() throws Exception {
        // Weak password rejected
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice Dev","email":"alice@example.com","password":"short"}
                                """))
                .andExpect(status().isBadRequest());

        // Invalid email rejected
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice Dev","email":"not-an-email","password":"Password123"}
                                """))
                .andExpect(status().isBadRequest());

        // Valid signup succeeds and never exposes passwordHash
        MvcResult signupResult = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice Dev","email":"Alice@Example.com","password":"Password123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("alice@example.com"))
                .andExpect(jsonPath("$.profile.fullName").value("Alice Dev"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn();

        String signupBody = signupResult.getResponse().getContentAsString();
        JsonNode signupJson = objectMapper.readTree(signupBody);
        String token = signupJson.get("token").asText();

        // Duplicate email returns 409 Conflict
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice Two","email":"alice@example.com","password":"Password123"}
                                """))
                .andExpect(status().isConflict());

        // Wrong password returns 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alice@example.com","password":"WrongPassword1"}
                                """))
                .andExpect(status().isUnauthorized());

        // Protected endpoint succeeds with Bearer token
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        // Logout revokes token
        mockMvc.perform(post("/api/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void persistentProfileAndPerUserAuthorizationIsolation() throws Exception {
        // Unauthenticated requests blocked with 401
        mockMvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Nobody"}
                                """))
                .andExpect(status().isUnauthorized());

        String tokenA = signUpAndGetToken("User Alpha", "alpha@example.com", "AlphaPass123");
        String tokenB = signUpAndGetToken("User Beta", "beta@example.com", "BetaPass123");

        // User A saves full profile
        mockMvc.perform(put("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "User Alpha",
                                  "email": "alpha@example.com",
                                  "education": "B.Tech Computer Science",
                                  "technicalSkills": "Java, Spring Boot, PostgreSQL",
                                  "programmingLanguages": "Java, SQL",
                                  "experienceLevel": "Junior (1–3 years)",
                                  "preferredJobRole": "Java Developer",
                                  "preferredLocation": "Bangalore",
                                  "experienceSummary": "Backend Engineer Intern at FinTech Corp",
                                  "projects": "CareerAI Recommendation Platform",
                                  "certifications": "Oracle Java SE Developer"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredJobRole").value("Java Developer"))
                .andExpect(jsonPath("$.projects").value("CareerAI Recommendation Platform"));

        // Logging in again loads User A's saved profile automatically
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alpha@example.com","password":"AlphaPass123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.education").value("B.Tech Computer Science"))
                .andExpect(jsonPath("$.profile.technicalSkills").value("Java, Spring Boot, PostgreSQL"));

        // User B can ONLY access User B's own isolated profile
        mockMvc.perform(get("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("User Beta"))
                .andExpect(jsonPath("$.preferredJobRole").value(not("Java Developer")));
    }

    @Test
    void resumeUploadSupportsPdfDocxRejectsInvalidFilesAndEnrichesAi() throws Exception {
        // Unauthenticated upload blocked
        MockMultipartFile samplePdf = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                createTestPdfBytes(
                        "Priya Raman",
                        "priya.raman@example.com",
                        "B.Tech Artificial Intelligence and Machine Learning",
                        "Skills: Java, Python, Spring Boot, Docker, PostgreSQL",
                        "Experience",
                        "Software Engineering Intern at CloudLabs",
                        "Projects",
                        "AI Resume Matcher using Spring Boot",
                        "Certifications",
                        "AWS Certified Cloud Practitioner"));

        mockMvc.perform(multipart("/api/resume/upload").file(samplePdf))
                .andExpect(status().isUnauthorized());

        String tokenPriya = signUpAndGetToken("Priya Raman", "priya.raman@example.com", "PriyaPass123");
        String tokenOther = signUpAndGetToken("Other User", "other@example.com", "OtherPass123");

        // Reject unsupported file type
        MockMultipartFile textFile = new MockMultipartFile(
                "file", "malware.exe", "application/octet-stream", "MZfake".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/resume/upload")
                        .file(textFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya))
                .andExpect(status().isBadRequest());

        // Reject spoofed .pdf with non-PDF magic bytes
        MockMultipartFile spoofedPdf = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "<html>not a pdf</html>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/resume/upload")
                        .file(spoofedPdf)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya))
                .andExpect(status().isBadRequest());

        // Mock Gemini extraction JSON (and fallback works even if Gemini returns partial)
        when(geminiService.generateJson(anyString())).thenAnswer(invocation -> {
            String prompt = invocation.getArgument(0, String.class);
            if (prompt != null && prompt.contains("RESUME TEXT")) {
                return """
                        {
                          "name": "Priya Raman",
                          "email": "priya.raman@example.com",
                          "education": "B.Tech Artificial Intelligence and Machine Learning",
                          "skills": ["Java", "Python", "Spring Boot", "Docker", "PostgreSQL"],
                          "programmingLanguages": ["Java", "Python"],
                          "experienceLevel": "Internship / Student",
                          "preferredJobRole": "Java Developer",
                          "experience": "Software Engineering Intern at CloudLabs",
                          "projects": "AI Resume Matcher using Spring Boot",
                          "certifications": "AWS Certified Cloud Practitioner",
                          "summary": "AI & ML graduate experienced with Java, Spring Boot, and Docker."
                        }
                        """;
            }
            return """
                    {
                      "profileSummary": "Strong Java backend candidate.",
                      "hasRelevantMatches": true,
                      "statusMessage": "Matched 1 live job.",
                      "profileImprovements": ["Add Kubernetes hands-on demos."],
                      "recommendations": [
                        {
                          "jobIndex": 0,
                          "matchPercentage": 91,
                          "matchingSkills": ["Java", "Spring Boot"],
                          "missingSkills": [],
                          "whyRecommended": "Your Spring Boot project and AWS certification match this role."
                        }
                      ]
                    }
                    """;
        });

        // Upload valid PDF
        mockMvc.perform(multipart("/api/resume/upload")
                        .file(samplePdf)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("resume.pdf"))
                .andExpect(jsonPath("$.extractedName").value("Priya Raman"))
                .andExpect(jsonPath("$.extractedSkills", containsString("Spring Boot")))
                .andExpect(jsonPath("$.extractedProjects", containsString("AI Resume Matcher")))
                .andExpect(jsonPath("$.extractedCertifications", containsString("AWS Certified Cloud Practitioner")));

        // Other user cannot see Priya's uploaded resume
        mockMvc.perform(get("/api/resume/latest")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOther))
                .andExpect(status().isNoContent());

        // Upload valid DOCX (testing fallback extraction when Gemini isn't mocked for this text or returns same)
        MockMultipartFile sampleDocx = new MockMultipartFile(
                "file",
                "priya-cv.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                createTestDocxBytes(
                        "Priya Raman",
                        "priya.raman@example.com",
                        "B.Tech Computer Science",
                        "Technical Skills: Java, Spring Boot, React, MySQL, Git",
                        "Projects",
                        "Distributed Job Board API"));

        mockMvc.perform(multipart("/api/resume/upload")
                        .file(sampleDocx)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("priya-cv.docx"))
                .andExpect(jsonPath("$.extractedSkills", containsString("Java")));

        // Save reviewed profile and verify personalized recommendations use saved resume fields
        mockMvc.perform(put("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Priya Raman",
                                  "email": "priya.raman@example.com",
                                  "education": "B.Tech Computer Science",
                                  "technicalSkills": "Java, Spring Boot, React, MySQL",
                                  "programmingLanguages": "Java",
                                  "experienceLevel": "Entry-Level / Fresher (0–1 years)",
                                  "preferredJobRole": "Java Developer",
                                  "preferredLocation": "Remote",
                                  "experienceSummary": "Backend Intern at CloudLabs",
                                  "projects": "Distributed Job Board API",
                                  "certifications": "AWS Certified Cloud Practitioner",
                                  "resumeSummary": "CS graduate specializing in Java microservices."
                                }
                                """))
                .andExpect(status().isOk());

        JobListing liveJob = new JobListing();
        liveJob.setSlug("java-dev-1");
        liveJob.setCompanyName("Tech GmbH");
        liveJob.setTitle("Java Developer");
        liveJob.setDescription("Build Spring Boot APIs and AWS services.");
        liveJob.setRemote(true);
        liveJob.setUrl("https://www.arbeitnow.com/jobs/java-dev-1");
        liveJob.setTags(List.of("Java", "Spring Boot"));
        liveJob.setJobTypes(List.of("Full Time"));
        liveJob.setLocation("Remote");
        liveJob.setCreatedAt(1700000000L);
        when(jobService.fetchJobListings()).thenReturn(List.of(liveJob));

        mockMvc.perform(post("/api/recommendations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPriya)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateName").value("Priya Raman"))
                .andExpect(jsonPath("$.recommendedJobs[0].matchPercentage").value(91));

        verify(geminiService).generateJson(argThat((String prompt) ->
                prompt != null
                        && prompt.contains("Distributed Job Board API")
                        && prompt.contains("AWS Certified Cloud Practitioner")));
    }

    private String signUpAndGetToken(String name, String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                new com.titu.job_recommendation.model.SignupRequest(name, email, password));
        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private static byte[] createTestPdfBytes(String... lines) throws Exception {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                content.setLeading(14.5f);
                content.newLineAtOffset(50, 740);
                for (String line : lines) {
                    content.showText(line);
                    content.newLine();
                }
                content.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }

    private static byte[] createTestDocxBytes(String... lines) throws Exception {
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (String line : lines) {
                XWPFParagraph paragraph = doc.createParagraph();
                paragraph.createRun().setText(line);
            }
            doc.write(out);
            return out.toByteArray();
        }
    }
}

package com.titu.job_recommendation.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.titu.job_recommendation.entity.ResumeDocument;
import com.titu.job_recommendation.entity.UserAccount;
import com.titu.job_recommendation.exception.ApiException;
import com.titu.job_recommendation.model.ResumeExtractionResponse;
import com.titu.job_recommendation.repository.ResumeDocumentRepository;
import com.titu.job_recommendation.repository.UserAccountRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

/**
 * Securely validates and parses PDF/DOCX resumes in memory, extracts structured
 * career details using Gemini AI (with deterministic fallback), and persists the
 * summary scoped strictly to the authenticated user.
 */
@Service
public class ResumeParserService {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final int MAX_PROMPT_RESUME_CHARS = 10_000;

    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] ZIP_MAGIC = new byte[] {0x50, 0x4B, 0x03, 0x04};
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private static final List<String> KNOWN_LANGUAGES = List.of(
            "Java", "Python", "JavaScript", "TypeScript", "C++", "C#", "C", "SQL",
            "Go", "Kotlin", "Swift", "PHP", "R", "HTML", "CSS");

    private static final List<String> KNOWN_SKILLS = List.of(
            "Spring Boot", "Spring Security", "Hibernate", "JPA", "REST API", "Microservices",
            "React", "Angular", "Node.js", "Express", "Django", "Flask",
            "MySQL", "PostgreSQL", "MongoDB", "Oracle", "Redis",
            "Docker", "Kubernetes", "AWS", "Azure", "Git", "GitHub", "Maven", "Linux",
            "TensorFlow", "PyTorch", "Scikit-learn", "Pandas", "NumPy", "Power BI", "Machine Learning");

    private final UserAccountRepository userAccountRepository;
    private final ResumeDocumentRepository resumeDocumentRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public ResumeParserService(
            UserAccountRepository userAccountRepository,
            ResumeDocumentRepository resumeDocumentRepository,
            GeminiService geminiService,
            ObjectMapper objectMapper) {
        this.userAccountRepository = userAccountRepository;
        this.resumeDocumentRepository = resumeDocumentRepository;
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ResumeExtractionResponse uploadAndParse(Long userId, MultipartFile file) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));

        ValidatedUpload validated = validateFile(file);
        String rawText = extractPlainText(validated.bytes(), validated.extension());
        if (rawText == null || rawText.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No readable text was found in this resume. Please upload a text-based PDF or DOCX file.");
        }

        ExtractedFields extracted = extractStructuredFields(rawText);

        ResumeDocument entity = new ResumeDocument();
        entity.setUser(user);
        entity.setOriginalFilename(validated.safeFilename());
        entity.setContentType(validated.contentType());
        entity.setFileSizeBytes(validated.bytes().length);
        entity.setExtractedName(truncate(extracted.name(), 120));
        entity.setExtractedEmail(truncate(extracted.email(), 180));
        entity.setExtractedEducation(truncate(extracted.education(), 300));
        entity.setExtractedSkills(truncate(extracted.skills(), 2000));
        entity.setExtractedProgrammingLanguages(truncate(extracted.programmingLanguages(), 1000));
        entity.setExtractedExperienceLevel(truncate(extracted.experienceLevel(), 120));
        entity.setExtractedPreferredRole(truncate(extracted.preferredJobRole(), 180));
        entity.setExtractedExperience(truncate(extracted.experience(), 4000));
        entity.setExtractedProjects(truncate(extracted.projects(), 4000));
        entity.setExtractedCertifications(truncate(extracted.certifications(), 2000));
        entity.setExtractedSummary(truncate(extracted.summary(), 2000));

        ResumeDocument saved = resumeDocumentRepository.save(entity);
        return ProfileService.toResumeResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResumeExtractionResponse getLatestForUser(Long userId) {
        return resumeDocumentRepository.findTopByUserIdOrderByUploadedAtDescIdDesc(userId)
                .map(ProfileService::toResumeResponse)
                .orElse(null);
    }

    private ValidatedUpload validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose a PDF or DOCX resume file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Resume file is too large. Maximum allowed file size is 5 MB.");
        }

        String safeName = sanitizeFilename(file.getOriginalFilename());
        String lowerName = safeName.toLowerCase(Locale.ROOT);
        String extension;
        String normalizedContentType;
        if (lowerName.endsWith(".pdf")) {
            extension = "pdf";
            normalizedContentType = "application/pdf";
        } else if (lowerName.endsWith(".docx")) {
            extension = "docx";
            normalizedContentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Unsupported file type. Please upload a .pdf or .docx resume.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read the uploaded resume file.", ex);
        }

        if (bytes.length == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The uploaded resume file is empty.");
        }
        if (bytes.length > MAX_FILE_SIZE_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Resume file exceeds the 5 MB limit.");
        }

        if ("pdf".equals(extension) && !startsWith(bytes, PDF_MAGIC)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid PDF file signature. Please upload a genuine PDF resume.");
        }
        if ("docx".equals(extension) && !startsWith(bytes, ZIP_MAGIC)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid DOCX file signature. Please upload a genuine DOCX resume.");
        }

        return new ValidatedUpload(safeName, extension, normalizedContentType, bytes);
    }

    private String extractPlainText(byte[] bytes, String extension) {
        if ("pdf".equals(extension)) {
            try (PDDocument document = Loader.loadPDF(bytes)) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document).trim();
            } catch (Exception ex) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Unable to parse PDF content. Ensure the PDF is valid and not password-protected.",
                        ex);
            }
        }

        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes));
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText() != null ? extractor.getText().trim() : "";
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Unable to parse DOCX content. Ensure the file is a valid Word (.docx) document.",
                    ex);
        }
    }

    private ExtractedFields extractStructuredFields(String resumeText) {
        ExtractedFields fallback = extractDeterministicFallback(resumeText);

        String trimmedText = resumeText.length() > MAX_PROMPT_RESUME_CHARS
                ? resumeText.substring(0, MAX_PROMPT_RESUME_CHARS)
                : resumeText;

        String prompt = """
                Extract structured career details from the resume text below.
                Return ONLY valid JSON with these exact keys (use "" or [] if absent, never invent facts):
                {
                  "name": "string",
                  "email": "string",
                  "education": "string",
                  "skills": ["string"],
                  "programmingLanguages": ["string"],
                  "experienceLevel": "Internship / Student | Entry-Level / Fresher (0–1 years) | Junior (1–3 years) | Mid-Level (3–5 years) | Senior (5+ years)",
                  "preferredJobRole": "string",
                  "experience": "concise summary of internships/work history",
                  "projects": "concise summary of key projects",
                  "certifications": "comma-separated certifications if present",
                  "summary": "2-sentence summary of the candidate based strictly on the resume"
                }

                RESUME TEXT:
                %s
                """.formatted(trimmedText);

        try {
            String aiJson = geminiService.generateJson(prompt);
            AiResumePayload parsed = objectMapper.readValue(aiJson, AiResumePayload.class);
            if (parsed == null) {
                return fallback;
            }

            String skillsCsv = mergeCsv(joinClean(parsed.skills()), fallback.skills());
            String langsCsv = mergeCsv(joinClean(parsed.programmingLanguages()), fallback.programmingLanguages());

            return new ExtractedFields(
                    firstNonBlank(parsed.name(), fallback.name()),
                    firstNonBlank(parsed.email(), fallback.email()),
                    firstNonBlank(parsed.education(), fallback.education()),
                    skillsCsv,
                    langsCsv,
                    firstNonBlank(parsed.experienceLevel(), fallback.experienceLevel()),
                    firstNonBlank(parsed.preferredJobRole(), fallback.preferredJobRole()),
                    firstNonBlank(parsed.experience(), fallback.experience()),
                    firstNonBlank(parsed.projects(), fallback.projects()),
                    firstNonBlank(parsed.certifications(), fallback.certifications()),
                    firstNonBlank(parsed.summary(), fallback.summary()));
        } catch (Exception ex) {
            return fallback;
        }
    }

    static ExtractedFields extractDeterministicFallback(String rawText) {
        String normalized = rawText.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n");

        String email = "";
        Matcher emailMatcher = EMAIL_PATTERN.matcher(normalized);
        if (emailMatcher.find()) {
            email = emailMatcher.group();
        }

        String candidateName = "";
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.contains("@") || trimmed.toLowerCase(Locale.ROOT).contains("resume")
                    || trimmed.toLowerCase(Locale.ROOT).contains("curriculum vitae")) {
                continue;
            }
            if (trimmed.length() >= 2 && trimmed.length() <= 60 && trimmed.matches("^[A-Za-z .'-]+$")) {
                candidateName = trimmed;
                break;
            }
        }

        String education = extractFirstMatchingLine(lines,
                "b.tech", "b.e", "b.sc", "bca", "mca", "m.tech", "mba", "m.sc", "bachelor", "master", "diploma");

        Set<String> matchedLanguages = new LinkedHashSet<>();
        Set<String> matchedSkills = new LinkedHashSet<>();
        String lowerText = normalized.toLowerCase(Locale.ROOT);

        for (String lang : KNOWN_LANGUAGES) {
            if (containsToken(lowerText, lang.toLowerCase(Locale.ROOT))) {
                matchedLanguages.add(lang);
                matchedSkills.add(lang);
            }
        }
        for (String skill : KNOWN_SKILLS) {
            if (containsToken(lowerText, skill.toLowerCase(Locale.ROOT))) {
                matchedSkills.add(skill);
            }
        }

        String experience = extractSectionLines(lines, Set.of("experience", "work history", "internship", "internships"));
        String projects = extractSectionLines(lines, Set.of("projects", "project", "academic projects"));
        String certifications = extractSectionLines(lines, Set.of("certifications", "certification", "certificates"));

        String experienceLevel = inferExperienceLevel(lowerText);
        String preferredRole = inferPreferredRole(lowerText, matchedLanguages, matchedSkills);

        return new ExtractedFields(
                candidateName,
                email,
                education,
                String.join(", ", matchedSkills),
                String.join(", ", matchedLanguages),
                experienceLevel,
                preferredRole,
                experience,
                projects,
                certifications,
                "");
    }

    private static String extractFirstMatchingLine(String[] lines, String... keywords) {
        for (String line : lines) {
            String trimmed = line.trim();
            String lower = trimmed.toLowerCase(Locale.ROOT);
            for (String kw : keywords) {
                if (lower.contains(kw)) {
                    return trimmed;
                }
            }
        }
        return "";
    }

    private static String extractSectionLines(String[] lines, Set<String> headers) {
        List<String> captured = new ArrayList<>();
        boolean inSection = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase(Locale.ROOT).replace(":", "").trim();
            if (headers.contains(lower) || headers.stream().anyMatch(h -> lower.startsWith(h) && trimmed.length() < 40)) {
                inSection = true;
                continue;
            }
            if (inSection) {
                if (isKnownSectionHeader(lower) && trimmed.length() < 40) {
                    break;
                }
                captured.add(trimmed.replaceFirst("^[•\\-*]+\\s*", ""));
                if (captured.size() >= 6) {
                    break;
                }
            }
        }
        return String.join("; ", captured);
    }

    private static boolean isKnownSectionHeader(String lowerHeader) {
        return lowerHeader.equals("education")
                || lowerHeader.equals("skills")
                || lowerHeader.equals("technical skills")
                || lowerHeader.equals("experience")
                || lowerHeader.equals("work experience")
                || lowerHeader.equals("projects")
                || lowerHeader.equals("certifications")
                || lowerHeader.equals("achievements")
                || lowerHeader.equals("summary");
    }

    private static boolean containsToken(String lowerText, String tokenLower) {
        String escaped = Pattern.quote(tokenLower);
        Pattern pattern = Pattern.compile("(?<![a-z0-9])" + escaped + "(?![a-z0-9])");
        return pattern.matcher(lowerText).find();
    }

    private static String inferExperienceLevel(String lowerText) {
        if (lowerText.contains("5+ years") || lowerText.contains("senior")) {
            return "Senior (5+ years)";
        }
        if (lowerText.contains("3 years") || lowerText.contains("4 years") || lowerText.contains("mid-level")) {
            return "Mid-Level (3–5 years)";
        }
        if (lowerText.contains("1 year") || lowerText.contains("2 years") || lowerText.contains("junior")) {
            return "Junior (1–3 years)";
        }
        if (lowerText.contains("intern")) {
            return "Internship / Student";
        }
        return "Entry-Level / Fresher (0–1 years)";
    }

    private static String inferPreferredRole(String lowerText, Set<String> langs, Set<String> skills) {
        if (lowerText.contains("full stack")) {
            return "Full Stack Developer";
        }
        if (skills.contains("Spring Boot") || langs.contains("Java")) {
            return "Java Developer";
        }
        if (skills.contains("Machine Learning") || skills.contains("TensorFlow") || skills.contains("PyTorch")) {
            return "Machine Learning Engineer";
        }
        if (langs.contains("Python")) {
            return "Python Developer";
        }
        if (skills.contains("React") || skills.contains("Angular")) {
            return "Frontend Developer";
        }
        return "Software Developer";
    }

    private static String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "resume";
        }
        String base = originalFilename.replace('\\', '/');
        int lastSlash = base.lastIndexOf('/');
        if (lastSlash >= 0) {
            base = base.substring(lastSlash + 1);
        }
        String sanitized = base.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        return sanitized.isEmpty() ? "resume" : truncate(sanitized, 200);
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static String joinClean(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        Set<String> set = new LinkedHashSet<>();
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                set.add(v.trim());
            }
        }
        return String.join(", ", set);
    }

    private static String mergeCsv(String primary, String secondary) {
        Set<String> merged = new LinkedHashSet<>();
        addCsvTokens(merged, primary);
        addCsvTokens(merged, secondary);
        return String.join(", ", merged);
    }

    private static void addCsvTokens(Set<String> target, String csv) {
        if (csv == null || csv.isBlank()) {
            return;
        }
        for (String part : csv.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && target.stream().noneMatch(existing -> existing.equalsIgnoreCase(trimmed))) {
                target.add(trimmed);
            }
        }
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary.trim();
        }
        return fallback != null ? fallback.trim() : "";
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }

    private record ValidatedUpload(String safeFilename, String extension, String contentType, byte[] bytes) {
    }

    record ExtractedFields(
            String name,
            String email,
            String education,
            String skills,
            String programmingLanguages,
            String experienceLevel,
            String preferredJobRole,
            String experience,
            String projects,
            String certifications,
            String summary) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record AiResumePayload(
            String name,
            String email,
            String education,
            List<String> skills,
            List<String> programmingLanguages,
            String experienceLevel,
            String preferredJobRole,
            String experience,
            String projects,
            String certifications,
            String summary) {
    }
}

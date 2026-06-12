package com.resumescreener.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumescreener.exception.AiProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAnalysisService {

    private final ChatModel    chatModel;
    private final ObjectMapper objectMapper;

    // ── Inner result types ───────────────────────────────────────
    public record AnalysisResult(
            String skills,
            String experience,
            String education,
            String summary,
            String rawJson) {}

    public record ScreeningResult(
            int    overallScore,
            int    skillsScore,
            int    experienceScore,
            int    educationScore,
            String hiringRecommendation,
            String reasoning) {}

    // ── Resume Analysis ──────────────────────────────────────────
    public AnalysisResult analyzeResume(String rawText) {
        String rawResponse = callLlm(buildAnalysisPrompt(rawText));
        String json = extractJson(rawResponse);
        try {
            JsonNode root = objectMapper.readTree(json);
            return new AnalysisResult(
                    writeNode(root, "skills"),
                    writeNode(root, "experience"),
                    writeNode(root, "education"),
                    root.path("summary").asText(""),
                    json);
        } catch (Exception e) {
            log.error("Failed to parse AI analysis JSON: {}", json, e);
            throw new AiProcessingException("Failed to parse AI analysis response. Raw: " + json);
        }
    }

    // ── JD Screening ─────────────────────────────────────────────
    public ScreeningResult scoreResumeAgainstJd(String rawText, String jobDescription) {
        String rawResponse = callLlm(buildScreeningPrompt(rawText, jobDescription));
        String json = extractJson(rawResponse);
        try {
            JsonNode root = objectMapper.readTree(json);
            return new ScreeningResult(
                    clamp(root.path("overall_score").asInt(0)),
                    clamp(root.path("skills_score").asInt(0)),
                    clamp(root.path("experience_score").asInt(0)),
                    clamp(root.path("education_score").asInt(0)),
                    normalizeRecommendation(root.path("hiring_recommendation").asText("MAYBE")),
                    root.path("reasoning").asText(""));
        } catch (Exception e) {
            log.error("Failed to parse AI screening JSON: {}", json, e);
            throw new AiProcessingException("Failed to parse AI screening response. Raw: " + json);
        }
    }

    // ── Prompt builders ──────────────────────────────────────────
    private String buildAnalysisPrompt(String resumeText) {
        return "You are an expert HR analyst. Analyse the resume below and extract structured information.\n"
             + "Respond with ONLY a valid JSON object — no markdown fences, no extra text.\n"
             + "Use exactly these keys:\n"
             + "  skills        : array of skill strings\n"
             + "  experience    : array of objects {company, role, duration, description}\n"
             + "  education     : array of objects {institution, degree, field, year}\n"
             + "  summary       : string — a concise professional summary of the candidate\n\n"
             + "Resume:\n"
             + resumeText;
    }

    private String buildScreeningPrompt(String resumeText, String jobDescription) {
        return "You are an expert technical recruiter. Score how well the resume matches the job description.\n"
             + "Respond with ONLY a valid JSON object — no markdown fences, no extra text.\n"
             + "Use exactly these keys:\n"
             + "  overall_score          : integer 0-100\n"
             + "  skills_score           : integer 0-100 — technical and soft skill match\n"
             + "  experience_score       : integer 0-100 — relevance and years of experience\n"
             + "  education_score        : integer 0-100 — education requirements match\n"
             + "  hiring_recommendation  : one of STRONG_YES (90-100), YES (70-89), MAYBE (50-69), NO (<50)\n"
             + "  reasoning              : string — detailed justification for every score\n\n"
             + "Job Description:\n"
             + jobDescription
             + "\n\nResume:\n"
             + resumeText;
    }

    // ── Utilities ────────────────────────────────────────────────
    private String callLlm(String prompt) {
        try {
            return chatModel.call(prompt);
        } catch (Exception e) {
            throw new AiProcessingException("AI model call failed: " + e.getMessage(), e);
        }
    }

    private String extractJson(String response) {
        if (response == null) return "{}";
        response = response.trim();
        if (response.startsWith("```json")) response = response.substring(7);
        else if (response.startsWith("```"))  response = response.substring(3);
        if (response.endsWith("```"))         response = response.substring(0, response.length() - 3);
        int start = response.indexOf('{');
        int end   = response.lastIndexOf('}');
        if (start >= 0 && end > start) return response.substring(start, end + 1);
        return response.trim();
    }

    private String writeNode(JsonNode root, String key) {
        try {
            return objectMapper.writeValueAsString(root.path(key));
        } catch (Exception e) {
            return "[]";
        }
    }

    private int clamp(int v) { return Math.max(0, Math.min(100, v)); }

    private String normalizeRecommendation(String raw) {
        return switch (raw.toUpperCase().replaceAll("[^A-Z_]", "")) {
            case "STRONG_YES", "STRONGYES" -> "STRONG_YES";
            case "YES"                      -> "YES";
            case "MAYBE"                    -> "MAYBE";
            default                         -> "NO";
        };
    }
}

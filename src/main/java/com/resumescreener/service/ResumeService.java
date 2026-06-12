package com.resumescreener.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumescreener.dto.response.AnalysisResponse;
import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ResumeResponse;
import com.resumescreener.entity.Resume;
import com.resumescreener.entity.ResumeAnalysis;
import com.resumescreener.entity.User;
import com.resumescreener.exception.BadRequestException;
import com.resumescreener.exception.ResourceNotFoundException;
import com.resumescreener.exception.UnauthorizedException;
import com.resumescreener.repository.ResumeAnalysisRepository;
import com.resumescreener.repository.ResumeRepository;
import com.resumescreener.repository.ResumeScreeningRepository;
import com.resumescreener.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository         resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeScreeningRepository screeningRepository;
    private final UserRepository           userRepository;
    private final AiAnalysisService        aiAnalysisService;
    private final ObjectMapper             objectMapper;

    // ── Upload ───────────────────────────────────────────────────
    @Transactional
    public ResumeResponse uploadResume(MultipartFile file, String email) {
        if (file.isEmpty()) throw new BadRequestException("Uploaded file is empty");
        String ct = file.getContentType();
        if (ct == null || !ct.equalsIgnoreCase("application/pdf"))
            throw new BadRequestException("Only PDF files are accepted");

        User   user = findUser(email);
        String text = extractPdfText(file);

        Resume resume = resumeRepository.save(
                Resume.builder().user(user).fileName(file.getOriginalFilename()).rawText(text).build());
        return toResumeResponse(resume);
    }

    // ── List (own) ────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> getMyResumes(String email, int page, int size) {
        User user = findUser(email);
        Pageable p = PageRequest.of(page, size, Sort.by("uploadedAt").descending());
        return PageResponse.of(resumeRepository.findByUserId(user.getId(), p).map(this::toResumeResponse));
    }

    // ── Get by id ─────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public ResumeResponse getResumeById(Long id, String email) {
        User user = findUser(email);
        return toResumeResponse(findOwnedResume(id, user.getId()));
    }

    // ── AI Analysis ───────────────────────────────────────────────
    @Transactional
    public AnalysisResponse analyzeResume(Long id, String email) {
        User   user   = findUser(email);
        Resume resume = findOwnedResume(id, user.getId());

        AiAnalysisService.AnalysisResult result = aiAnalysisService.analyzeResume(resume.getRawText());

        ResumeAnalysis analysis = analysisRepository.findByResumeId(id)
                .orElse(ResumeAnalysis.builder().resume(resume).build());
        analysis.setSkills(result.skills());
        analysis.setExperience(result.experience());
        analysis.setEducation(result.education());
        analysis.setSummary(result.summary());
        analysis.setRawAnalysisJson(result.rawJson());
        analysis = analysisRepository.save(analysis);

        return toAnalysisResponse(analysis);
    }

    // ── Dashboard (filtered) ──────────────────────────────────────
    @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> getMyResumesFiltered(String email, Integer minScore,
                                                              int page, int size) {
        User user = findUser(email);
        Pageable p = PageRequest.of(page, size, Sort.by("uploadedAt").descending());
        Page<Resume> resumes = (minScore != null && minScore > 0)
                ? resumeRepository.findByUserIdAndMinScore(user.getId(), minScore, p)
                : resumeRepository.findByUserId(user.getId(), p);
        return PageResponse.of(resumes.map(this::toResumeResponse));
    }

    // ── Admin ─────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> getResumesByUserId(Long userId, int page, int size) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Pageable p = PageRequest.of(page, size, Sort.by("uploadedAt").descending());
        return PageResponse.of(resumeRepository.findByUserId(userId, p).map(this::toResumeResponse));
    }

    // ── Mappers ───────────────────────────────────────────────────
    private ResumeResponse toResumeResponse(Resume r) {
        Integer best  = screeningRepository.findMaxScoreByResumeId(r.getId()).orElse(null);
        int     count = r.getScreenings() != null ? r.getScreenings().size() : 0;
        return ResumeResponse.builder()
                .id(r.getId())
                .fileName(r.getFileName())
                .uploadedAt(r.getUploadedAt())
                .analyzed(r.getAnalysis() != null)
                .screeningCount(count)
                .bestScore(best != null && best == 0 ? null : best)
                .userId(r.getUser().getId())
                .userEmail(r.getUser().getEmail())
                .build();
    }

    AnalysisResponse toAnalysisResponse(ResumeAnalysis a) {
        return AnalysisResponse.builder()
                .id(a.getId())
                .resumeId(a.getResume().getId())
                .skills(parseJson(a.getSkills()))
                .experience(parseJson(a.getExperience()))
                .education(parseJson(a.getEducation()))
                .summary(a.getSummary())
                .analyzedAt(a.getAnalyzedAt())
                .build();
    }

    private JsonNode parseJson(String json) {
        try {
            if (json == null || json.isBlank()) return objectMapper.createArrayNode();
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return objectMapper.createArrayNode();
        }
    }

    // ── PDF Extraction ────────────────────────────────────────────
    private String extractPdfText(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            try (PDDocument doc = Loader.loadPDF(bytes)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(doc).trim();
                if (text.isBlank())
                    throw new BadRequestException(
                            "No text extracted from PDF. Ensure it is not a scanned/image-only PDF.");
                return text;
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (IOException e) {
            throw new BadRequestException("Failed to read the PDF: " + e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));
    }

    private Resume findOwnedResume(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + resumeId));
    }
}

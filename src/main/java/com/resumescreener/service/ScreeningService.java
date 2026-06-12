package com.resumescreener.service;

import com.resumescreener.dto.request.JobDescriptionRequest;
import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ScreeningResponse;
import com.resumescreener.entity.Resume;
import com.resumescreener.entity.ResumeScreening;
import com.resumescreener.entity.User;
import com.resumescreener.exception.ResourceNotFoundException;
import com.resumescreener.exception.UnauthorizedException;
import com.resumescreener.repository.ResumeRepository;
import com.resumescreener.repository.ResumeScreeningRepository;
import com.resumescreener.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScreeningService {

    private final ResumeRepository          resumeRepository;
    private final ResumeScreeningRepository screeningRepository;
    private final UserRepository            userRepository;
    private final AiAnalysisService         aiAnalysisService;

    @Transactional
    public ScreeningResponse screenResume(Long resumeId, JobDescriptionRequest req, String email) {
        User   user   = findUser(email);
        Resume resume = findOwnedResume(resumeId, user.getId());

        AiAnalysisService.ScreeningResult result =
                aiAnalysisService.scoreResumeAgainstJd(resume.getRawText(), req.getJobDescription());

        ResumeScreening screening = ResumeScreening.builder()
                .resume(resume)
                .jobDescription(req.getJobDescription())
                .overallScore(result.overallScore())
                .skillsScore(result.skillsScore())
                .experienceScore(result.experienceScore())
                .educationScore(result.educationScore())
                .hiringRecommendation(result.hiringRecommendation())
                .reasoning(result.reasoning())
                .build();

        return toResponse(screeningRepository.save(screening));
    }

    @Transactional(readOnly = true)
    public PageResponse<ScreeningResponse> getScreeningsForResume(Long resumeId, String email,
                                                                   int page, int size) {
        User user = findUser(email);
        findOwnedResume(resumeId, user.getId());
        Pageable p = PageRequest.of(page, size, Sort.by("screenedAt").descending());
        return PageResponse.of(screeningRepository.findByResumeId(resumeId, p).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ScreeningResponse> getMyScreenings(String email, Integer minScore,
                                                            int page, int size) {
        User     user = findUser(email);
        Pageable p    = PageRequest.of(page, size, Sort.by("screenedAt").descending());
        Page<ResumeScreening> screenings = (minScore != null && minScore > 0)
                ? screeningRepository.findAllByUserIdAndMinScore(user.getId(), minScore, p)
                : screeningRepository.findAllByUserId(user.getId(), p);
        return PageResponse.of(screenings.map(this::toResponse));
    }

    // ── Mapper ────────────────────────────────────────────────────
    private ScreeningResponse toResponse(ResumeScreening s) {
        return ScreeningResponse.builder()
                .id(s.getId())
                .resumeId(s.getResume().getId())
                .resumeFileName(s.getResume().getFileName())
                .overallScore(s.getOverallScore())
                .skillsScore(s.getSkillsScore())
                .experienceScore(s.getExperienceScore())
                .educationScore(s.getEducationScore())
                .hiringRecommendation(s.getHiringRecommendation())
                .reasoning(s.getReasoning())
                .screenedAt(s.getScreenedAt())
                .build();
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));
    }

    private Resume findOwnedResume(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + resumeId));
    }
}

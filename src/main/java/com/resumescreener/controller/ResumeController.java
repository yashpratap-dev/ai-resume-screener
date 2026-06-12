package com.resumescreener.controller;

import com.resumescreener.dto.response.AnalysisResponse;
import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ResumeResponse;
import com.resumescreener.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@Tag(name = "Resumes", description = "Upload, retrieve, and AI-analyse PDF resumes")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a PDF resume; PDFBox extracts the text automatically")
    public ResponseEntity<ResumeResponse> upload(
            @Parameter(description = "PDF file, max 10 MB") @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resumeService.uploadResume(file, userDetails.getUsername()));
    }

    @GetMapping
    @Operation(summary = "List your own resumes — newest first, paginated")
    public ResponseEntity<PageResponse<ResumeResponse>> list(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resumeService.getMyResumes(userDetails.getUsername(), page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific resume by ID")
    public ResponseEntity<ResumeResponse> getOne(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(resumeService.getResumeById(id, userDetails.getUsername()));
    }

    @PostMapping("/{id}/analyze")
    @Operation(summary = "Run AI analysis on the resume — extracts skills, experience, education, summary")
    public ResponseEntity<AnalysisResponse> analyze(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(resumeService.analyzeResume(id, userDetails.getUsername()));
    }
}

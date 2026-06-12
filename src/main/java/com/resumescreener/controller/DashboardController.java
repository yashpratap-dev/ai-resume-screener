package com.resumescreener.controller;

import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ResumeResponse;
import com.resumescreener.dto.response.ScreeningResponse;
import com.resumescreener.service.ResumeService;
import com.resumescreener.service.ScreeningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated resume and screening views for the authenticated user")
public class DashboardController {

    private final ResumeService   resumeService;
    private final ScreeningService screeningService;

    @GetMapping("/resumes")
    @Operation(summary = "All your resumes — optionally filter by minimum best screening score")
    public ResponseEntity<PageResponse<ResumeResponse>> myResumes(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                resumeService.getMyResumesFiltered(userDetails.getUsername(), minScore, page, size));
    }

    @GetMapping("/screenings")
    @Operation(summary = "All your screening results — optionally filter by minimum overall score")
    public ResponseEntity<PageResponse<ScreeningResponse>> myScreenings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                screeningService.getMyScreenings(userDetails.getUsername(), minScore, page, size));
    }
}

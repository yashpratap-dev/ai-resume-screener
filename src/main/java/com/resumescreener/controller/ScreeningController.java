package com.resumescreener.controller;

import com.resumescreener.dto.request.JobDescriptionRequest;
import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ScreeningResponse;
import com.resumescreener.service.ScreeningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@Tag(name = "Screenings", description = "Score a resume against a job description with category breakdown")
public class ScreeningController {

    private final ScreeningService screeningService;

    @PostMapping("/{resumeId}/screen")
    @Operation(summary = "Score resume vs JD — returns 0-100 overall + skills/experience/education breakdown")
    public ResponseEntity<ScreeningResponse> screen(
            @PathVariable Long resumeId,
            @Valid @RequestBody JobDescriptionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(screeningService.screenResume(resumeId, request, userDetails.getUsername()));
    }

    @GetMapping("/{resumeId}/screenings")
    @Operation(summary = "List all screening results for a resume — newest first, paginated")
    public ResponseEntity<PageResponse<ScreeningResponse>> listForResume(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                screeningService.getScreeningsForResume(resumeId, userDetails.getUsername(), page, size));
    }
}

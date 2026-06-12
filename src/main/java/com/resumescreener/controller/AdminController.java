package com.resumescreener.controller;

import com.resumescreener.dto.response.PageResponse;
import com.resumescreener.dto.response.ResumeResponse;
import com.resumescreener.dto.response.UserAdminResponse;
import com.resumescreener.service.AdminService;
import com.resumescreener.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Admin", description = "Administrator-only endpoints — requires ROLE_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService  adminService;
    private final ResumeService resumeService;

    @GetMapping("/users")
    @Operation(summary = "List all registered users with resume counts — paginated")
    public ResponseEntity<PageResponse<UserAdminResponse>> allUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getAllUsers(page, size));
    }

    @GetMapping("/users/{userId}/resumes")
    @Operation(summary = "List all resumes belonging to a specific user — paginated")
    public ResponseEntity<PageResponse<ResumeResponse>> userResumes(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(resumeService.getResumesByUserId(userId, page, size));
    }
}

package com.resumescreener.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private Long id;
    private String fileName;
    private LocalDateTime uploadedAt;
    private boolean analyzed;
    private int screeningCount;
    private Integer bestScore;
    private Long userId;
    private String userEmail;
}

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
public class ScreeningResponse {
    private Long id;
    private Long resumeId;
    private String resumeFileName;
    private Integer overallScore;
    private Integer skillsScore;
    private Integer experienceScore;
    private Integer educationScore;
    private String hiringRecommendation;
    private String reasoning;
    private LocalDateTime screenedAt;
}

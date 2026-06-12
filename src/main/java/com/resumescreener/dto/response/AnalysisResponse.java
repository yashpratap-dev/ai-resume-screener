package com.resumescreener.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {
    private Long id;
    private Long resumeId;
    private JsonNode skills;
    private JsonNode experience;
    private JsonNode education;
    private String summary;
    private LocalDateTime analyzedAt;
}

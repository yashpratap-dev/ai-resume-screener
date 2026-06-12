package com.resumescreener.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analyses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false, unique = true)
    private Resume resume;

    /** JSON array of skill strings, e.g. ["Java","Spring Boot","PostgreSQL"] */
    @Column(columnDefinition = "TEXT")
    private String skills;

    /** JSON array of experience objects */
    @Column(columnDefinition = "TEXT")
    private String experience;

    /** JSON array of education objects */
    @Column(columnDefinition = "TEXT")
    private String education;

    @Column(columnDefinition = "TEXT")
    private String summary;

    /** Full raw JSON response from the LLM */
    @Column(columnDefinition = "TEXT")
    private String rawAnalysisJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;

    @PrePersist
    void prePersist() {
        analyzedAt = LocalDateTime.now();
    }
}

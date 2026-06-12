package com.resumescreener.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resume_screenings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeScreening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String jobDescription;

    @Column(nullable = false)
    private Integer overallScore;

    @Column(nullable = false)
    private Integer skillsScore;

    @Column(nullable = false)
    private Integer experienceScore;

    @Column(nullable = false)
    private Integer educationScore;

    /** One of: STRONG_YES | YES | MAYBE | NO */
    @Column(nullable = false, length = 16)
    private String hiringRecommendation;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Column(nullable = false, updatable = false)
    private LocalDateTime screenedAt;

    @PrePersist
    void prePersist() {
        screenedAt = LocalDateTime.now();
    }
}

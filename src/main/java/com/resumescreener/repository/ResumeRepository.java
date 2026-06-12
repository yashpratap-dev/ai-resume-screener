package com.resumescreener.repository;

import com.resumescreener.entity.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Page<Resume> findByUserId(Long userId, Pageable pageable);

    Optional<Resume> findByIdAndUserId(Long id, Long userId);

    /**
     * Returns resumes for a user whose best (MAX) screening score is >= minScore.
     * Resumes without any screening are excluded when minScore > 0.
     */
    @Query("SELECT r FROM Resume r WHERE r.user.id = :userId " +
           "AND (SELECT COALESCE(MAX(s.overallScore), 0) " +
           "     FROM ResumeScreening s WHERE s.resume = r) >= :minScore")
    Page<Resume> findByUserIdAndMinScore(@Param("userId") Long userId,
                                         @Param("minScore") int minScore,
                                         Pageable pageable);

    int countByUserId(Long userId);
}

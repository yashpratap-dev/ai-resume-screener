package com.resumescreener.repository;

import com.resumescreener.entity.ResumeScreening;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeScreeningRepository extends JpaRepository<ResumeScreening, Long> {

    Page<ResumeScreening> findByResumeId(Long resumeId, Pageable pageable);

    @Query("SELECT s FROM ResumeScreening s WHERE s.resume.user.id = :userId")
    Page<ResumeScreening> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT s FROM ResumeScreening s WHERE s.resume.user.id = :userId " +
           "AND s.overallScore >= :minScore")
    Page<ResumeScreening> findAllByUserIdAndMinScore(@Param("userId") Long userId,
                                                      @Param("minScore") int minScore,
                                                      Pageable pageable);

    @Query("SELECT COALESCE(MAX(s.overallScore), 0) FROM ResumeScreening s WHERE s.resume.id = :resumeId")
    Optional<Integer> findMaxScoreByResumeId(@Param("resumeId") Long resumeId);
}

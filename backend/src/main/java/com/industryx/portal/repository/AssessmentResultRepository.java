package com.industryx.portal.repository;

import com.industryx.portal.entity.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    List<AssessmentResult> findByStudentId(Long studentId);
    Optional<AssessmentResult> findByStudentIdAndAssessmentId(Long studentId, Long assessmentId);

    @Query("SELECT AVG(r.percentage) FROM AssessmentResult r WHERE r.student.id = :studentId")
    Double avgScoreByStudent(@Param("studentId") Long studentId);
}

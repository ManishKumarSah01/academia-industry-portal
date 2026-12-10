package com.industryx.portal.repository;

import com.industryx.portal.entity.LearningEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LearningEnrollmentRepository extends JpaRepository<LearningEnrollment, Long> {
    Page<LearningEnrollment> findByStudentId(Long studentId, Pageable pageable);
    Optional<LearningEnrollment> findByStudentIdAndProgramId(Long studentId, Long programId);
    boolean existsByStudentIdAndProgramId(Long studentId, Long programId);
}

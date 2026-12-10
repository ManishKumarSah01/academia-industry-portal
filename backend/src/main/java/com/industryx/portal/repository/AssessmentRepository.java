package com.industryx.portal.repository;

import com.industryx.portal.entity.Assessment;
import com.industryx.portal.enums.AssessmentCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findByActiveTrue();
    Page<Assessment> findByActiveTrueAndCategory(AssessmentCategory category, Pageable pageable);
}

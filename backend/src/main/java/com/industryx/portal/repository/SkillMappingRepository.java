package com.industryx.portal.repository;

import com.industryx.portal.entity.SkillMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillMappingRepository extends JpaRepository<SkillMapping, Long> {
    Optional<SkillMapping> findByStudentIdAndJobId(Long studentId, Long jobId);
    Page<SkillMapping> findByStudentIdOrderByMatchPercentageDesc(Long studentId, Pageable pageable);
}

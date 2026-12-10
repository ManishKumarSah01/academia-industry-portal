package com.industryx.portal.repository;

import com.industryx.portal.entity.LearningProgram;
import com.industryx.portal.enums.OpportunityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LearningProgramRepository extends JpaRepository<LearningProgram, Long> {
    Page<LearningProgram> findByActiveTrue(Pageable pageable);
    Page<LearningProgram> findByActiveTrueAndProgramType(OpportunityType type, Pageable pageable);
}

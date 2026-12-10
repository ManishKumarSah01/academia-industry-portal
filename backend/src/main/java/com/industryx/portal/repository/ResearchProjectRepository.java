package com.industryx.portal.repository;

import com.industryx.portal.entity.ResearchProject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResearchProjectRepository extends JpaRepository<ResearchProject, Long> {
    Page<ResearchProject> findByStatus(String status, Pageable pageable);
    Page<ResearchProject> findByDomainContainingIgnoreCase(String domain, Pageable pageable);
}

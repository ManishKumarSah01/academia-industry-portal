package com.industryx.portal.repository;

import com.industryx.portal.entity.CompanyProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, Long> {
    Optional<CompanyProfile> findByUserId(Long userId);
    Page<CompanyProfile> findByApproved(Boolean approved, Pageable pageable);
    Page<CompanyProfile> findByIndustryContainingIgnoreCase(String industry, Pageable pageable);
}

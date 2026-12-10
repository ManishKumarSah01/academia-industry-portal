package com.industryx.portal.repository;

import com.industryx.portal.entity.Application;
import com.industryx.portal.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Page<Application> findByStudentId(Long studentId, Pageable pageable);
    Page<Application> findByJobCompanyId(Long companyId, Pageable pageable);
    Optional<Application> findByStudentIdAndJobId(Long studentId, Long jobId);
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);

    List<Application> findByStudentIdAndStatus(Long studentId, ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status")
    long countByStatus(@Param("status") ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.company.id = :companyId AND a.status = :status")
    long countByCompanyAndStatus(@Param("companyId") Long companyId, @Param("status") ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status IN ('SELECTED', 'OFFER_RELEASED', 'ACCEPTED')")
    long countPlacements();

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.type = 'INTERNSHIP' AND a.status IN ('SELECTED', 'OFFER_RELEASED', 'ACCEPTED')")
    long countInternships();
}

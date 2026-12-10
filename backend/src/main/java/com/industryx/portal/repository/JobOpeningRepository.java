package com.industryx.portal.repository;

import com.industryx.portal.entity.JobOpening;
import com.industryx.portal.enums.OpportunityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JobOpeningRepository extends JpaRepository<JobOpening, Long> {
    Page<JobOpening> findByActiveTrue(Pageable pageable);
    Page<JobOpening> findByActiveTrueAndType(OpportunityType type, Pageable pageable);
    List<JobOpening> findByCompanyIdAndActiveTrue(Long companyId);

    @Query("SELECT j FROM JobOpening j WHERE j.active = true AND " +
           "(:type IS NULL OR j.type = :type) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%')))")
    Page<JobOpening> searchJobs(
        @Param("type") OpportunityType type,
        @Param("location") String location,
        @Param("title") String title,
        Pageable pageable
    );

    @Query("SELECT j FROM JobOpening j WHERE j.active = true AND j.applicationDeadline >= :today")
    List<JobOpening> findActiveNotExpired(@Param("today") LocalDate today);
}

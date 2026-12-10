package com.industryx.portal.repository;

import com.industryx.portal.entity.StudentProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUserId(Long userId);
    Optional<StudentProfile> findByShareableProfileToken(String token);

    @Query("SELECT s FROM StudentProfile s WHERE " +
           "(:branch IS NULL OR s.branch = :branch) AND " +
           "(:year IS NULL OR s.yearOfStudy = :year) AND " +
           "(:minCgpa IS NULL OR s.cgpa >= :minCgpa)")
    Page<StudentProfile> findWithFilters(
        @Param("branch") String branch,
        @Param("year") Integer year,
        @Param("minCgpa") Double minCgpa,
        Pageable pageable
    );

    @Query("SELECT s FROM StudentProfile s JOIN s.skills sk WHERE sk.name = :skillName")
    Page<StudentProfile> findBySkillName(@Param("skillName") String skillName, Pageable pageable);

    @Query("SELECT COUNT(s) FROM StudentProfile s")
    long countAll();
}

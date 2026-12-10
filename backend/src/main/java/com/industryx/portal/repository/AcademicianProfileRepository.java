package com.industryx.portal.repository;

import com.industryx.portal.entity.AcademicianProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcademicianProfileRepository extends JpaRepository<AcademicianProfile, Long> {
    Optional<AcademicianProfile> findByUserId(Long userId);
}

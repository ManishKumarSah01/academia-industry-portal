package com.industryx.portal.repository;

import com.industryx.portal.entity.Mentorship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MentorshipRepository extends JpaRepository<Mentorship, Long> {
    Page<Mentorship> findByStudentId(Long studentId, Pageable pageable);
    Page<Mentorship> findByMentorId(Long mentorId, Pageable pageable);
}

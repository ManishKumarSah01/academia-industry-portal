package com.industryx.portal.repository;

import com.industryx.portal.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findByActiveTrue();
    Page<Skill> findByCategoryIgnoreCase(String category, Pageable pageable);

    @Query("SELECT s.name, COUNT(ss) as cnt FROM Skill s " +
           "JOIN s.studentProfiles ss GROUP BY s.name ORDER BY cnt DESC")
    List<Object[]> findTopSkills(Pageable pageable);
}

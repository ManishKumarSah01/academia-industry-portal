package com.industryx.portal.service.impl;

import com.industryx.portal.dto.response.SkillMappingResponse;
import com.industryx.portal.entity.*;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.SkillMappingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Skill Mapping Engine
 *
 * Formula:
 *   Skill Weight       = 50%
 *   Assessment Score   = 20%
 *   Project Score      = 20%
 *   Certification Score = 10%
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SkillMappingServiceImpl implements SkillMappingService {

    private static final double SKILL_WEIGHT         = 0.50;
    private static final double ASSESSMENT_WEIGHT    = 0.20;
    private static final double PROJECT_WEIGHT       = 0.20;
    private static final double CERT_WEIGHT          = 0.10;

    private final StudentProfileRepository studentRepo;
    private final JobOpeningRepository jobRepo;
    private final AssessmentResultRepository assessmentResultRepo;
    private final SkillMappingRepository skillMappingRepo;

    @Override
    @Transactional
    public SkillMappingResponse computeMapping(Long studentId, Long jobId) {
        StudentProfile student = studentRepo.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        JobOpening job = jobRepo.findById(jobId)
            .orElseThrow(() -> new RuntimeException("Job not found"));

        return compute(student, job);
    }

    @Override
    @Transactional
    public List<SkillMappingResponse> computeAllMappingsForStudent(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        return jobRepo.findByActiveTrue(PageRequest.of(0, 100)).stream()
            .map(job -> compute(student, job))
            .sorted(Comparator.comparingDouble(SkillMappingResponse::getMatchPercentage).reversed())
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<SkillMappingResponse> getBestMatchesForStudent(Long studentId, int limit) {
        return computeAllMappingsForStudent(studentId).stream()
            .limit(limit)
            .collect(Collectors.toList());
    }

    private SkillMappingResponse compute(StudentProfile student, JobOpening job) {
        // --- Skill Score (50%) ---
        Set<String> studentSkillNames = student.getSkills().stream()
            .map(s -> s.getName().toLowerCase())
            .collect(Collectors.toSet());
        Set<String> requiredSkillNames = job.getRequiredSkills().stream()
            .map(s -> s.getName().toLowerCase())
            .collect(Collectors.toSet());

        double skillScore = 0.0;
        List<String> missingSkills = new ArrayList<>();
        if (!requiredSkillNames.isEmpty()) {
            long matched = requiredSkillNames.stream()
                .filter(studentSkillNames::contains)
                .count();
            skillScore = (double) matched / requiredSkillNames.size() * 100.0;
            missingSkills = requiredSkillNames.stream()
                .filter(s -> !studentSkillNames.contains(s))
                .collect(Collectors.toList());
        } else {
            skillScore = 100.0;
        }

        // --- Assessment Score (20%) ---
        Double avgAssessment = assessmentResultRepo.avgScoreByStudent(student.getId());
        double assessmentScore = avgAssessment != null ? avgAssessment : 0.0;

        // --- Project Score (20%) ---
        int projectCount = student.getProjects().size();
        double projectScore = Math.min(projectCount * 20.0, 100.0);

        // --- Certification Score (10%) ---
        int certCount = student.getCertificates().size();
        double certScore = Math.min(certCount * 25.0, 100.0);

        // --- Weighted Total ---
        double matchPercentage = (skillScore * SKILL_WEIGHT)
            + (assessmentScore * ASSESSMENT_WEIGHT)
            + (projectScore * PROJECT_WEIGHT)
            + (certScore * CERT_WEIGHT);

        // --- Persist ---
        SkillMapping mapping = skillMappingRepo
            .findByStudentIdAndJobId(student.getId(), job.getId())
            .orElse(SkillMapping.builder().student(student).job(job).build());

        mapping.setSkillScore(skillScore);
        mapping.setAssessmentScore(assessmentScore);
        mapping.setProjectScore(projectScore);
        mapping.setCertificationScore(certScore);
        mapping.setMatchPercentage(matchPercentage);
        mapping.setMissingSkills(String.join(",", missingSkills));
        mapping.setRecommendedCourses(generateCourseRecommendations(missingSkills));
        mapping.setRecommendedRoles(generateRoleRecommendations(requiredSkillNames));
        skillMappingRepo.save(mapping);

        // --- Build Response ---
        SkillMappingResponse response = new SkillMappingResponse();
        response.setStudentId(student.getId());
        response.setJobId(job.getId());
        response.setJobTitle(job.getTitle());
        response.setCompanyName(job.getCompany().getCompanyName());
        response.setMatchPercentage(Math.round(matchPercentage * 100.0) / 100.0);
        response.setSkillScore(Math.round(skillScore * 100.0) / 100.0);
        response.setAssessmentScore(Math.round(assessmentScore * 100.0) / 100.0);
        response.setProjectScore(Math.round(projectScore * 100.0) / 100.0);
        response.setCertificationScore(Math.round(certScore * 100.0) / 100.0);
        response.setMissingSkills(missingSkills);
        response.setRecommendedCourses(Arrays.asList(
            generateCourseRecommendations(missingSkills).split(",")));
        response.setRecommendedRoles(Arrays.asList(
            generateRoleRecommendations(requiredSkillNames).split(",")));
        return response;
    }

    private String generateCourseRecommendations(List<String> missingSkills) {
        // Simple rule-based recommendations
        List<String> courses = new ArrayList<>();
        for (String skill : missingSkills) {
            String s = skill.toLowerCase();
            if (s.contains("java"))       courses.add("Java Masterclass - Udemy");
            else if (s.contains("react")) courses.add("React - The Complete Guide");
            else if (s.contains("python")) courses.add("Python Bootcamp - Coursera");
            else if (s.contains("sql"))   courses.add("SQL for Data Science - edX");
            else if (s.contains("ml") || s.contains("machine")) courses.add("Machine Learning - Andrew Ng");
            else if (s.contains("cloud") || s.contains("aws")) courses.add("AWS Cloud Practitioner");
            else courses.add("LinkedIn Learning: " + skill);
        }
        return String.join(",", courses);
    }

    private String generateRoleRecommendations(Set<String> skills) {
        List<String> roles = new ArrayList<>();
        if (skills.stream().anyMatch(s -> s.contains("java") || s.contains("spring")))
            roles.add("Backend Developer");
        if (skills.stream().anyMatch(s -> s.contains("react") || s.contains("angular")))
            roles.add("Frontend Developer");
        if (skills.stream().anyMatch(s -> s.contains("python") || s.contains("ml")))
            roles.add("Data Scientist");
        if (skills.stream().anyMatch(s -> s.contains("sql") || s.contains("database")))
            roles.add("Database Administrator");
        if (skills.stream().anyMatch(s -> s.contains("aws") || s.contains("azure")))
            roles.add("Cloud Engineer");
        if (roles.isEmpty()) roles.add("Software Engineer");
        return String.join(",", roles);
    }
}

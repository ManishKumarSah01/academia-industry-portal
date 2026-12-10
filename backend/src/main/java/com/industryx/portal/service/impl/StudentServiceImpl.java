package com.industryx.portal.service.impl;

import com.industryx.portal.dto.request.StudentProfileRequest;
import com.industryx.portal.dto.response.*;
import com.industryx.portal.entity.*;
import com.industryx.portal.enums.ApplicationStatus;
import com.industryx.portal.enums.NotificationType;
import com.industryx.portal.exception.BadRequestException;
import com.industryx.portal.exception.DuplicateResourceException;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.NotificationService;
import com.industryx.portal.service.SkillMappingService;
import com.industryx.portal.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;
    private final SkillRepository skillRepo;
    private final JobOpeningRepository jobRepo;
    private final ApplicationRepository applicationRepo;
    private final NotificationService notificationService;
    private final SkillMappingService skillMappingService;

    @Override
    @Transactional
    public StudentProfileResponse createOrUpdateProfile(Long userId, StudentProfileRequest request) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        StudentProfile profile = studentProfileRepo.findByUserId(userId)
            .orElse(StudentProfile.builder().user(user).build());

        mapRequestToProfile(request, profile);

        if (profile.getShareableProfileToken() == null) {
            profile.setShareableProfileToken(UUID.randomUUID().toString().replace("-", ""));
        }

        return toResponse(studentProfileRepo.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(Long userId) {
        StudentProfile profile = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user " + userId));
        return toResponse(profile);
    }

    @Override
    @Transactional
    public ApplicationResponse applyForJob(Long userId, Long jobId, String coverLetter) {
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (applicationRepo.existsByStudentIdAndJobId(student.getId(), jobId)) {
            throw new DuplicateResourceException("Already applied for this position");
        }

        JobOpening job = jobRepo.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", jobId));

        if (!job.getActive()) {
            throw new BadRequestException("This position is no longer accepting applications");
        }

        // Compute match %
        SkillMappingResponse mapping = skillMappingService.computeMapping(student.getId(), jobId);

        Application application = Application.builder()
            .student(student)
            .job(job)
            .coverLetter(coverLetter)
            .matchPercentage(mapping.getMatchPercentage())
            .status(ApplicationStatus.APPLIED)
            .build();

        Application saved = applicationRepo.save(application);

        // Notify company
        notificationService.createNotification(
            job.getCompany().getUser(),
            "New Application Received",
            student.getUser().getFullName() + " applied for " + job.getTitle(),
            NotificationType.NEW_OPPORTUNITY,
            "/industry/applications/" + saved.getId()
        );

        return toApplicationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplications(Long userId, Pageable pageable) {
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return applicationRepo.findByStudentId(student.getId(), pageable)
            .map(this::toApplicationResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentProfileResponse> searchStudents(String branch, Integer year,
                                                        Double minCgpa, Pageable pageable) {
        return studentProfileRepo.findWithFilters(branch, year, minCgpa, pageable)
            .map(this::toResponse);
    }

    @Override
    @Transactional
    public void updateResumeUrl(Long userId, String resumeUrl) {
        StudentProfile profile = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        profile.setResumeUrl(resumeUrl);
        studentProfileRepo.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getPublicProfile(String token) {
        StudentProfile profile = studentProfileRepo.findByShareableProfileToken(token)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return toResponse(profile);
    }

    // ---- Mappers ----

    private void mapRequestToProfile(StudentProfileRequest request, StudentProfile profile) {
        if (request.getCollege() != null) profile.setCollege(request.getCollege());
        if (request.getInstitution() != null) profile.setInstitution(request.getInstitution());
        if (request.getBranch() != null) profile.setBranch(request.getBranch());
        if (request.getYearOfStudy() != null) profile.setYearOfStudy(request.getYearOfStudy());
        if (request.getCgpa() != null) profile.setCgpa(request.getCgpa());
        if (request.getGraduationYear() != null) profile.setGraduationYear(request.getGraduationYear());
        if (request.getBio() != null) profile.setBio(request.getBio());
        if (request.getPortfolioUrl() != null) profile.setPortfolioUrl(request.getPortfolioUrl());
        if (request.getLinkedinUrl() != null) profile.setLinkedinUrl(request.getLinkedinUrl());
        if (request.getGithubUrl() != null) profile.setGithubUrl(request.getGithubUrl());
        if (request.getCity() != null) profile.setCity(request.getCity());
        if (request.getState() != null) profile.setState(request.getState());

        if (request.getSkillIds() != null) {
            Set<Skill> skills = new HashSet<>(skillRepo.findAllById(request.getSkillIds()));
            profile.setSkills(skills);
        }
    }

    private StudentProfileResponse toResponse(StudentProfile p) {
        StudentProfileResponse r = new StudentProfileResponse();
        r.setId(p.getId());
        r.setUserId(p.getUser().getId());
        r.setFullName(p.getUser().getFullName());
        r.setEmail(p.getUser().getEmail());
        r.setPhone(p.getUser().getPhone());
        r.setProfilePicture(p.getUser().getProfilePicture());
        r.setCollege(p.getCollege());
        r.setInstitution(p.getInstitution());
        r.setBranch(p.getBranch());
        r.setYearOfStudy(p.getYearOfStudy());
        r.setCgpa(p.getCgpa());
        r.setGraduationYear(p.getGraduationYear());
        r.setBio(p.getBio());
        r.setResumeUrl(p.getResumeUrl());
        r.setPortfolioUrl(p.getPortfolioUrl());
        r.setLinkedinUrl(p.getLinkedinUrl());
        r.setGithubUrl(p.getGithubUrl());
        r.setCity(p.getCity());
        r.setState(p.getState());
        r.setOverallSkillScore(p.getOverallSkillScore());
        r.setShareableProfileToken(p.getShareableProfileToken());

        r.setSkills(p.getSkills().stream().map(s -> {
            SkillResponse sr = new SkillResponse();
            sr.setId(s.getId());
            sr.setName(s.getName());
            sr.setCategory(s.getCategory());
            return sr;
        }).collect(Collectors.toList()));

        r.setProjects(p.getProjects().stream().map(proj -> {
            ProjectResponse pr = new ProjectResponse();
            pr.setId(proj.getId());
            pr.setTitle(proj.getTitle());
            pr.setDescription(proj.getDescription());
            pr.setTechStack(proj.getTechStack());
            pr.setProjectUrl(proj.getProjectUrl());
            pr.setGithubUrl(proj.getGithubUrl());
            pr.setStartDate(proj.getStartDate());
            pr.setEndDate(proj.getEndDate());
            pr.setDomain(proj.getDomain());
            return pr;
        }).collect(Collectors.toList()));

        r.setCertificates(p.getCertificates().stream().map(cert -> {
            CertificateResponse cr = new CertificateResponse();
            cr.setId(cert.getId());
            cr.setName(cert.getName());
            cr.setIssuingOrganization(cert.getIssuingOrganization());
            cr.setIssueDate(cert.getIssueDate());
            cr.setExpiryDate(cert.getExpiryDate());
            cr.setCredentialUrl(cert.getCredentialUrl());
            cr.setDomain(cert.getDomain());
            return cr;
        }).collect(Collectors.toList()));

        return r;
    }

    ApplicationResponse toApplicationResponse(Application a) {
        ApplicationResponse r = new ApplicationResponse();
        r.setId(a.getId());
        r.setStudentId(a.getStudent().getId());
        r.setStudentName(a.getStudent().getUser().getFullName());
        r.setStudentEmail(a.getStudent().getUser().getEmail());
        r.setJobId(a.getJob().getId());
        r.setJobTitle(a.getJob().getTitle());
        r.setCompanyName(a.getJob().getCompany().getCompanyName());
        r.setStatus(a.getStatus());
        r.setCoverLetter(a.getCoverLetter());
        r.setMatchPercentage(a.getMatchPercentage());
        r.setInterviewDateTime(a.getInterviewDateTime());
        r.setInterviewLink(a.getInterviewLink());
        r.setReviewerNotes(a.getReviewerNotes());
        r.setOfferLetterUrl(a.getOfferLetterUrl());
        r.setAppliedAt(a.getAppliedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        return r;
    }
}

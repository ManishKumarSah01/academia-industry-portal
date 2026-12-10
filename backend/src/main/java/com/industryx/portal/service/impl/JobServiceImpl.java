package com.industryx.portal.service.impl;

import com.industryx.portal.dto.request.JobOpeningRequest;
import com.industryx.portal.dto.response.JobOpeningResponse;
import com.industryx.portal.dto.response.SkillResponse;
import com.industryx.portal.entity.*;
import com.industryx.portal.enums.ApplicationStatus;
import com.industryx.portal.enums.NotificationType;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.JobService;
import com.industryx.portal.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobOpeningRepository jobRepo;
    private final CompanyProfileRepository companyRepo;
    private final SkillRepository skillRepo;
    private final ApplicationRepository applicationRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public JobOpeningResponse createJob(Long companyUserId, JobOpeningRequest request) {
        CompanyProfile company = companyRepo.findByUserId(companyUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        JobOpening job = new JobOpening();
        mapRequest(request, job, company);
        JobOpening saved = jobRepo.save(job);

        // Notify students about new opportunity
        broadcastToStudents(saved);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public JobOpeningResponse updateJob(Long companyUserId, Long jobId, JobOpeningRequest request) {
        CompanyProfile company = companyRepo.findByUserId(companyUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        JobOpening job = jobRepo.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", jobId));

        if (!job.getCompany().getId().equals(company.getId())) {
            throw new RuntimeException("Not authorized to update this job");
        }
        mapRequest(request, job, company);
        return toResponse(jobRepo.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobOpeningResponse> getActiveJobs(Pageable pageable) {
        return jobRepo.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public JobOpeningResponse getJobById(Long jobId) {
        return toResponse(jobRepo.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job", jobId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobOpeningResponse> getJobsByCompany(Long companyUserId) {
        CompanyProfile company = companyRepo.findByUserId(companyUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        return jobRepo.findByCompanyIdAndActiveTrue(company.getId())
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateApplicationStatus(Long companyUserId, Long applicationId,
                                        ApplicationStatus status, String notes,
                                        String interviewLink, java.time.LocalDateTime interviewDateTime) {
        Application application = applicationRepo.findById(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

        application.setStatus(status);
        if (notes != null) application.setReviewerNotes(notes);
        if (interviewLink != null) application.setInterviewLink(interviewLink);
        if (interviewDateTime != null) application.setInterviewDateTime(interviewDateTime);

        applicationRepo.save(application);

        // Notify student
        String msg = buildStatusMessage(status, application.getJob().getTitle());
        notificationService.createNotification(
            application.getStudent().getUser(),
            "Application Status Update",
            msg,
            NotificationType.APPLICATION_UPDATE,
            "/student/applications"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<com.industryx.portal.dto.response.ApplicationResponse> getCompanyApplications(
            Long companyUserId, Pageable pageable) {
        CompanyProfile company = companyRepo.findByUserId(companyUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        return applicationRepo.findByJobCompanyId(company.getId(), pageable)
            .map(this::toAppResponse);
    }

    private void mapRequest(JobOpeningRequest req, JobOpening job, CompanyProfile company) {
        job.setCompany(company);
        job.setTitle(req.getTitle());
        job.setType(req.getType());
        job.setDescription(req.getDescription());
        job.setRequirements(req.getRequirements());
        job.setLocation(req.getLocation());
        job.setWorkMode(req.getWorkMode());
        job.setSalaryRange(req.getSalaryRange());
        job.setOpenings(req.getOpenings());
        job.setApplicationDeadline(req.getApplicationDeadline());
        job.setExperienceLevel(req.getExperienceLevel());
        job.setEligibilityCriteria(req.getEligibilityCriteria());
        job.setMinimumCgpa(req.getMinimumCgpa());
        job.setBranches(req.getBranches());
        job.setActive(true);

        if (req.getRequiredSkillIds() != null) {
            job.setRequiredSkills(new HashSet<>(skillRepo.findAllById(req.getRequiredSkillIds())));
        }
    }

    private void broadcastToStudents(JobOpening job) {
        // Notify first 50 active students (in production: use async + pagination)
        studentProfileRepo.findAll().stream().limit(50).forEach(student ->
            notificationService.createNotification(
                student.getUser(),
                "New Opportunity: " + job.getTitle(),
                job.getCompany().getCompanyName() + " posted a new " + job.getType().name().toLowerCase(),
                NotificationType.NEW_OPPORTUNITY,
                "/jobs/" + job.getId()
            )
        );
    }

    private String buildStatusMessage(ApplicationStatus status, String jobTitle) {
        return switch (status) {
            case UNDER_REVIEW -> "Your application for " + jobTitle + " is under review.";
            case SHORTLISTED -> "Congratulations! You've been shortlisted for " + jobTitle + ".";
            case INTERVIEW_SCHEDULED -> "Your interview for " + jobTitle + " has been scheduled.";
            case SELECTED -> "Great news! You've been selected for " + jobTitle + ".";
            case OFFER_RELEASED -> "An offer letter has been released for " + jobTitle + ".";
            case ACCEPTED -> "You have accepted the offer for " + jobTitle + ".";
            case REJECTED -> "Your application for " + jobTitle + " was not shortlisted this time.";
            default -> "Your application status for " + jobTitle + " has been updated.";
        };
    }

    public JobOpeningResponse toResponse(JobOpening job) {
        JobOpeningResponse r = new JobOpeningResponse();
        r.setId(job.getId());
        r.setCompanyId(job.getCompany().getId());
        r.setCompanyName(job.getCompany().getCompanyName());
        r.setCompanyLogo(job.getCompany().getLogoUrl());
        r.setTitle(job.getTitle());
        r.setType(job.getType());
        r.setDescription(job.getDescription());
        r.setRequirements(job.getRequirements());
        r.setLocation(job.getLocation());
        r.setWorkMode(job.getWorkMode());
        r.setSalaryRange(job.getSalaryRange());
        r.setOpenings(job.getOpenings());
        r.setApplicationDeadline(job.getApplicationDeadline());
        r.setExperienceLevel(job.getExperienceLevel());
        r.setEligibilityCriteria(job.getEligibilityCriteria());
        r.setMinimumCgpa(job.getMinimumCgpa());
        r.setBranches(job.getBranches());
        r.setActive(job.getActive());
        r.setCreatedAt(job.getCreatedAt());
        r.setRequiredSkills(job.getRequiredSkills().stream().map(s -> {
            SkillResponse sr = new SkillResponse();
            sr.setId(s.getId());
            sr.setName(s.getName());
            sr.setCategory(s.getCategory());
            return sr;
        }).collect(Collectors.toList()));
        return r;
    }

    private com.industryx.portal.dto.response.ApplicationResponse toAppResponse(Application a) {
        com.industryx.portal.dto.response.ApplicationResponse r =
            new com.industryx.portal.dto.response.ApplicationResponse();
        r.setId(a.getId());
        r.setStudentId(a.getStudent().getId());
        r.setStudentName(a.getStudent().getUser().getFullName());
        r.setStudentEmail(a.getStudent().getUser().getEmail());
        r.setJobId(a.getJob().getId());
        r.setJobTitle(a.getJob().getTitle());
        r.setCompanyName(a.getJob().getCompany().getCompanyName());
        r.setStatus(a.getStatus());
        r.setMatchPercentage(a.getMatchPercentage());
        r.setAppliedAt(a.getAppliedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        r.setInterviewDateTime(a.getInterviewDateTime());
        r.setInterviewLink(a.getInterviewLink());
        return r;
    }
}

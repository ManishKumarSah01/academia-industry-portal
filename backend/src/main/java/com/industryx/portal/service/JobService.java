package com.industryx.portal.service;

import com.industryx.portal.dto.request.JobOpeningRequest;
import com.industryx.portal.dto.response.ApplicationResponse;
import com.industryx.portal.dto.response.JobOpeningResponse;
import com.industryx.portal.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface JobService {
    JobOpeningResponse createJob(Long companyUserId, JobOpeningRequest request);
    JobOpeningResponse updateJob(Long companyUserId, Long jobId, JobOpeningRequest request);
    Page<JobOpeningResponse> getActiveJobs(Pageable pageable);
    JobOpeningResponse getJobById(Long jobId);
    List<JobOpeningResponse> getJobsByCompany(Long companyUserId);
    void updateApplicationStatus(Long companyUserId, Long applicationId, ApplicationStatus status,
                                  String notes, String interviewLink, LocalDateTime interviewDateTime);
    Page<ApplicationResponse> getCompanyApplications(Long companyUserId, Pageable pageable);
}

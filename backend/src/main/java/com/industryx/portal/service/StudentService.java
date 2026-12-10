package com.industryx.portal.service;

import com.industryx.portal.dto.request.StudentProfileRequest;
import com.industryx.portal.dto.response.ApplicationResponse;
import com.industryx.portal.dto.response.StudentProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentProfileResponse createOrUpdateProfile(Long userId, StudentProfileRequest request);
    StudentProfileResponse getProfile(Long userId);
    ApplicationResponse applyForJob(Long userId, Long jobId, String coverLetter);
    Page<ApplicationResponse> getApplications(Long userId, Pageable pageable);
    Page<StudentProfileResponse> searchStudents(String branch, Integer year, Double minCgpa, Pageable pageable);
    void updateResumeUrl(Long userId, String resumeUrl);
    StudentProfileResponse getPublicProfile(String token);
}

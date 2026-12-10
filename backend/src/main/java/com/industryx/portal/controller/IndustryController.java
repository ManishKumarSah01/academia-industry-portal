package com.industryx.portal.controller;

import com.industryx.portal.dto.request.JobOpeningRequest;
import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.dto.response.ApplicationResponse;
import com.industryx.portal.dto.response.JobOpeningResponse;
import com.industryx.portal.dto.response.StudentProfileResponse;
import com.industryx.portal.enums.ApplicationStatus;
import com.industryx.portal.repository.CompanyProfileRepository;
import com.industryx.portal.repository.UserRepository;
import com.industryx.portal.service.JobService;
import com.industryx.portal.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/industry")
@RequiredArgsConstructor
@Tag(name = "Industry", description = "Industry/Company module endpoints")
@SecurityRequirement(name = "bearerAuth")
public class IndustryController {

    private final JobService jobService;
    private final StudentService studentService;
    private final UserRepository userRepo;

    @PostMapping("/jobs")
    @Operation(summary = "Post a new job or internship")
    public ResponseEntity<ApiResponse<JobOpeningResponse>> postJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody JobOpeningRequest request) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Job posted successfully",
            jobService.createJob(userId, request)));
    }

    @PutMapping("/jobs/{jobId}")
    @Operation(summary = "Update a job posting")
    public ResponseEntity<ApiResponse<JobOpeningResponse>> updateJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId,
            @Valid @RequestBody JobOpeningRequest request) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Job updated",
            jobService.updateJob(userId, jobId, request)));
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get all jobs posted by this company")
    public ResponseEntity<ApiResponse<List<JobOpeningResponse>>> getMyJobs(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(jobService.getJobsByCompany(userId)));
    }

    @GetMapping("/applications")
    @Operation(summary = "Get all applications for company jobs")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(
            jobService.getCompanyApplications(userId, PageRequest.of(page, size))));
    }

    @PatchMapping("/applications/{applicationId}/status")
    @Operation(summary = "Update application status (shortlist, schedule interview, offer)")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long applicationId,
            @RequestBody Map<String, String> body) {
        Long userId = getUserId(userDetails);
        ApplicationStatus status = ApplicationStatus.valueOf(body.get("status"));
        String notes = body.get("notes");
        String interviewLink = body.get("interviewLink");
        LocalDateTime interviewDateTime = body.containsKey("interviewDateTime")
            ? LocalDateTime.parse(body.get("interviewDateTime")) : null;

        jobService.updateApplicationStatus(userId, applicationId, status, notes, interviewLink, interviewDateTime);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", null));
    }

    @GetMapping("/students")
    @Operation(summary = "Search students by filters")
    public ResponseEntity<ApiResponse<Page<StudentProfileResponse>>> searchStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Double minCgpa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            studentService.searchStudents(branch, year, minCgpa, PageRequest.of(page, size))));
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found")).getId();
    }
}

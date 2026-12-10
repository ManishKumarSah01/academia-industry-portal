package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.entity.User;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin panel endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepo;
    private final CompanyProfileRepository companyRepo;
    private final AcademicianProfileRepository academicianRepo;
    private final JobOpeningRepository jobRepo;
    private final StudentProfileRepository studentRepo;

    @GetMapping("/users")
    @Operation(summary = "Get all users with pagination")
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            userRepo.findAll(PageRequest.of(page, size))));
    }

    @PatchMapping("/users/{userId}/toggle")
    @Operation(summary = "Enable or disable a user account")
    public ResponseEntity<ApiResponse<Void>> toggleUser(@PathVariable Long userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setEnabled(!user.getEnabled());
        userRepo.save(user);
        return ResponseEntity.ok(ApiResponse.success("User status toggled", null));
    }

    @PatchMapping("/companies/{companyId}/approve")
    @Operation(summary = "Approve a company registration")
    public ResponseEntity<ApiResponse<Void>> approveCompany(@PathVariable Long companyId) {
        companyRepo.findById(companyId).ifPresentOrElse(
            company -> { company.setApproved(true); companyRepo.save(company); },
            () -> { throw new ResourceNotFoundException("Company", companyId); }
        );
        return ResponseEntity.ok(ApiResponse.success("Company approved", null));
    }

    @PatchMapping("/academicians/{academicianId}/approve")
    @Operation(summary = "Approve an academician registration")
    public ResponseEntity<ApiResponse<Void>> approveAcademician(@PathVariable Long academicianId) {
        academicianRepo.findById(academicianId).ifPresentOrElse(
            ac -> { ac.setApproved(true); academicianRepo.save(ac); },
            () -> { throw new ResourceNotFoundException("Academician", academicianId); }
        );
        return ResponseEntity.ok(ApiResponse.success("Academician approved", null));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get system-level statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(Map.of(
            "totalUsers", userRepo.count(),
            "totalStudents", studentRepo.count(),
            "totalCompanies", companyRepo.count(),
            "totalAcademicians", academicianRepo.count(),
            "totalJobs", jobRepo.count()
        )));
    }

    @DeleteMapping("/jobs/{jobId}")
    @Operation(summary = "Remove a job posting")
    public ResponseEntity<ApiResponse<Void>> removeJob(@PathVariable Long jobId) {
        jobRepo.deleteById(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job removed", null));
    }
}

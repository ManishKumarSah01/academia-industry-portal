package com.industryx.portal.controller;

import com.industryx.portal.dto.request.StudentProfileRequest;
import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.dto.response.ApplicationResponse;
import com.industryx.portal.dto.response.SkillMappingResponse;
import com.industryx.portal.dto.response.StudentProfileResponse;
import com.industryx.portal.repository.UserRepository;
import com.industryx.portal.repository.StudentProfileRepository;
import com.industryx.portal.service.SkillMappingService;
import com.industryx.portal.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
@Tag(name = "Student", description = "Student module endpoints")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;
    private final SkillMappingService skillMappingService;
    private final UserRepository userRepo;
    private final StudentProfileRepository studentProfileRepo;

    @GetMapping("/profile")
    @Operation(summary = "Get current student profile")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(studentService.getProfile(userId)));
    }

    @PutMapping("/profile")
    @Operation(summary = "Create or update student profile")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody StudentProfileRequest request) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
            studentService.createOrUpdateProfile(userId, request)));
    }

    @PostMapping("/apply/{jobId}")
    @Operation(summary = "Apply for a job or internship")
    public ResponseEntity<ApiResponse<ApplicationResponse>> apply(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId,
            @RequestBody Map<String, String> body) {
        Long userId = getUserId(userDetails);
        String coverLetter = body.getOrDefault("coverLetter", "");
        return ResponseEntity.ok(ApiResponse.success("Application submitted",
            studentService.applyForJob(userId, jobId, coverLetter)));
    }

    @GetMapping("/applications")
    @Operation(summary = "Get student applications with status tracking")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(
            studentService.getApplications(userId, PageRequest.of(page, size))));
    }

    @GetMapping("/skill-gap")
    @Operation(summary = "Get skill gap analysis and match percentages")
    public ResponseEntity<ApiResponse<List<SkillMappingResponse>>> getSkillGap(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "10") int limit) {
        Long userId = getUserId(userDetails);
        Long studentId = getStudentId(userId);
        return ResponseEntity.ok(ApiResponse.success(
            skillMappingService.getBestMatchesForStudent(studentId, limit)));
    }

    @GetMapping("/skill-gap/{jobId}")
    @Operation(summary = "Get skill mapping for a specific job")
    public ResponseEntity<ApiResponse<SkillMappingResponse>> getSkillGapForJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId) {
        Long userId = getUserId(userDetails);
        Long studentId = getStudentId(userId);
        return ResponseEntity.ok(ApiResponse.success(
            skillMappingService.computeMapping(studentId, jobId)));
    }

    // Public shareable profile
    @GetMapping("/public/{token}")
    @Operation(summary = "View public student portfolio by shareable token")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getPublicProfile(@PathVariable String token) {
        return ResponseEntity.ok(ApiResponse.success(studentService.getPublicProfile(token)));
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"))
            .getId();
    }

    private Long getStudentId(Long userId) {
        return studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new com.industryx.portal.exception.ResourceNotFoundException("Student profile not found"))
            .getId();
    }
}

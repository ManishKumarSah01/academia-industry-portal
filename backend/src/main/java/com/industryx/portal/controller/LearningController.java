package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.entity.*;
import com.industryx.portal.exception.BadRequestException;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/programs")
@RequiredArgsConstructor
@Tag(name = "Learning Programs", description = "Training, workshops, hackathon endpoints")
public class LearningController {

    private final LearningProgramRepository programRepo;
    private final LearningEnrollmentRepository enrollmentRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;

    @GetMapping
    @Operation(summary = "Browse all learning programs")
    public ResponseEntity<ApiResponse<Page<LearningProgram>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            programRepo.findByActiveTrue(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get program details")
    public ResponseEntity<ApiResponse<LearningProgram>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
            programRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", id))));
    }

    @PostMapping("/{id}/enroll")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Enroll student in a learning program")
    public ResponseEntity<ApiResponse<Map<String, Object>>> enroll(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        LearningProgram program = programRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Program", id));

        if (enrollmentRepo.existsByStudentIdAndProgramId(student.getId(), id)) {
            throw new BadRequestException("Already enrolled in this program");
        }

        LearningEnrollment enrollment = LearningEnrollment.builder()
            .student(student)
            .program(program)
            .status("ENROLLED")
            .progressPercentage(0)
            .build();

        LearningEnrollment saved = enrollmentRepo.save(enrollment);
        return ResponseEntity.ok(ApiResponse.success("Enrolled successfully",
            Map.of("enrollmentId", saved.getId(), "status", saved.getStatus())));
    }

    @GetMapping("/my-enrollments")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get enrollments for current student")
    public ResponseEntity<ApiResponse<Page<LearningEnrollment>>> getMyEnrollments(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        return ResponseEntity.ok(ApiResponse.success(
            enrollmentRepo.findByStudentId(student.getId(), PageRequest.of(page, size))));
    }
}

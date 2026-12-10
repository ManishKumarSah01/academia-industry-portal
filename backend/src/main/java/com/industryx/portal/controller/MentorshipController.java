package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.entity.*;
import com.industryx.portal.enums.NotificationType;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.NotificationService;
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
@RequestMapping("/mentorship")
@RequiredArgsConstructor
@Tag(name = "Mentorship", description = "Mentorship program endpoints")
@SecurityRequirement(name = "bearerAuth")
public class MentorshipController {

    private final MentorshipRepository mentorshipRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    @PostMapping("/request")
    @Operation(summary = "Student requests a mentorship")
    public ResponseEntity<ApiResponse<Map<String, Object>>> requestMentorship(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> body) {

        Long userId = getUserId(userDetails);
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        Long mentorId = Long.parseLong(body.get("mentorUserId").toString());
        User mentor = userRepo.findById(mentorId)
            .orElseThrow(() -> new ResourceNotFoundException("Mentor", mentorId));

        Mentorship mentorship = Mentorship.builder()
            .student(student)
            .mentor(mentor)
            .goal(body.getOrDefault("goal", "").toString())
            .domain(body.getOrDefault("domain", "").toString())
            .status("REQUESTED")
            .sessionsCompleted(0)
            .build();

        Mentorship saved = mentorshipRepo.save(mentorship);

        notificationService.createNotification(
            mentor,
            "New Mentorship Request",
            student.getUser().getFullName() + " has requested mentorship",
            NotificationType.MENTORSHIP_INVITATION,
            "/mentor/requests/" + saved.getId()
        );

        return ResponseEntity.ok(ApiResponse.success("Mentorship request sent",
            Map.of("mentorshipId", saved.getId(), "status", saved.getStatus())));
    }

    @GetMapping("/my-mentorships")
    @Operation(summary = "Get mentorships for current user")
    public ResponseEntity<ApiResponse<Page<Mentorship>>> getMyMentorships(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getUserId(userDetails);
        StudentProfile student = studentProfileRepo.findByUserId(userId).orElse(null);
        if (student != null) {
            return ResponseEntity.ok(ApiResponse.success(
                mentorshipRepo.findByStudentId(student.getId(), PageRequest.of(page, size))));
        }
        return ResponseEntity.ok(ApiResponse.success(
            mentorshipRepo.findByMentorId(userId, PageRequest.of(page, size))));
    }

    @PatchMapping("/{id}/accept")
    @Operation(summary = "Mentor accepts a mentorship request")
    public ResponseEntity<ApiResponse<Void>> acceptMentorship(@PathVariable Long id) {
        Mentorship m = mentorshipRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Mentorship", id));
        m.setStatus("ACTIVE");
        mentorshipRepo.save(m);
        notificationService.createNotification(
            m.getStudent().getUser(),
            "Mentorship Accepted",
            m.getMentor().getFullName() + " accepted your mentorship request",
            NotificationType.MENTORSHIP_INVITATION,
            "/student/mentorship"
        );
        return ResponseEntity.ok(ApiResponse.success("Mentorship accepted", null));
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
    }
}

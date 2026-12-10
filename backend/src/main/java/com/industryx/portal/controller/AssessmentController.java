package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.dto.response.AssessmentResponse;
import com.industryx.portal.dto.response.AnswerOptionResponse;
import com.industryx.portal.dto.response.QuestionResponse;
import com.industryx.portal.entity.*;
import com.industryx.portal.enums.NotificationType;
import com.industryx.portal.exception.BadRequestException;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/assessments")
@RequiredArgsConstructor
@Tag(name = "Skill Assessment", description = "MCQ Assessment engine endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AssessmentController {

    private final AssessmentRepository assessmentRepo;
    private final AssessmentResultRepository resultRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get all available assessments")
    public ResponseEntity<ApiResponse<List<AssessmentResponse>>> getAllAssessments() {
        List<AssessmentResponse> assessments = assessmentRepo.findByActiveTrue()
            .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(assessments));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assessment details with questions")
    public ResponseEntity<ApiResponse<AssessmentResponse>> getAssessment(@PathVariable Long id) {
        Assessment assessment = assessmentRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Assessment", id));
        return ResponseEntity.ok(ApiResponse.success(toResponse(assessment)));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit assessment answers and receive score")
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitAssessment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Integer> answers) {

        Assessment assessment = assessmentRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Assessment", id));

        Long userId = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (resultRepo.findByStudentIdAndAssessmentId(student.getId(), id).isPresent()) {
            throw new BadRequestException("You have already completed this assessment");
        }

        // Auto-score
        int totalMarks = 0;
        int scored = 0;
        for (Question q : assessment.getQuestions()) {
            int marks = q.getMarks() != null ? q.getMarks() : 1;
            totalMarks += marks;
            Integer submitted = answers.get(String.valueOf(q.getId()));
            if (submitted != null && submitted.equals(q.getCorrectOptionIndex())) {
                scored += marks;
            }
        }

        double percentage = totalMarks > 0 ? (double) scored / totalMarks * 100.0 : 0.0;
        boolean passed = assessment.getPassingScore() != null
            && percentage >= assessment.getPassingScore();

        AssessmentResult result = AssessmentResult.builder()
            .student(student)
            .assessment(assessment)
            .score(scored)
            .totalMarks(totalMarks)
            .percentage(Math.round(percentage * 100.0) / 100.0)
            .passed(passed)
            .build();
        resultRepo.save(result);

        // Update overall skill score
        Double avg = resultRepo.avgScoreByStudent(student.getId());
        student.setOverallSkillScore(avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0);
        studentProfileRepo.save(student);

        // Notify student
        notificationService.createNotification(
            student.getUser(),
            "Assessment Completed",
            "You scored " + scored + "/" + totalMarks + " (" + String.format("%.1f", percentage) + "%) in " + assessment.getTitle(),
            NotificationType.GENERAL,
            "/student/assessments"
        );

        Map<String, Object> response = new HashMap<>();
        response.put("score", scored);
        response.put("totalMarks", totalMarks);
        response.put("percentage", percentage);
        response.put("passed", passed);
        response.put("assessmentTitle", assessment.getTitle());

        return ResponseEntity.ok(ApiResponse.success("Assessment submitted", response));
    }

    @GetMapping("/my-results")
    @Operation(summary = "Get assessment results for current student")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyResults(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
        StudentProfile student = studentProfileRepo.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        List<Map<String, Object>> results = resultRepo.findByStudentId(student.getId()).stream()
            .map(r -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", r.getId());
                m.put("assessmentId", r.getAssessment().getId());
                m.put("assessmentTitle", r.getAssessment().getTitle());
                m.put("category", r.getAssessment().getCategory());
                m.put("score", r.getScore());
                m.put("totalMarks", r.getTotalMarks());
                m.put("percentage", r.getPercentage());
                m.put("passed", r.getPassed());
                m.put("completedAt", r.getCompletedAt());
                return m;
            }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(results));
    }

    private AssessmentResponse toResponse(Assessment a) {
        AssessmentResponse r = new AssessmentResponse();
        r.setId(a.getId());
        r.setTitle(a.getTitle());
        r.setCategory(a.getCategory());
        r.setDescription(a.getDescription());
        r.setTotalQuestions(a.getTotalQuestions());
        r.setDurationMinutes(a.getDurationMinutes());
        r.setPassingScore(a.getPassingScore());
        r.setMaxScore(a.getMaxScore());
        r.setActive(a.getActive());
        r.setCreatedAt(a.getCreatedAt());
        r.setQuestions(a.getQuestions().stream().map(q -> {
            QuestionResponse qr = new QuestionResponse();
            qr.setId(q.getId());
            qr.setQuestionText(q.getQuestionText());
            qr.setMarks(q.getMarks());
            qr.setDifficulty(q.getDifficulty());
            qr.setTopic(q.getTopic());
            qr.setOptions(q.getOptions().stream().map(opt -> {
                AnswerOptionResponse ao = new AnswerOptionResponse();
                ao.setId(opt.getId());
                ao.setOptionText(opt.getOptionText());
                ao.setOptionIndex(opt.getOptionIndex());
                return ao;
            }).collect(Collectors.toList()));
            return qr;
        }).collect(Collectors.toList()));
        return r;
    }
}

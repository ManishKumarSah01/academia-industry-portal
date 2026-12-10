package com.industryx.portal.dto.response;

import com.industryx.portal.enums.AssessmentCategory;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AssessmentResponse {
    private Long id;
    private String title;
    private AssessmentCategory category;
    private String description;
    private Integer totalQuestions;
    private Integer durationMinutes;
    private Integer passingScore;
    private Integer maxScore;
    private Boolean active;
    private List<QuestionResponse> questions;
    private LocalDateTime createdAt;
}

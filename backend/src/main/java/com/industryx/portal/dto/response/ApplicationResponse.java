package com.industryx.portal.dto.response;

import com.industryx.portal.enums.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private ApplicationStatus status;
    private String coverLetter;
    private Double matchPercentage;
    private LocalDateTime interviewDateTime;
    private String interviewLink;
    private String reviewerNotes;
    private String offerLetterUrl;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}

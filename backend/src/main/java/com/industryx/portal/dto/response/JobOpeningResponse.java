package com.industryx.portal.dto.response;

import com.industryx.portal.enums.OpportunityType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobOpeningResponse {
    private Long id;
    private Long companyId;
    private String companyName;
    private String companyLogo;
    private String title;
    private OpportunityType type;
    private String description;
    private String requirements;
    private String location;
    private String workMode;
    private String salaryRange;
    private Integer openings;
    private LocalDate applicationDeadline;
    private String experienceLevel;
    private String eligibilityCriteria;
    private List<SkillResponse> requiredSkills;
    private Double minimumCgpa;
    private String branches;
    private Boolean active;
    private LocalDateTime createdAt;
}

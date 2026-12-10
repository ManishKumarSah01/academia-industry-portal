package com.industryx.portal.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class SkillMappingResponse {
    private Long studentId;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private Double matchPercentage;
    private Double skillScore;
    private Double assessmentScore;
    private Double projectScore;
    private Double certificationScore;
    private List<String> missingSkills;
    private List<String> recommendedCourses;
    private List<String> recommendedRoles;
}

package com.industryx.portal.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.Set;

@Data
public class StudentProfileRequest {
    private String college;
    private String institution;
    private String branch;

    @Min(1) @Max(6)
    private Integer yearOfStudy;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private Double cgpa;

    private String graduationYear;
    private String bio;
    private String portfolioUrl;
    private String linkedinUrl;
    private String githubUrl;
    private String city;
    private String state;
    private Set<Long> skillIds;
}

package com.industryx.portal.dto.request;

import com.industryx.portal.enums.OpportunityType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class JobOpeningRequest {

    @NotBlank
    private String title;

    @NotNull
    private OpportunityType type;

    private String description;
    private String requirements;
    private String location;
    private String workMode;
    private String salaryRange;
    private Integer openings;

    @Future
    private LocalDate applicationDeadline;

    private String experienceLevel;
    private String eligibilityCriteria;
    private Set<Long> requiredSkillIds;
    private Double minimumCgpa;
    private String branches;
}

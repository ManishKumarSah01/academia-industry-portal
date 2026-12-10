package com.industryx.portal.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjectResponse {
    private Long id;
    private String title;
    private String description;
    private String techStack;
    private String projectUrl;
    private String githubUrl;
    private LocalDate startDate;
    private LocalDate endDate;
    private String domain;
}

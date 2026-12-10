package com.industryx.portal.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AnalyticsDashboardResponse {
    private Long totalStudents;
    private Long totalCompanies;
    private Long totalPlacements;
    private Long totalInternships;
    private Long activeJobs;
    private Long totalAcademicians;
    private Double placementPercentage;
    private Map<String, Long> branchWiseStudents;
    private Map<String, Long> applicationStatusDistribution;
    private List<Map<String, Object>> topSkills;
    private List<Map<String, Object>> monthlyPlacements;
    private List<Map<String, Object>> industryDistribution;
}

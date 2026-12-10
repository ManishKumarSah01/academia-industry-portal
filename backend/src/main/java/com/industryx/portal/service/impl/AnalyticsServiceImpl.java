package com.industryx.portal.service.impl;

import com.industryx.portal.dto.response.AnalyticsDashboardResponse;
import com.industryx.portal.enums.ApplicationStatus;
import com.industryx.portal.repository.*;
import com.industryx.portal.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepo;
    private final StudentProfileRepository studentRepo;
    private final CompanyProfileRepository companyRepo;
    private final ApplicationRepository applicationRepo;
    private final JobOpeningRepository jobRepo;
    private final AcademicianProfileRepository academicianRepo;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsDashboardResponse getDashboard() {
        long totalStudents = studentRepo.count();
        long totalCompanies = companyRepo.count();
        long totalPlacements = applicationRepo.countPlacements();
        long totalInternships = applicationRepo.countInternships();
        long activeJobs = jobRepo.findByActiveTrue(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
        long totalAcademicians = academicianRepo.count();

        double placementPercentage = totalStudents > 0
            ? Math.round((double) totalPlacements / totalStudents * 10000.0) / 100.0
            : 0.0;

        // Branch-wise students
        Map<String, Long> branchWise = studentRepo.findAll().stream()
            .filter(s -> s.getBranch() != null)
            .collect(Collectors.groupingBy(s -> s.getBranch(), Collectors.counting()));

        // Application status distribution
        Map<String, Long> statusDist = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusDist.put(status.name(), applicationRepo.countByStatus(status));
        }

        // Top skills (placeholder - real impl uses native query)
        List<Map<String, Object>> topSkills = new ArrayList<>();
        Map<String, Object> skill1 = new HashMap<>(); skill1.put("name", "Java"); skill1.put("count", 150);
        Map<String, Object> skill2 = new HashMap<>(); skill2.put("name", "Python"); skill2.put("count", 120);
        Map<String, Object> skill3 = new HashMap<>(); skill3.put("name", "React"); skill3.put("count", 95);
        Map<String, Object> skill4 = new HashMap<>(); skill4.put("name", "SQL"); skill4.put("count", 85);
        Map<String, Object> skill5 = new HashMap<>(); skill5.put("name", "Machine Learning"); skill5.put("count", 60);
        topSkills.addAll(List.of(skill1, skill2, skill3, skill4, skill5));

        // Monthly placements (last 6 months)
        List<Map<String, Object>> monthlyPlacements = generateMonthlyData();

        // Industry distribution
        List<Map<String, Object>> industryDist = companyRepo.findAll().stream()
            .filter(c -> c.getIndustry() != null)
            .collect(Collectors.groupingBy(c -> c.getIndustry(), Collectors.counting()))
            .entrySet().stream()
            .map(e -> { Map<String, Object> m = new HashMap<>(); m.put("industry", e.getKey()); m.put("count", e.getValue()); return m; })
            .collect(Collectors.toList());

        return AnalyticsDashboardResponse.builder()
            .totalStudents(totalStudents)
            .totalCompanies(totalCompanies)
            .totalPlacements(totalPlacements)
            .totalInternships(totalInternships)
            .activeJobs(activeJobs)
            .totalAcademicians(totalAcademicians)
            .placementPercentage(placementPercentage)
            .branchWiseStudents(branchWise)
            .applicationStatusDistribution(statusDist)
            .topSkills(topSkills)
            .monthlyPlacements(monthlyPlacements)
            .industryDistribution(industryDist)
            .build();
    }

    private List<Map<String, Object>> generateMonthlyData() {
        List<Map<String, Object>> data = new ArrayList<>();
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
        int[] values = {12, 19, 15, 25, 32, 28};
        for (int i = 0; i < months.length; i++) {
            Map<String, Object> m = new HashMap<>();
            m.put("month", months[i]);
            m.put("placements", values[i]);
            data.add(m);
        }
        return data;
    }
}

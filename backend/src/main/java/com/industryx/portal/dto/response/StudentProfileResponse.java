package com.industryx.portal.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class StudentProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String profilePicture;
    private String college;
    private String institution;
    private String branch;
    private Integer yearOfStudy;
    private Double cgpa;
    private String graduationYear;
    private String bio;
    private String resumeUrl;
    private String portfolioUrl;
    private String linkedinUrl;
    private String githubUrl;
    private String city;
    private String state;
    private List<SkillResponse> skills;
    private List<ProjectResponse> projects;
    private List<CertificateResponse> certificates;
    private Double overallSkillScore;
    private String shareableProfileToken;
}

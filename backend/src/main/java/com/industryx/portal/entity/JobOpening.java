package com.industryx.portal.entity;

import com.industryx.portal.enums.OpportunityType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "job_openings")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class JobOpening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyProfile company;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OpportunityType type = OpportunityType.JOB;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(length = 100)
    private String location;

    @Column(length = 50)
    private String workMode;

    @Column(length = 100)
    private String salaryRange;

    private Integer openings;

    private LocalDate applicationDeadline;

    @Column(length = 100)
    private String experienceLevel;

    @Column(columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "job_required_skills",
        joinColumns = @JoinColumn(name = "job_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @Builder.Default
    private Set<Skill> requiredSkills = new HashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    private Double minimumCgpa;

    @Column(length = 200)
    private String branches;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

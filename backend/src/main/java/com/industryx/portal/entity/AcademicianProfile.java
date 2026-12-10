package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "academician_profiles")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AcademicianProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 200)
    private String institution;

    @Column(length = 100)
    private String department;

    @Column(length = 100)
    private String designation;

    @Column(length = 100)
    private String qualification;

    private Integer experienceYears;

    @Column(columnDefinition = "TEXT")
    private String researchInterests;

    @Column(length = 500)
    private String googleScholarUrl;

    @Column(length = 500)
    private String researchGateUrl;

    @Column(length = 500)
    private String linkedinUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(nullable = false)
    @Builder.Default
    private Boolean approved = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "academician_skills",
        joinColumns = @JoinColumn(name = "academician_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @Builder.Default
    private Set<Skill> expertiseAreas = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

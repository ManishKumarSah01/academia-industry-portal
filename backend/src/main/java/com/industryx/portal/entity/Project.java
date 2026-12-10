package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String techStack;

    @Column(length = 500)
    private String projectUrl;

    @Column(length = 500)
    private String githubUrl;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(length = 100)
    private String domain;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

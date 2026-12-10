package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_enrollments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "program_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LearningEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private LearningProgram program;

    @Column(length = 50)
    @Builder.Default
    private String status = "ENROLLED";

    private Integer progressPercentage;

    @Column(length = 500)
    private String certificateUrl;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime enrolledAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

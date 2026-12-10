package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "assessment_results",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "assessment_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Boolean passed;
    private Integer timeTakenMinutes;

    @Column(columnDefinition = "TEXT")
    private String answerSnapshot;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime completedAt;
}

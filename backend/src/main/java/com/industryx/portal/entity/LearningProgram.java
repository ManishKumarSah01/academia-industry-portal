package com.industryx.portal.entity;

import com.industryx.portal.enums.OpportunityType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_programs")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LearningProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OpportunityType programType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private CompanyProfile company;

    @Column(length = 100)
    private String duration;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate applicationDeadline;

    private Integer maxParticipants;

    @Column(length = 100)
    private String mode;

    @Column(length = 200)
    private String location;

    @Column(length = 100)
    private String fees;

    private Boolean certificateProvided;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(columnDefinition = "TEXT")
    private String curriculum;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

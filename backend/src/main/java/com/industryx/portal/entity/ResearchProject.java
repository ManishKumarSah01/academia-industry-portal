package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "research_projects")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ResearchProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String domain;

    @Column(length = 50)
    @Builder.Default
    private String type = "RESEARCH";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by_user_id")
    private User postedBy;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(length = 50)
    @Builder.Default
    private String status = "OPEN";

    private Integer maxCollaborators;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(columnDefinition = "TEXT")
    private String outcomes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "research_collaborators",
        joinColumns = @JoinColumn(name = "research_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Builder.Default
    private Set<User> collaborators = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

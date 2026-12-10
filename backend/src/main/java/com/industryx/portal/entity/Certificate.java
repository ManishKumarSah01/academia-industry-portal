package com.industryx.portal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "certificates")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 200)
    private String issuingOrganization;

    private LocalDate issueDate;
    private LocalDate expiryDate;

    @Column(length = 500)
    private String credentialUrl;

    @Column(length = 100)
    private String credentialId;

    @Column(length = 100)
    private String domain;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

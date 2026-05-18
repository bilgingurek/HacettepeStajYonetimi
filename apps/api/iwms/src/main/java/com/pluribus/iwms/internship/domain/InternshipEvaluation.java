package com.pluribus.iwms.internship.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "internship_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternshipEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @Column(name = "supervisor_user_id", nullable = false)
    private Long supervisorUserId;

    @Column(name = "supervisor_email", nullable = false)
    private String supervisorEmail;

    @Column(name = "technical_skills", nullable = false)
    private Short technicalSkills;

    @Column(nullable = false)
    private Short communication;

    @Column(nullable = false)
    private Short punctuality;

    @Column(name = "overall_performance", nullable = false)
    private Short overallPerformance;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "signed_at", nullable = false)
    private Instant signedAt;
}

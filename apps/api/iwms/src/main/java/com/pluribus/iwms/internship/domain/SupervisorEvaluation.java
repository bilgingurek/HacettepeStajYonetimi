package com.pluribus.iwms.internship.domain;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import com.pluribus.iwms.internship.domain.enums.FinalDecision;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "supervisor_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupervisorEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supervisor_id", nullable = false)
    private User supervisor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EvaluationStatus status = EvaluationStatus.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "survey_answers", columnDefinition = "jsonb")
    private Map<String, Object> surveyAnswers;

    @Column(name = "attendance_rating")
    private Integer attendanceRating;

    @Column(name = "technical_competence_rating")
    private Integer technicalCompetenceRating;

    @Column(name = "professional_behavior_rating")
    private Integer professionalBehaviorRating;

    @Column(name = "communication_rating")
    private Integer communicationRating;

    @Column(name = "report_quality_rating")
    private Integer reportQualityRating;

    @Column(name = "overall_performance_rating")
    private Integer overallPerformanceRating;

    @Column(name = "supervisor_comments", columnDefinition = "TEXT")
    private String supervisorComments;

    @Enumerated(EnumType.STRING)
    @Column(name = "final_decision")
    private FinalDecision finalDecision;

    @Column(name = "is_signed", nullable = false)
    @Builder.Default
    private Boolean isSigned = false;

    @Column(name = "signed_by")
    private String signedBy;

    @Column(name = "signed_at")
    private Instant signedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public boolean isSubmitted() {
        return this.submittedAt != null;
    }

    public boolean canBeModified() {
        return !isSubmitted() && (this.status == EvaluationStatus.PENDING || this.status == EvaluationStatus.IN_REVIEW);
    }
}
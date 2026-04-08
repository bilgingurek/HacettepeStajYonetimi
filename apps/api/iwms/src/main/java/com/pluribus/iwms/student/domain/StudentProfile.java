package com.pluribus.iwms.student.domain;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "student_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "student_number", nullable = false, unique = true)
    private String studentNumber;

    @Column(nullable = false)
    private String department;

    @Column(name = "class_year", nullable = false)
    private Integer classYear;

    @Column(name = "program_type")
    private String programType;

    @Enumerated(EnumType.STRING)
    @Column(name = "mandatory_internship_eligibility_status", nullable = false)
    @Builder.Default
    private MandatoryInternshipEligibilityStatus mandatoryInternshipEligibilityStatus = MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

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
}


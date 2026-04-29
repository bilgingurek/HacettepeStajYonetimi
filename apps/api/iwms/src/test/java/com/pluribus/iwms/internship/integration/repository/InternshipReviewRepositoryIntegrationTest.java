package com.pluribus.iwms.internship.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("InternshipReviewRepository & InternshipRepository Integration Tests")
class InternshipReviewRepositoryIntegrationTest {

    @Autowired private InternshipRepository internshipRepository;
    @Autowired private InternshipReviewRepository internshipReviewRepository;
    @Autowired private EntityManager entityManager;

    private User reviewer;
    private StudentProfile student;

    @BeforeEach
    void setUp() {
        // Persist a user (reviewer) and a student profile so internships can be linked
        User reviewerUser = User.builder()
                .email("coordinator@cs.edu")
                .firstName("Ayse")
                .lastName("Yilmaz")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
        entityManager.persist(reviewerUser);

        User studentUser = User.builder()
                .email("student@cs.edu")
                .firstName("Can")
                .lastName("Yilmaz")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
        entityManager.persist(studentUser);

        StudentProfile profile = StudentProfile.builder()
                .user(studentUser)
                .studentNumber("22000001")
                .department("Computer Science")
                .classYear(3)
                .programType("BSc")
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();
        entityManager.persist(profile);
        entityManager.flush();

        this.reviewer = reviewerUser;
        this.student = profile;
    }

    private Internship internship(InternshipStatus status, CourseCode course) {
        return internshipRepository.save(Internship.builder()
                .student(student)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(course)
                .currentStatus(status)
                .title(course.name() + " internship")
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 8, 1))
                .workingDays(40)
                .build());
    }

    private InternshipReview review(Internship i, ReviewDecision decision, String message, Instant reviewedAt) {
        return internshipReviewRepository.save(InternshipReview.builder()
                .internship(i)
                .reviewerUserId(reviewer.getId())
                .reviewerEmail(reviewer.getEmail())
                .decision(decision)
                .message(message)
                .reviewedAt(reviewedAt)
                .build());
    }

    // -----------------------------------------------------------------------
    // InternshipRepository.findByCurrentStatusIn
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("findByCurrentStatusIn: yalnızca verilen statülerdeki internship'leri döner")
    void findByCurrentStatusIn_returnsMatchingStatuses() {
        Internship underReview = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        internship(InternshipStatus.APPROVED, CourseCode.BBM325);
        internship(InternshipStatus.DRAFT, CourseCode.BBM425);
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByCurrentStatusIn(
                List.of(InternshipStatus.UNDER_REVIEW));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(underReview.getId());
    }

    @Test
    @DisplayName("findByCurrentStatusIn: birden fazla statüyü kabul eder")
    void findByCurrentStatusIn_acceptsMultipleStatuses() {
        internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        internship(InternshipStatus.REVISION_REQUIRED, CourseCode.BBM425);
        internship(InternshipStatus.APPROVED, CourseCode.BBM325);
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByCurrentStatusIn(
                List.of(InternshipStatus.UNDER_REVIEW, InternshipStatus.REVISION_REQUIRED));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Internship::getCurrentStatus)
                .containsExactlyInAnyOrder(InternshipStatus.UNDER_REVIEW, InternshipStatus.REVISION_REQUIRED);
    }

    @Test
    @DisplayName("findByCurrentStatusIn: hiçbir kayıt eşleşmiyorsa boş liste döner")
    void findByCurrentStatusIn_noMatches_returnsEmpty() {
        internship(InternshipStatus.DRAFT, CourseCode.BBM325);
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByCurrentStatusIn(
                List.of(InternshipStatus.UNDER_REVIEW));

        assertThat(result).isEmpty();
    }

    // -----------------------------------------------------------------------
    // InternshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("findTopByInternshipIdOrderByReviewedAtDesc: en son review kaydını döner")
    void findTop_returnsLatestReview() {
        Internship i = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        review(i, ReviewDecision.REVISION_REQUIRED, "First pass", Instant.parse("2026-04-20T10:00:00Z"));
        InternshipReview latest = review(i, ReviewDecision.APPROVED, "All good now",
                Instant.parse("2026-04-25T10:00:00Z"));
        internshipReviewRepository.flush();

        Optional<InternshipReview> result = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(i.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(latest.getId());
        assertThat(result.get().getDecision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(result.get().getMessage()).isEqualTo("All good now");
    }

    @Test
    @DisplayName("findTopByInternshipIdOrderByReviewedAtDesc: review yoksa empty döner")
    void findTop_noReviews_returnsEmpty() {
        Internship i = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        internshipRepository.flush();

        Optional<InternshipReview> result = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(i.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findTopByInternshipIdOrderByReviewedAtDesc: doğru internship'in review'unu döner")
    void findTop_isolatedPerInternship() {
        Internship a = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        Internship b = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM425);

        review(a, ReviewDecision.APPROVED, "msg-a", Instant.parse("2026-04-20T10:00:00Z"));
        review(b, ReviewDecision.REJECTED, "msg-b", Instant.parse("2026-04-21T10:00:00Z"));
        internshipReviewRepository.flush();

        Optional<InternshipReview> resultA = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(a.getId());
        Optional<InternshipReview> resultB = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(b.getId());

        assertThat(resultA).isPresent();
        assertThat(resultA.get().getMessage()).isEqualTo("msg-a");
        assertThat(resultB).isPresent();
        assertThat(resultB.get().getMessage()).isEqualTo("msg-b");
    }

    // -----------------------------------------------------------------------
    // Persistence smoke test for InternshipReview
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("InternshipReview tüm alanlarıyla doğru persist edilir")
    void persistsAllFields() {
        Internship i = internship(InternshipStatus.UNDER_REVIEW, CourseCode.BBM325);
        Instant now = Instant.parse("2026-04-29T12:00:00Z");

        InternshipReview saved = review(i, ReviewDecision.REVISION_REQUIRED,
                "Please update working days.", now);
        internshipReviewRepository.flush();
        entityManager.clear();

        InternshipReview reloaded = internshipReviewRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getInternship().getId()).isEqualTo(i.getId());
        assertThat(reloaded.getReviewerUserId()).isEqualTo(reviewer.getId());
        assertThat(reloaded.getReviewerEmail()).isEqualTo(reviewer.getEmail());
        assertThat(reloaded.getDecision()).isEqualTo(ReviewDecision.REVISION_REQUIRED);
        assertThat(reloaded.getMessage()).isEqualTo("Please update working days.");
        assertThat(reloaded.getReviewedAt()).isEqualTo(now);
    }
}

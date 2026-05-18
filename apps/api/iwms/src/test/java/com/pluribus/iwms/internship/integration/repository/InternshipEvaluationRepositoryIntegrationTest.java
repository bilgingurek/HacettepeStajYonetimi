package com.pluribus.iwms.internship.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipEvaluation;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.internship.repository.InternshipEvaluationRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("InternshipEvaluationRepository Integration Tests")
class InternshipEvaluationRepositoryIntegrationTest {

    @Autowired private InternshipRepository internshipRepository;
    @Autowired private InternshipEvaluationRepository internshipEvaluationRepository;
    @Autowired private EntityManager entityManager;

    private User supervisor;
    private StudentProfile student;

    @BeforeEach
    void setUp() {
        User studentUser = User.builder()
                .email("student@cs.edu")
                .firstName("Can")
                .lastName("Yilmaz")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
        entityManager.persist(studentUser);

        User supervisorUser = User.builder()
                .email("supervisor@cs.edu")
                .firstName("Hasan")
                .lastName("Ozturk")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
        entityManager.persist(supervisorUser);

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

        this.student = profile;
        this.supervisor = supervisorUser;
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

    private InternshipEvaluation evaluation(Internship i, short ts, short comm, short pun, short overall, String comments, Instant signedAt) {
        return internshipEvaluationRepository.save(InternshipEvaluation.builder()
                .internship(i)
                .supervisorUserId(supervisor.getId())
                .supervisorEmail(supervisor.getEmail())
                .technicalSkills(ts)
                .communication(comm)
                .punctuality(pun)
                .overallPerformance(overall)
                .comments(comments)
                .signedAt(signedAt)
                .build());
    }

    @Test
    @DisplayName("findTopByInternshipIdOrderBySignedAtDesc: en son evaluation kaydını döner")
    void findTop_returnsLatestEvaluation() {
        Internship i = internship(InternshipStatus.WAITING_COMPANY_CONFIRMATION, CourseCode.BBM325);
        evaluation(i, (short) 3, (short) 3, (short) 3, (short) 3, "First", Instant.parse("2026-04-20T10:00:00Z"));
        InternshipEvaluation latest = evaluation(
                i, (short) 5, (short) 5, (short) 5, (short) 5, "Updated", Instant.parse("2026-04-25T10:00:00Z"));
        internshipEvaluationRepository.flush();

        Optional<InternshipEvaluation> result = internshipEvaluationRepository
                .findTopByInternshipIdOrderBySignedAtDesc(i.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(latest.getId());
        assertThat(result.get().getComments()).isEqualTo("Updated");
        assertThat(result.get().getOverallPerformance()).isEqualTo((short) 5);
    }

    @Test
    @DisplayName("findTopByInternshipIdOrderBySignedAtDesc: evaluation yoksa empty döner")
    void findTop_noEvaluations_returnsEmpty() {
        Internship i = internship(InternshipStatus.WAITING_COMPANY_CONFIRMATION, CourseCode.BBM325);
        internshipRepository.flush();

        Optional<InternshipEvaluation> result = internshipEvaluationRepository
                .findTopByInternshipIdOrderBySignedAtDesc(i.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findTopByInternshipIdOrderBySignedAtDesc: doğru internship'in evaluation'unu döner")
    void findTop_isolatedPerInternship() {
        Internship a = internship(InternshipStatus.WAITING_COMPANY_CONFIRMATION, CourseCode.BBM325);
        Internship b = internship(InternshipStatus.WAITING_COMPANY_CONFIRMATION, CourseCode.BBM425);

        evaluation(a, (short) 4, (short) 4, (short) 4, (short) 4, "for-a", Instant.parse("2026-04-20T10:00:00Z"));
        evaluation(b, (short) 2, (short) 2, (short) 2, (short) 2, "for-b", Instant.parse("2026-04-21T10:00:00Z"));
        internshipEvaluationRepository.flush();

        Optional<InternshipEvaluation> resultA = internshipEvaluationRepository
                .findTopByInternshipIdOrderBySignedAtDesc(a.getId());
        Optional<InternshipEvaluation> resultB = internshipEvaluationRepository
                .findTopByInternshipIdOrderBySignedAtDesc(b.getId());

        assertThat(resultA).isPresent();
        assertThat(resultA.get().getComments()).isEqualTo("for-a");
        assertThat(resultB).isPresent();
        assertThat(resultB.get().getComments()).isEqualTo("for-b");
    }

    @Test
    @DisplayName("InternshipEvaluation tüm alanlarıyla doğru persist edilir")
    void persistsAllFields() {
        Internship i = internship(InternshipStatus.WAITING_COMPANY_CONFIRMATION, CourseCode.BBM325);
        Instant now = Instant.parse("2026-04-29T12:00:00Z");

        InternshipEvaluation saved = evaluation(
                i, (short) 4, (short) 5, (short) 3, (short) 5, "Round trip.", now);
        internshipEvaluationRepository.flush();
        entityManager.clear();

        InternshipEvaluation reloaded = internshipEvaluationRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getInternship().getId()).isEqualTo(i.getId());
        assertThat(reloaded.getSupervisorUserId()).isEqualTo(supervisor.getId());
        assertThat(reloaded.getSupervisorEmail()).isEqualTo(supervisor.getEmail());
        assertThat(reloaded.getTechnicalSkills()).isEqualTo((short) 4);
        assertThat(reloaded.getCommunication()).isEqualTo((short) 5);
        assertThat(reloaded.getPunctuality()).isEqualTo((short) 3);
        assertThat(reloaded.getOverallPerformance()).isEqualTo((short) 5);
        assertThat(reloaded.getComments()).isEqualTo("Round trip.");
        assertThat(reloaded.getSignedAt()).isEqualTo(now);
    }
}

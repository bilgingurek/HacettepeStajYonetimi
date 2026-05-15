package com.pluribus.iwms.internship.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("InternshipRepository.findByStudentUserEmailAndCurrentStatusIn Integration Tests")
class StudentInternshipHistoryRepositoryIntegrationTest {

    @Autowired private InternshipRepository internshipRepository;
    @Autowired private EntityManager entityManager;

    private StudentProfile studentA;
    private StudentProfile studentB;

    @BeforeEach
    void setUp() {
        studentA = persistStudent("student-a@cs.edu", "22000001");
        studentB = persistStudent("student-b@cs.edu", "22000002");
        entityManager.flush();
    }

    private StudentProfile persistStudent(String email, String studentNumber) {
        User user = User.builder()
                .email(email)
                .firstName("First")
                .lastName("Last")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
        entityManager.persist(user);

        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .studentNumber(studentNumber)
                .department("Computer Science")
                .classYear(3)
                .programType("BSc")
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();
        entityManager.persist(profile);
        return profile;
    }

    private Internship internship(StudentProfile student, InternshipStatus status, CourseCode course) {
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

    @Test
    @DisplayName("yalnızca verilen öğrencinin ve verilen statülerdeki staj kayıtlarını döner")
    void filtersByEmailAndStatus() {
        Internship approvedA = internship(studentA, InternshipStatus.APPROVED, CourseCode.BBM325);
        internship(studentA, InternshipStatus.UNDER_REVIEW, CourseCode.BBM425); // not a history status
        internship(studentB, InternshipStatus.APPROVED, CourseCode.BBM325);      // different student
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByStudentUserEmailAndCurrentStatusIn(
                "student-a@cs.edu",
                List.of(InternshipStatus.APPROVED, InternshipStatus.REJECTED, InternshipStatus.COMPLETED, InternshipStatus.INVALIDATED)
        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(approvedA.getId());
    }

    @Test
    @DisplayName("birden fazla history statüsü filtresi çalışır")
    void supportsMultipleStatusFilter() {
        internship(studentA, InternshipStatus.APPROVED, CourseCode.BBM325);
        internship(studentA, InternshipStatus.REJECTED, CourseCode.BBM425);
        internship(studentA, InternshipStatus.COMPLETED, CourseCode.BBM325);
        internship(studentA, InternshipStatus.DRAFT, CourseCode.BBM425); // excluded
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByStudentUserEmailAndCurrentStatusIn(
                "student-a@cs.edu",
                List.of(InternshipStatus.APPROVED, InternshipStatus.REJECTED, InternshipStatus.COMPLETED, InternshipStatus.INVALIDATED)
        );

        assertThat(result).hasSize(3);
        assertThat(result).extracting(Internship::getCurrentStatus)
                .containsExactlyInAnyOrder(
                        InternshipStatus.APPROVED,
                        InternshipStatus.REJECTED,
                        InternshipStatus.COMPLETED);
    }

    @Test
    @DisplayName("hiç eşleşme yoksa boş liste döner")
    void noMatches_returnsEmpty() {
        internship(studentA, InternshipStatus.DRAFT, CourseCode.BBM325);
        internship(studentA, InternshipStatus.UNDER_REVIEW, CourseCode.BBM425);
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByStudentUserEmailAndCurrentStatusIn(
                "student-a@cs.edu",
                List.of(InternshipStatus.APPROVED, InternshipStatus.COMPLETED)
        );

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("bilinmeyen email için boş liste döner (öğrenci izolasyonu)")
    void unknownEmail_returnsEmpty() {
        internship(studentA, InternshipStatus.APPROVED, CourseCode.BBM325);
        internshipRepository.flush();

        List<Internship> result = internshipRepository.findByStudentUserEmailAndCurrentStatusIn(
                "ghost@cs.edu",
                List.of(InternshipStatus.APPROVED)
        );

        assertThat(result).isEmpty();
    }
}

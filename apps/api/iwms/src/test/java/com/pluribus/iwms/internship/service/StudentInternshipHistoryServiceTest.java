package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentInternshipHistoryService Unit Tests")
class StudentInternshipHistoryServiceTest {

    @Mock private InternshipRepository internshipRepository;
    @Mock private InternshipReviewRepository internshipReviewRepository;

    @InjectMocks private StudentInternshipHistoryService service;

    private static final String STUDENT_EMAIL = "student@cs.edu";
    private static final List<InternshipStatus> HISTORY_STATUSES = List.of(
            InternshipStatus.APPROVED,
            InternshipStatus.REJECTED,
            InternshipStatus.COMPLETED,
            InternshipStatus.INVALIDATED
    );

    private User studentUser;
    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        studentUser = User.builder()
                .id(13L)
                .email(STUDENT_EMAIL)
                .firstName("Can")
                .lastName("Yilmaz")
                .build();

        studentProfile = StudentProfile.builder()
                .id(1L)
                .user(studentUser)
                .studentNumber("22000001")
                .department("Computer Science")
                .classYear(3)
                .build();
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private Internship internship(Long id, InternshipStatus status, CourseCode course, Instant updatedAt) {
        Internship i = Internship.builder()
                .id(id)
                .student(studentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(course)
                .currentStatus(status)
                .title(course.name() + " title")
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 8, 1))
                .workingDays(40)
                .build();
        setField(i, "updatedAt", updatedAt);
        return i;
    }

    private InternshipReview review(Long internshipId, ReviewDecision decision, String message, Instant reviewedAt) {
        return InternshipReview.builder()
                .id(internshipId)
                .reviewerUserId(2L)
                .reviewerEmail("coordinator@cs.edu")
                .decision(decision)
                .message(message)
                .reviewedAt(reviewedAt)
                .build();
    }

    // -----------------------------------------------------------------------
    // getHistory
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getHistory(studentEmail)")
    class GetHistory {

        @Test
        @DisplayName("history statüslerini doğru parametre ile sorgular")
        void queriesRepositoryWithHistoryStatuses() {
            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of());

            service.getHistory(STUDENT_EMAIL);

            ArgumentCaptor<List<InternshipStatus>> captor = ArgumentCaptor.forClass(List.class);
            verify(internshipRepository).findByStudentUserEmailAndCurrentStatusIn(eq(STUDENT_EMAIL), captor.capture());
            assertThat(captor.getValue())
                    .containsExactlyInAnyOrderElementsOf(HISTORY_STATUSES);
        }

        @Test
        @DisplayName("hiç staj yoksa boş liste döner ve review repository çağrılmaz")
        void noInternships_returnsEmptyAndSkipsReviewLookup() {
            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of());

            List<InternshipHistoryItemResponse> result = service.getHistory(STUDENT_EMAIL);

            assertThat(result).isEmpty();
            verify(internshipReviewRepository, never()).findTopByInternshipIdOrderByReviewedAtDesc(any());
        }

        @Test
        @DisplayName("review yoksa decision/message/reviewer alanları null döner")
        void noReview_mapsReviewFieldsAsNull() {
            Internship i = internship(100L, InternshipStatus.APPROVED, CourseCode.BBM325,
                    Instant.parse("2026-04-26T10:00:00Z"));
            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of(i));
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.empty());

            List<InternshipHistoryItemResponse> result = service.getHistory(STUDENT_EMAIL);

            assertThat(result).hasSize(1);
            InternshipHistoryItemResponse item = result.get(0);
            assertThat(item.internshipId()).isEqualTo(100L);
            assertThat(item.courseCode()).isEqualTo(CourseCode.BBM325);
            assertThat(item.status()).isEqualTo(InternshipStatus.APPROVED);
            assertThat(item.reviewDecision()).isNull();
            assertThat(item.reviewMessage()).isNull();
            assertThat(item.reviewerEmail()).isNull();
            assertThat(item.reviewedAt()).isNull();
        }

        @Test
        @DisplayName("review varsa decision, message, reviewer, reviewedAt doğru maplenir")
        void withReview_mapsReviewFieldsCorrectly() {
            Internship i = internship(100L, InternshipStatus.REJECTED, CourseCode.BBM425,
                    Instant.parse("2026-04-26T10:00:00Z"));
            Instant reviewedAt = Instant.parse("2026-04-25T12:00:00Z");
            InternshipReview rev = review(100L, ReviewDecision.REJECTED, "Insufficient working days.", reviewedAt);

            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of(i));
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.of(rev));

            List<InternshipHistoryItemResponse> result = service.getHistory(STUDENT_EMAIL);

            assertThat(result).hasSize(1);
            InternshipHistoryItemResponse item = result.get(0);
            assertThat(item.reviewDecision()).isEqualTo(ReviewDecision.REJECTED);
            assertThat(item.reviewMessage()).isEqualTo("Insufficient working days.");
            assertThat(item.reviewerEmail()).isEqualTo("coordinator@cs.edu");
            assertThat(item.reviewedAt()).isEqualTo(reviewedAt);
        }

        @Test
        @DisplayName("birden fazla internship varsa hepsi maplenir ve updatedAt'a göre desc sıralanır")
        void multipleInternships_sortedByUpdatedAtDesc() {
            Internship older = internship(1L, InternshipStatus.COMPLETED, CourseCode.BBM325,
                    Instant.parse("2025-09-01T10:00:00Z"));
            Internship newer = internship(2L, InternshipStatus.APPROVED, CourseCode.BBM425,
                    Instant.parse("2026-04-15T10:00:00Z"));

            // Repository order: deliberately reversed to make sure the service sorts independently.
            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of(older, newer));
            lenient().when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(any()))
                    .thenReturn(Optional.empty());

            List<InternshipHistoryItemResponse> result = service.getHistory(STUDENT_EMAIL);

            assertThat(result).extracting(InternshipHistoryItemResponse::internshipId)
                    .containsExactly(2L, 1L);
        }

        @Test
        @DisplayName("tüm domain alanları (course, title, dates, workingDays, submittedAt) DTO'ya kopyalanır")
        void allDomainFieldsCopiedToDto() {
            Instant updatedAt = Instant.parse("2026-04-26T10:00:00Z");
            Internship i = internship(100L, InternshipStatus.COMPLETED, CourseCode.BBM325, updatedAt);
            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of(i));
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(any()))
                    .thenReturn(Optional.empty());

            InternshipHistoryItemResponse item = service.getHistory(STUDENT_EMAIL).get(0);

            assertThat(item.title()).isEqualTo("BBM325 title");
            assertThat(item.startDate()).isEqualTo(LocalDate.of(2026, 6, 1));
            assertThat(item.endDate()).isEqualTo(LocalDate.of(2026, 8, 1));
            assertThat(item.workingDays()).isEqualTo(40);
            assertThat(item.submittedAt()).isEqualTo(updatedAt);
        }

        @Test
        @DisplayName("her internship için review repository çağrılır")
        void reviewLookupHappensPerInternship() {
            Internship a = internship(1L, InternshipStatus.APPROVED, CourseCode.BBM325,
                    Instant.parse("2026-04-15T10:00:00Z"));
            Internship b = internship(2L, InternshipStatus.REJECTED, CourseCode.BBM425,
                    Instant.parse("2026-04-16T10:00:00Z"));

            when(internshipRepository.findByStudentUserEmailAndCurrentStatusIn(any(), any()))
                    .thenReturn(List.of(a, b));
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(any()))
                    .thenReturn(Optional.empty());

            service.getHistory(STUDENT_EMAIL);

            verify(internshipReviewRepository).findTopByInternshipIdOrderByReviewedAtDesc(1L);
            verify(internshipReviewRepository).findTopByInternshipIdOrderByReviewedAtDesc(2L);
        }
    }
}

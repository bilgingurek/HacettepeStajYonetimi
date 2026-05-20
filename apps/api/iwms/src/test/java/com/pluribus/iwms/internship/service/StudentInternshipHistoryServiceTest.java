package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.InternshipHistoryDetailResponse;
import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    @Mock private InternshipDocumentRepository internshipDocumentRepository;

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

    // -----------------------------------------------------------------------
    // getHistoryDetail
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getHistoryDetail(studentEmail, internshipId)")
    class GetHistoryDetail {

        private InternshipDocument doc(InternshipDocumentType type, String filename) {
            return InternshipDocument.builder()
                    .documentType(type)
                    .originalFilename(filename)
                    .build();
        }

        @Test
        @DisplayName("happy path: tüm alanlar (docs + review) DTO'ya kopyalanır")
        void happyPath_mapsEverything() {
            Internship i = internship(100L, InternshipStatus.COMPLETED, CourseCode.BBM325,
                    Instant.parse("2026-04-26T10:00:00Z"));
            i.setCompanyName("TechCo");
            i.setSupervisorName("Hasan Ozturk");
            i.setSupervisorEmail("supervisor@cs.edu");
            InternshipReview rev = review(100L, ReviewDecision.APPROVED, "Looks good.",
                    Instant.parse("2026-04-25T12:00:00Z"));

            when(internshipRepository.findById(100L)).thenReturn(Optional.of(i));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(100L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.of(doc(InternshipDocumentType.REPORT, "report.pdf")));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(100L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.of(rev));

            InternshipHistoryDetailResponse result = service.getHistoryDetail(STUDENT_EMAIL, 100L);

            assertThat(result.internshipId()).isEqualTo(100L);
            assertThat(result.courseCode()).isEqualTo(CourseCode.BBM325);
            assertThat(result.status()).isEqualTo(InternshipStatus.COMPLETED);
            assertThat(result.companyName()).isEqualTo("TechCo");
            assertThat(result.supervisorName()).isEqualTo("Hasan Ozturk");
            assertThat(result.supervisorEmail()).isEqualTo("supervisor@cs.edu");
            assertThat(result.reportUploaded()).isTrue();
            assertThat(result.reportFileName()).isEqualTo("report.pdf");
            assertThat(result.resultUploaded()).isFalse();
            assertThat(result.resultFileName()).isNull();
            assertThat(result.reviewDecision()).isEqualTo(ReviewDecision.APPROVED);
            assertThat(result.reviewMessage()).isEqualTo("Looks good.");
            assertThat(result.reviewerEmail()).isEqualTo("coordinator@cs.edu");
        }

        @Test
        @DisplayName("başka bir öğrencinin başvurusu için forbidden fırlatır")
        void differentStudent_throwsForbidden() {
            User otherStudent = User.builder()
                    .id(99L)
                    .email("other@cs.edu")
                    .firstName("Other")
                    .lastName("Student")
                    .build();
            StudentProfile otherProfile = StudentProfile.builder()
                    .id(2L)
                    .user(otherStudent)
                    .studentNumber("22000099")
                    .department("CS")
                    .classYear(2)
                    .build();
            Internship i = Internship.builder()
                    .id(100L)
                    .student(otherProfile)
                    .internshipType(InternshipType.MANDATORY)
                    .courseCode(CourseCode.BBM325)
                    .currentStatus(InternshipStatus.COMPLETED)
                    .build();
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(i));

            assertThatThrownBy(() -> service.getHistoryDetail(STUDENT_EMAIL, 100L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("forbidden");

            verify(internshipDocumentRepository, never()).findByInternshipIdAndDocumentType(any(), any());
            verify(internshipReviewRepository, never()).findTopByInternshipIdOrderByReviewedAtDesc(any());
        }

        @Test
        @DisplayName("history olmayan statü için notInHistory fırlatır")
        void notHistoryStatus_throwsNotInHistory() {
            Internship i = internship(100L, InternshipStatus.UNDER_REVIEW, CourseCode.BBM325,
                    Instant.parse("2026-04-26T10:00:00Z"));
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(i));

            assertThatThrownBy(() -> service.getHistoryDetail(STUDENT_EMAIL, 100L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("notInHistory");

            verify(internshipDocumentRepository, never()).findByInternshipIdAndDocumentType(any(), any());
        }

        @Test
        @DisplayName("internship bulunamazsa internshipNotFound fırlatır")
        void notFound_throwsInternshipNotFound() {
            when(internshipRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getHistoryDetail(STUDENT_EMAIL, 999L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipNotFound");
        }

        @Test
        @DisplayName("review yoksa review alanları null döner")
        void noReview_reviewFieldsNull() {
            Internship i = internship(100L, InternshipStatus.INVALIDATED, CourseCode.BBM425,
                    Instant.parse("2026-04-26T10:00:00Z"));
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(i));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.empty());

            InternshipHistoryDetailResponse result = service.getHistoryDetail(STUDENT_EMAIL, 100L);

            assertThat(result.reviewDecision()).isNull();
            assertThat(result.reviewMessage()).isNull();
            assertThat(result.reviewerEmail()).isNull();
            assertThat(result.reviewedAt()).isNull();
        }

        @Test
        @DisplayName("hiç doküman yoksa reportUploaded/resultUploaded false döner")
        void noDocuments_fieldsFalse() {
            Internship i = internship(100L, InternshipStatus.APPROVED, CourseCode.BBM325,
                    Instant.parse("2026-04-26T10:00:00Z"));
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(i));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(any()))
                    .thenReturn(Optional.empty());

            InternshipHistoryDetailResponse result = service.getHistoryDetail(STUDENT_EMAIL, 100L);

            assertThat(result.reportUploaded()).isFalse();
            assertThat(result.resultUploaded()).isFalse();
            assertThat(result.reportFileName()).isNull();
            assertThat(result.resultFileName()).isNull();
        }
    }
}

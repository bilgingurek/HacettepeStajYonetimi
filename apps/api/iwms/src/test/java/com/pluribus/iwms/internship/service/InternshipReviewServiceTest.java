package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.ApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.ApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.ReviewDecisionRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InternshipReviewService Unit Tests")
class InternshipReviewServiceTest {

    @Mock private InternshipRepository internshipRepository;
    @Mock private InternshipDocumentRepository internshipDocumentRepository;
    @Mock private InternshipReviewRepository internshipReviewRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudentNotificationRepository studentNotificationRepository;

    @InjectMocks private InternshipReviewService service;

    private User studentUser;
    private User reviewerUser;
    private StudentProfile studentProfile;
    private Internship internship;

    private static final String REVIEWER_EMAIL = "coordinator@cs.edu";

    @BeforeEach
    void setUp() {
        studentUser = User.builder()
                .id(13L)
                .email("student@cs.edu")
                .firstName("Can")
                .lastName("Yilmaz")
                .build();

        reviewerUser = User.builder()
                .id(2L)
                .email(REVIEWER_EMAIL)
                .firstName("Ayse")
                .lastName("Yilmaz")
                .build();

        studentProfile = StudentProfile.builder()
                .id(1L)
                .user(studentUser)
                .studentNumber("22000001")
                .department("Computer Science")
                .classYear(3)
                .build();

        internship = Internship.builder()
                .id(100L)
                .student(studentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.BBM325)
                .currentStatus(InternshipStatus.UNDER_REVIEW)
                .title("Backend Internship")
                .startDate(LocalDate.of(2026, 6, 15))
                .endDate(LocalDate.of(2026, 8, 15))
                .workingDays(45)
                .build();
        // updatedAt is set by @PreUpdate; for unit tests assign reflectively
        setField(internship, "updatedAt", Instant.parse("2026-04-26T10:00:00Z"));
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

    private ReviewDecisionRequest reviewRequest(ReviewDecision decision, String message) {
        ReviewDecisionRequest req = new ReviewDecisionRequest();
        setField(req, "decision", decision);
        setField(req, "message", message);
        return req;
    }

    private InternshipDocument document(InternshipDocumentType type, String filename) {
        return InternshipDocument.builder()
                .documentType(type)
                .originalFilename(filename)
                .build();
    }

    // -----------------------------------------------------------------------
    // listApplications
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("listApplications()")
    class ListApplications {

        @Test
        @DisplayName("WAITING_COMPANY_CONFIRMATION ve UNDER_REVIEW statüsündeki başvuruları summary olarak döner")
        void returnsCoordinatorVisibleApplications() {
            when(internshipRepository.findByCurrentStatusIn(
                    List.of(InternshipStatus.WAITING_COMPANY_CONFIRMATION, InternshipStatus.UNDER_REVIEW)))
                    .thenReturn(List.of(internship));

            List<ApplicationSummaryResponse> result = service.listApplications();

            assertThat(result).hasSize(1);
            ApplicationSummaryResponse summary = result.get(0);
            assertThat(summary.internshipId()).isEqualTo(100L);
            assertThat(summary.studentName()).isEqualTo("Can Yilmaz");
            assertThat(summary.studentNumber()).isEqualTo("22000001");
            assertThat(summary.studentEmail()).isEqualTo("student@cs.edu");
            assertThat(summary.studentUserId()).isEqualTo(13L);
            assertThat(summary.courseCode()).isEqualTo("BBM325");
            assertThat(summary.status()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            assertThat(summary.title()).isEqualTo("Backend Internship");
        }

        @Test
        @DisplayName("hiç başvuru yoksa boş liste döner")
        void noApplications_returnsEmptyList() {
            when(internshipRepository.findByCurrentStatusIn(any()))
                    .thenReturn(List.of());

            assertThat(service.listApplications()).isEmpty();
        }

        @Test
        @DisplayName("WAITING_COMPANY_CONFIRMATION ve UNDER_REVIEW statülerini sorgular")
        void queriesCoordinatorVisibleStatuses() {
            when(internshipRepository.findByCurrentStatusIn(any()))
                    .thenReturn(List.of());

            service.listApplications();

            verify(internshipRepository).findByCurrentStatusIn(
                    List.of(InternshipStatus.WAITING_COMPANY_CONFIRMATION, InternshipStatus.UNDER_REVIEW));
        }
    }

    // -----------------------------------------------------------------------
    // getDetail
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getDetail(internshipId)")
    class GetDetail {

        @Test
        @DisplayName("var olan başvurunun tüm detayını döner")
        void existingInternship_returnsFullDetail() {
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(100L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.of(document(InternshipDocumentType.REPORT, "report.pdf")));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(100L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.empty());

            ApplicationDetailResponse result = service.getDetail(100L);

            assertThat(result.internshipId()).isEqualTo(100L);
            assertThat(result.studentName()).isEqualTo("Can Yilmaz");
            assertThat(result.courseCode()).isEqualTo(CourseCode.BBM325);
            assertThat(result.status()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            assertThat(result.reportUploaded()).isTrue();
            assertThat(result.reportFileName()).isEqualTo("report.pdf");
            assertThat(result.resultUploaded()).isFalse();
            assertThat(result.resultFileName()).isNull();
            assertThat(result.reviewerEmail()).isNull();
            assertThat(result.reviewDecision()).isNull();
        }

        @Test
        @DisplayName("önceki review varsa reviewer ve karar bilgisi döner")
        void withPreviousReview_includesReviewFields() {
            InternshipReview previousReview = InternshipReview.builder()
                    .id(1L)
                    .internship(internship)
                    .reviewerUserId(2L)
                    .reviewerEmail(REVIEWER_EMAIL)
                    .decision(ReviewDecision.REVISION_REQUIRED)
                    .message("Add more detail.")
                    .reviewedAt(Instant.parse("2026-04-25T10:00:00Z"))
                    .build();

            when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(100L))
                    .thenReturn(Optional.of(previousReview));

            ApplicationDetailResponse result = service.getDetail(100L);

            assertThat(result.reviewerEmail()).isEqualTo(REVIEWER_EMAIL);
            assertThat(result.reviewDecision()).isEqualTo(ReviewDecision.REVISION_REQUIRED);
            assertThat(result.reviewMessage()).isEqualTo("Add more detail.");
            assertThat(result.reviewedAt()).isEqualTo(Instant.parse("2026-04-25T10:00:00Z"));
        }

        @Test
        @DisplayName("başvuru bulunamazsa internshipNotFound fırlatır")
        void notFound_throwsInternshipNotFound() {
            when(internshipRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getDetail(999L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipNotFound");
        }
    }

    // -----------------------------------------------------------------------
    // submitReview
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("submitReview(id, request, reviewerEmail)")
    class SubmitReview {

        @BeforeEach
        void mockHappyPath() {
            // Stubs are lenient so that early-throw tests (invalid state, missing
            // internship, missing reviewer) don't trip Mockito strict-mode.
            lenient().when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            lenient().when(userRepository.findByEmail(REVIEWER_EMAIL)).thenReturn(Optional.of(reviewerUser));
            lenient().when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            lenient().when(internshipReviewRepository.findTopByInternshipIdOrderByReviewedAtDesc(any()))
                    .thenReturn(Optional.empty());
        }

        @Test
        @DisplayName("APPROVED kararı statüyü COMPLETED yapar (supervisor zaten imzaladı)")
        void approveDecision_transitionsToCompleted() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "Looks good.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            assertThat(internship.getCurrentStatus()).isEqualTo(InternshipStatus.COMPLETED);
            verify(internshipRepository).save(internship);
        }

        @Test
        @DisplayName("REJECTED kararı statüyü REJECTED yapar")
        void rejectDecision_transitionsToRejected() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.REJECTED, "Doesn't meet criteria.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            assertThat(internship.getCurrentStatus()).isEqualTo(InternshipStatus.REJECTED);
        }

        @Test
        @DisplayName("REVISION_REQUIRED kararı statüyü REVISION_REQUIRED yapar")
        void revisionDecision_transitionsToRevisionRequired() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.REVISION_REQUIRED, "Please update title.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            assertThat(internship.getCurrentStatus()).isEqualTo(InternshipStatus.REVISION_REQUIRED);
        }

        @Test
        @DisplayName("review kaydı reviewer bilgisi ve timestamp ile persist edilir")
        void persistsReviewRecordWithReviewerAndTimestamp() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "Approved.");
            Instant before = Instant.now();

            service.submitReview(100L, req, REVIEWER_EMAIL);

            ArgumentCaptor<InternshipReview> captor = ArgumentCaptor.forClass(InternshipReview.class);
            verify(internshipReviewRepository).save(captor.capture());
            InternshipReview saved = captor.getValue();

            assertThat(saved.getInternship()).isSameAs(internship);
            assertThat(saved.getReviewerUserId()).isEqualTo(2L);
            assertThat(saved.getReviewerEmail()).isEqualTo(REVIEWER_EMAIL);
            assertThat(saved.getDecision()).isEqualTo(ReviewDecision.APPROVED);
            assertThat(saved.getMessage()).isEqualTo("Approved.");
            assertThat(saved.getReviewedAt()).isAfterOrEqualTo(before);
        }

        @Test
        @DisplayName("öğrenciye notification gönderir; başlık karara göre değişir")
        void sendsNotificationToStudent() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "Great.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            ArgumentCaptor<StudentNotification> captor = ArgumentCaptor.forClass(StudentNotification.class);
            verify(studentNotificationRepository).save(captor.capture());
            StudentNotification notification = captor.getValue();

            assertThat(notification.getRecipientUser()).isSameAs(studentUser);
            assertThat(notification.getCreatedBy()).isSameAs(reviewerUser);
            assertThat(notification.getTitle()).contains("BBM325").contains("approved");
            assertThat(notification.getMessage()).isEqualTo("Great.");
            assertThat(notification.getDispatchGroupId()).isNotBlank();
        }

        @Test
        @DisplayName("REJECTED için bildirim başlığı 'rejected' içerir")
        void rejectedNotificationTitleMentionsRejection() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.REJECTED, "Not eligible.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            ArgumentCaptor<StudentNotification> captor = ArgumentCaptor.forClass(StudentNotification.class);
            verify(studentNotificationRepository).save(captor.capture());
            assertThat(captor.getValue().getTitle()).contains("rejected");
        }

        @Test
        @DisplayName("REVISION_REQUIRED için bildirim başlığı 'revision' içerir")
        void revisionNotificationTitleMentionsRevision() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.REVISION_REQUIRED, "Update.");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            ArgumentCaptor<StudentNotification> captor = ArgumentCaptor.forClass(StudentNotification.class);
            verify(studentNotificationRepository).save(captor.capture());
            assertThat(captor.getValue().getTitle()).contains("revision");
        }

        @Test
        @DisplayName("message boş ise notification body fallback olarak title kullanır")
        void blankMessage_usesFallbackBody() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "  ");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            ArgumentCaptor<StudentNotification> captor = ArgumentCaptor.forClass(StudentNotification.class);
            verify(studentNotificationRepository).save(captor.capture());
            StudentNotification notification = captor.getValue();
            assertThat(notification.getMessage()).isNotBlank();
            // Fallback should not be just the user's whitespace input
            assertThat(notification.getMessage().trim()).isNotEmpty();
        }

        @Test
        @DisplayName("UNDER_REVIEW olmayan başvuru için invalidStateTransition fırlatır")
        void notUnderReview_throwsInvalidStateTransition() {
            internship.setCurrentStatus(InternshipStatus.APPROVED);
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.REJECTED, "msg");

            assertThatThrownBy(() -> service.submitReview(100L, req, REVIEWER_EMAIL))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("invalidStateTransition");

            verify(internshipRepository, never()).save(any());
            verify(internshipReviewRepository, never()).save(any());
            verify(studentNotificationRepository, never()).save(any());
        }

        @Test
        @DisplayName("başvuru bulunamazsa internshipNotFound fırlatır")
        void internshipNotFound_throws() {
            when(internshipRepository.findById(999L)).thenReturn(Optional.empty());
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "msg");

            assertThatThrownBy(() -> service.submitReview(999L, req, REVIEWER_EMAIL))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipNotFound");
        }

        @Test
        @DisplayName("reviewer email DB'de yoksa reviewerNotFound fırlatır")
        void reviewerNotFound_throws() {
            when(userRepository.findByEmail("ghost@cs.edu")).thenReturn(Optional.empty());
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "msg");

            assertThatThrownBy(() -> service.submitReview(100L, req, "ghost@cs.edu"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("reviewerNotFound");

            verify(internshipReviewRepository, never()).save(any());
            verify(studentNotificationRepository, never()).save(any());
        }

        @Test
        @DisplayName("başarılı review tek transaction'da: status save + review save + notification save")
        void successfulReview_persistsAllThreeSideEffects() {
            ReviewDecisionRequest req = reviewRequest(ReviewDecision.APPROVED, "ok");

            service.submitReview(100L, req, REVIEWER_EMAIL);

            verify(internshipRepository, times(1)).save(internship);
            verify(internshipReviewRepository, times(1)).save(any(InternshipReview.class));
            verify(studentNotificationRepository, times(1)).save(any(StudentNotification.class));
        }
    }
}

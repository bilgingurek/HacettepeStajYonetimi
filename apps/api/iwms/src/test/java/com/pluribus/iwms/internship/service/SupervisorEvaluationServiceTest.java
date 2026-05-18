package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipEvaluation;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.dto.SupervisorApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.SupervisorApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.SupervisorEvaluationRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipEvaluationRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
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
@DisplayName("SupervisorEvaluationService Unit Tests")
class SupervisorEvaluationServiceTest {

    @Mock private InternshipRepository internshipRepository;
    @Mock private InternshipDocumentRepository internshipDocumentRepository;
    @Mock private InternshipEvaluationRepository internshipEvaluationRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudentNotificationRepository studentNotificationRepository;

    @InjectMocks private SupervisorEvaluationService service;

    private static final String SUPERVISOR_EMAIL = "supervisor@cs.edu";

    private User studentUser;
    private User supervisorUser;
    private StudentProfile studentProfile;
    private Internship internship;

    @BeforeEach
    void setUp() {
        studentUser = User.builder()
                .id(13L)
                .email("student@cs.edu")
                .firstName("Can")
                .lastName("Yilmaz")
                .build();

        supervisorUser = User.builder()
                .id(7L)
                .email(SUPERVISOR_EMAIL)
                .firstName("Hasan")
                .lastName("Ozturk")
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
                .currentStatus(InternshipStatus.WAITING_COMPANY_CONFIRMATION)
                .title("Backend Internship")
                .startDate(LocalDate.of(2026, 6, 15))
                .endDate(LocalDate.of(2026, 8, 15))
                .workingDays(45)
                .companyName("TechCo")
                .supervisorEmail(SUPERVISOR_EMAIL)
                .supervisorName("Hasan Ozturk")
                .build();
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

    private SupervisorEvaluationRequest evaluationRequest(short ts, short comm, short pun, short overall, String comments) {
        SupervisorEvaluationRequest req = new SupervisorEvaluationRequest();
        setField(req, "technicalSkills", ts);
        setField(req, "communication", comm);
        setField(req, "punctuality", pun);
        setField(req, "overallPerformance", overall);
        setField(req, "comments", comments);
        return req;
    }

    // -----------------------------------------------------------------------
    // listApplications
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("listApplications()")
    class ListApplications {

        @Test
        @DisplayName("WAITING_COMPANY_CONFIRMATION statüsündeki başvuruları döner")
        void returnsWaitingCompanyConfirmationApplications() {
            when(internshipRepository.findByCurrentStatusIn(List.of(InternshipStatus.WAITING_COMPANY_CONFIRMATION)))
                    .thenReturn(List.of(internship));

            List<SupervisorApplicationSummaryResponse> result = service.listApplications();

            assertThat(result).hasSize(1);
            SupervisorApplicationSummaryResponse summary = result.get(0);
            assertThat(summary.internshipId()).isEqualTo(100L);
            assertThat(summary.studentName()).isEqualTo("Can Yilmaz");
            assertThat(summary.studentNumber()).isEqualTo("22000001");
            assertThat(summary.studentEmail()).isEqualTo("student@cs.edu");
            assertThat(summary.courseCode()).isEqualTo("BBM325");
            assertThat(summary.status()).isEqualTo(InternshipStatus.WAITING_COMPANY_CONFIRMATION);
            assertThat(summary.title()).isEqualTo("Backend Internship");
        }

        @Test
        @DisplayName("hiç başvuru yoksa boş liste döner")
        void noApplications_returnsEmpty() {
            when(internshipRepository.findByCurrentStatusIn(any())).thenReturn(List.of());
            assertThat(service.listApplications()).isEmpty();
        }

        @Test
        @DisplayName("sadece WAITING_COMPANY_CONFIRMATION statüsünü sorgular")
        void queriesOnlyWaitingCompanyConfirmation() {
            when(internshipRepository.findByCurrentStatusIn(any())).thenReturn(List.of());

            service.listApplications();

            verify(internshipRepository)
                    .findByCurrentStatusIn(List.of(InternshipStatus.WAITING_COMPANY_CONFIRMATION));
        }
    }

    // -----------------------------------------------------------------------
    // getDetail
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getDetail(internshipId)")
    class GetDetail {

        @Test
        @DisplayName("evaluation yoksa evaluation alanları null döner")
        void noEvaluation_evaluationFieldsNull() {
            when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            when(internshipEvaluationRepository.findTopByInternshipIdOrderBySignedAtDesc(100L))
                    .thenReturn(Optional.empty());

            SupervisorApplicationDetailResponse result = service.getDetail(100L);

            assertThat(result.internshipId()).isEqualTo(100L);
            assertThat(result.evaluationId()).isNull();
            assertThat(result.evaluationTechnicalSkills()).isNull();
            assertThat(result.evaluationSupervisorEmail()).isNull();
            assertThat(result.evaluationSignedAt()).isNull();
        }

        @Test
        @DisplayName("evaluation varsa tüm alanlar maplenir")
        void withEvaluation_mapsAllFields() {
            InternshipEvaluation existing = InternshipEvaluation.builder()
                    .id(50L)
                    .internship(internship)
                    .supervisorUserId(7L)
                    .supervisorEmail(SUPERVISOR_EMAIL)
                    .technicalSkills((short) 4)
                    .communication((short) 5)
                    .punctuality((short) 4)
                    .overallPerformance((short) 5)
                    .comments("Strong performance.")
                    .signedAt(Instant.parse("2026-04-27T10:00:00Z"))
                    .build();

            when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            when(internshipEvaluationRepository.findTopByInternshipIdOrderBySignedAtDesc(100L))
                    .thenReturn(Optional.of(existing));

            SupervisorApplicationDetailResponse result = service.getDetail(100L);

            assertThat(result.evaluationId()).isEqualTo(50L);
            assertThat(result.evaluationSupervisorEmail()).isEqualTo(SUPERVISOR_EMAIL);
            assertThat(result.evaluationTechnicalSkills()).isEqualTo((short) 4);
            assertThat(result.evaluationCommunication()).isEqualTo((short) 5);
            assertThat(result.evaluationPunctuality()).isEqualTo((short) 4);
            assertThat(result.evaluationOverallPerformance()).isEqualTo((short) 5);
            assertThat(result.evaluationComments()).isEqualTo("Strong performance.");
            assertThat(result.evaluationSignedAt()).isEqualTo(Instant.parse("2026-04-27T10:00:00Z"));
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
    // submitEvaluation
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("submitEvaluation(id, request, supervisorEmail)")
    class SubmitEvaluation {

        @BeforeEach
        void mockHappyPath() {
            lenient().when(internshipRepository.findById(100L)).thenReturn(Optional.of(internship));
            lenient().when(userRepository.findByEmail(SUPERVISOR_EMAIL)).thenReturn(Optional.of(supervisorUser));
            lenient().when(internshipDocumentRepository.findByInternshipIdAndDocumentType(any(), any()))
                    .thenReturn(Optional.empty());
            lenient().when(internshipEvaluationRepository.findTopByInternshipIdOrderBySignedAtDesc(any()))
                    .thenReturn(Optional.empty());
        }

        @Test
        @DisplayName("başarılı evaluation statüyü UNDER_REVIEW yapar")
        void happyPath_transitionsToUnderReview() {
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 5, (short) 4, (short) 5, "ok");

            service.submitEvaluation(100L, req, SUPERVISOR_EMAIL);

            assertThat(internship.getCurrentStatus()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            verify(internshipRepository).save(internship);
        }

        @Test
        @DisplayName("evaluation kaydı ratings + supervisor + signedAt ile persist edilir")
        void persistsEvaluationWithRatingsAndSupervisor() {
            SupervisorEvaluationRequest req = evaluationRequest((short) 3, (short) 4, (short) 5, (short) 4, "Good intern.");
            Instant before = Instant.now();

            service.submitEvaluation(100L, req, SUPERVISOR_EMAIL);

            ArgumentCaptor<InternshipEvaluation> captor = ArgumentCaptor.forClass(InternshipEvaluation.class);
            verify(internshipEvaluationRepository).save(captor.capture());
            InternshipEvaluation saved = captor.getValue();

            assertThat(saved.getInternship()).isSameAs(internship);
            assertThat(saved.getSupervisorUserId()).isEqualTo(7L);
            assertThat(saved.getSupervisorEmail()).isEqualTo(SUPERVISOR_EMAIL);
            assertThat(saved.getTechnicalSkills()).isEqualTo((short) 3);
            assertThat(saved.getCommunication()).isEqualTo((short) 4);
            assertThat(saved.getPunctuality()).isEqualTo((short) 5);
            assertThat(saved.getOverallPerformance()).isEqualTo((short) 4);
            assertThat(saved.getComments()).isEqualTo("Good intern.");
            assertThat(saved.getSignedAt()).isAfterOrEqualTo(before);
        }

        @Test
        @DisplayName("öğrenciye supervisor onayı bildirimi gönderir")
        void sendsNotificationToStudent() {
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 4, (short) 4, (short) 4, null);

            service.submitEvaluation(100L, req, SUPERVISOR_EMAIL);

            ArgumentCaptor<StudentNotification> captor = ArgumentCaptor.forClass(StudentNotification.class);
            verify(studentNotificationRepository).save(captor.capture());
            StudentNotification notification = captor.getValue();

            assertThat(notification.getRecipientUser()).isSameAs(studentUser);
            assertThat(notification.getCreatedBy()).isSameAs(supervisorUser);
            assertThat(notification.getTitle()).contains("BBM325").contains("supervisor");
            assertThat(notification.getMessage()).isNotBlank();
            assertThat(notification.getDispatchGroupId()).isNotBlank();
        }

        @Test
        @DisplayName("başarılı evaluation tek transaction'da: status + evaluation + notification persist")
        void successfulEvaluation_persistsAllSideEffects() {
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 4, (short) 4, (short) 4, "ok");

            service.submitEvaluation(100L, req, SUPERVISOR_EMAIL);

            verify(internshipRepository, times(1)).save(internship);
            verify(internshipEvaluationRepository, times(1)).save(any(InternshipEvaluation.class));
            verify(studentNotificationRepository, times(1)).save(any(StudentNotification.class));
        }

        @Test
        @DisplayName("WAITING_COMPANY_CONFIRMATION olmayan başvuru için invalidStateTransition fırlatır")
        void notWaitingState_throwsInvalidStateTransition() {
            internship.setCurrentStatus(InternshipStatus.UNDER_REVIEW);
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 4, (short) 4, (short) 4, "ok");

            assertThatThrownBy(() -> service.submitEvaluation(100L, req, SUPERVISOR_EMAIL))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("invalidStateTransition");

            verify(internshipRepository, never()).save(any());
            verify(internshipEvaluationRepository, never()).save(any());
            verify(studentNotificationRepository, never()).save(any());
        }

        @Test
        @DisplayName("başvuru bulunamazsa internshipNotFound fırlatır")
        void internshipNotFound_throws() {
            when(internshipRepository.findById(999L)).thenReturn(Optional.empty());
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 4, (short) 4, (short) 4, "ok");

            assertThatThrownBy(() -> service.submitEvaluation(999L, req, SUPERVISOR_EMAIL))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipNotFound");
        }

        @Test
        @DisplayName("supervisor email DB'de yoksa supervisorNotFound fırlatır")
        void supervisorNotFound_throws() {
            when(userRepository.findByEmail("ghost@cs.edu")).thenReturn(Optional.empty());
            SupervisorEvaluationRequest req = evaluationRequest((short) 4, (short) 4, (short) 4, (short) 4, "ok");

            assertThatThrownBy(() -> service.submitEvaluation(100L, req, "ghost@cs.edu"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("supervisorNotFound");

            verify(internshipEvaluationRepository, never()).save(any());
            verify(studentNotificationRepository, never()).save(any());
        }
    }
}

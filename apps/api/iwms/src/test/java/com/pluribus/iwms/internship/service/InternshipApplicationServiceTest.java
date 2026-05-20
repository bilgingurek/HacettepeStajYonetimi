package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;
import com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.dto.response.InternshipApplicationResponse;
import com.pluribus.iwms.internship.repository.InternshipApplicationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InternshipApplicationService Unit Tests")
class InternshipApplicationServiceTest {

    @Mock private InternshipApplicationRepository applicationRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private InternshipPeriodRepository periodRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private InternshipApplicationService service;

    private static final String EMAIL = "student@cs.edu";
    private static final Long USER_ID = 7L;
    private static final Long PROFILE_ID = 17L;

    private User user;
    private StudentProfile profile;
    private InternshipPeriod period;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(USER_ID)
                .email(EMAIL)
                .firstName("Ada")
                .lastName("Lovelace")
                .build();

        profile = StudentProfile.builder()
                .id(PROFILE_ID)
                .user(user)
                .studentNumber("ST001")
                .build();

        period = InternshipPeriod.builder()
                .id(42L)
                .academicYear("2024-2025")
                .semester(InternshipSemester.SPRING)
                .submissionStartDate(LocalDate.of(2025, 2, 1))
                .submissionDeadline(LocalDate.of(2025, 5, 30))
                .isActive(Boolean.TRUE)
                .createdBy(user)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }

    private Internship internship(Long id, Long periodId) {
        Instant now = Instant.now();
        return Internship.builder()
                .id(id)
                .student(profile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.BBM325)
                .internshipPeriod(periodId)
                .title("Backend Internship")
                .startDate(LocalDate.of(2025, 6, 1))
                .endDate(LocalDate.of(2025, 8, 30))
                .workingDays(60)
                .currentStatus(InternshipStatus.SUBMITTED)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    @Nested
    @DisplayName("getMyApplications(studentEmail)")
    class GetMyApplications {

        @Test
        @DisplayName("kullanıcı bulunamazsa UserNotFoundException fırlatır")
        void userNotFound_throws() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getMyApplications(EMAIL))
                    .isInstanceOf(UserNotFoundException.class);

            verify(studentProfileRepository, never()).findByUserId(any());
            verify(applicationRepository, never()).findByStudentIdOrderByCreatedAtDesc(any());
        }

        @Test
        @DisplayName("student profili yoksa boş liste döner")
        void studentProfileMissing_returnsEmpty() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(studentProfileRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

            List<InternshipApplicationResponse> result = service.getMyApplications(EMAIL);

            assertThat(result).isEmpty();
            verify(applicationRepository, never()).findByStudentIdOrderByCreatedAtDesc(any());
        }

        @Test
        @DisplayName("başvuru yoksa boş liste döner")
        void noApplications_returnsEmpty() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(studentProfileRepository.findByUserId(USER_ID)).thenReturn(Optional.of(profile));
            when(applicationRepository.findByStudentIdOrderByCreatedAtDesc(PROFILE_ID)).thenReturn(List.of());

            assertThat(service.getMyApplications(EMAIL)).isEmpty();
        }

        @Test
        @DisplayName("period atanmış başvuruda periodId ve periodLabel doldurulur")
        void mapsApplicationWithResolvedPeriod() {
            Internship app = internship(100L, period.getId());

            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(studentProfileRepository.findByUserId(USER_ID)).thenReturn(Optional.of(profile));
            when(applicationRepository.findByStudentIdOrderByCreatedAtDesc(PROFILE_ID)).thenReturn(List.of(app));
            when(periodRepository.findById(period.getId())).thenReturn(Optional.of(period));

            List<InternshipApplicationResponse> result = service.getMyApplications(EMAIL);

            assertThat(result).hasSize(1);
            InternshipApplicationResponse dto = result.get(0);
            assertThat(dto.id()).isEqualTo(100L);
            assertThat(dto.internshipType()).isEqualTo(InternshipType.MANDATORY.name());
            assertThat(dto.courseCode()).isEqualTo(CourseCode.BBM325.name());
            assertThat(dto.title()).isEqualTo("Backend Internship");
            assertThat(dto.currentStatus()).isEqualTo(InternshipStatus.SUBMITTED);
            assertThat(dto.periodId()).isEqualTo(period.getId());
            assertThat(dto.periodLabel()).isEqualTo("2024-2025 SPRING");
            assertThat(dto.submissionDeadline()).isEqualTo(period.getSubmissionDeadline());
        }

        @Test
        @DisplayName("internshipPeriod boş ise period alanları null kalır ve repository sorulmaz")
        void nullPeriod_skipsLookup() {
            Internship app = internship(101L, null);

            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(studentProfileRepository.findByUserId(USER_ID)).thenReturn(Optional.of(profile));
            when(applicationRepository.findByStudentIdOrderByCreatedAtDesc(PROFILE_ID)).thenReturn(List.of(app));

            List<InternshipApplicationResponse> result = service.getMyApplications(EMAIL);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).periodId()).isNull();
            assertThat(result.get(0).periodLabel()).isNull();
            assertThat(result.get(0).submissionDeadline()).isNull();
            verify(periodRepository, never()).findById(any());
        }

        @Test
        @DisplayName("period silinmişse (findById empty) DTO yine üretilir, period alanları null olur")
        void deletedPeriod_returnsNullPeriodFields() {
            Internship app = internship(102L, 99L);

            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(studentProfileRepository.findByUserId(USER_ID)).thenReturn(Optional.of(profile));
            when(applicationRepository.findByStudentIdOrderByCreatedAtDesc(PROFILE_ID)).thenReturn(List.of(app));
            when(periodRepository.findById(99L)).thenReturn(Optional.empty());

            List<InternshipApplicationResponse> result = service.getMyApplications(EMAIL);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).id()).isEqualTo(102L);
            assertThat(result.get(0).periodId()).isNull();
            assertThat(result.get(0).periodLabel()).isNull();
        }
    }

    // Mockito helper to keep the test imports tidy.
    private static <T> T any() {
        return org.mockito.ArgumentMatchers.any();
    }
}

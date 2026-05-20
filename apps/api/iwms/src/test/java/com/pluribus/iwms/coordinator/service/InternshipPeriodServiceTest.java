package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;
import com.pluribus.iwms.coordinator.dto.request.CreateInternshipPeriodRequest;
import com.pluribus.iwms.coordinator.dto.request.UpdateDeadlineRequest;
import com.pluribus.iwms.coordinator.dto.response.InternshipPeriodResponse;
import com.pluribus.iwms.coordinator.exception.InternshipPeriodNotFoundException;
import com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InternshipPeriodService Unit Tests")
class InternshipPeriodServiceTest {

    @Mock private InternshipPeriodRepository periodRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private InternshipPeriodService service;

    private static final String COORDINATOR_EMAIL = "coord@cs.edu";
    private static final Long COORDINATOR_ID = 9L;

    private User coordinator;

    @BeforeEach
    void setUp() {
        coordinator = User.builder()
                .id(COORDINATOR_ID)
                .email(COORDINATOR_EMAIL)
                .firstName("Coord")
                .lastName("User")
                .build();
    }

    private InternshipPeriod savedPeriod(Long id, String year, InternshipSemester semester,
                                         LocalDate start, LocalDate end, boolean active) {
        return InternshipPeriod.builder()
                .id(id)
                .academicYear(year)
                .semester(semester)
                .submissionStartDate(start)
                .submissionDeadline(end)
                .isActive(active)
                .createdBy(coordinator)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }

    // -----------------------------------------------------------------------
    // createPeriod
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("createPeriod(request, coordinatorEmail)")
    class CreatePeriod {

        @Test
        @DisplayName("başlangıç tarihi son tarihten önce değilse IllegalArgumentException fırlatır")
        void invalidDateRange_throws() {
            CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                    "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 12, 1), LocalDate.of(2024, 10, 1),
                    "desc");

            assertThatThrownBy(() -> service.createPeriod(req, COORDINATOR_EMAIL))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("before the deadline");

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("eşit tarihler de IllegalArgumentException fırlatır (strict before)")
        void equalDates_throws() {
            CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                    "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 11, 1), LocalDate.of(2024, 11, 1),
                    "desc");

            assertThatThrownBy(() -> service.createPeriod(req, COORDINATOR_EMAIL))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("aynı academicYear+semester varsa IllegalArgumentException fırlatır")
        void duplicateYearSemester_throws() {
            CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                    "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 9, 1), LocalDate.of(2024, 11, 1),
                    "desc");

            when(periodRepository.existsByAcademicYearAndSemester("2024-2025", InternshipSemester.FALL))
                    .thenReturn(true);

            assertThatThrownBy(() -> service.createPeriod(req, COORDINATOR_EMAIL))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("already exists");

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("coordinator kullanıcı bulunamazsa UserNotFoundException fırlatır")
        void coordinatorMissing_throws() {
            CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                    "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 9, 1), LocalDate.of(2024, 11, 1),
                    "desc");

            when(periodRepository.existsByAcademicYearAndSemester(any(), any())).thenReturn(false);
            when(userRepository.findByEmail(COORDINATOR_EMAIL)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.createPeriod(req, COORDINATOR_EMAIL))
                    .isInstanceOf(UserNotFoundException.class);

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("geçerli istekte InternshipPeriod isActive=true olarak kaydedilir ve response döner")
        void valid_savesAndReturnsResponse() {
            CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                    "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 9, 1), LocalDate.of(2024, 11, 1),
                    "Fall 2024");

            when(periodRepository.existsByAcademicYearAndSemester("2024-2025", InternshipSemester.FALL))
                    .thenReturn(false);
            when(userRepository.findByEmail(COORDINATOR_EMAIL)).thenReturn(Optional.of(coordinator));
            when(periodRepository.save(any(InternshipPeriod.class))).thenAnswer(invocation -> {
                InternshipPeriod p = invocation.getArgument(0);
                p.setId(11L);
                p.setCreatedAt(OffsetDateTime.now());
                p.setUpdatedAt(OffsetDateTime.now());
                return p;
            });

            InternshipPeriodResponse response = service.createPeriod(req, COORDINATOR_EMAIL);

            ArgumentCaptor<InternshipPeriod> captor = ArgumentCaptor.forClass(InternshipPeriod.class);
            verify(periodRepository).save(captor.capture());
            InternshipPeriod saved = captor.getValue();
            assertThat(saved.getAcademicYear()).isEqualTo("2024-2025");
            assertThat(saved.getSemester()).isEqualTo(InternshipSemester.FALL);
            assertThat(saved.getSubmissionStartDate()).isEqualTo(LocalDate.of(2024, 9, 1));
            assertThat(saved.getSubmissionDeadline()).isEqualTo(LocalDate.of(2024, 11, 1));
            assertThat(saved.getDescription()).isEqualTo("Fall 2024");
            assertThat(saved.getIsActive()).isTrue();
            assertThat(saved.getCreatedBy()).isEqualTo(coordinator);

            assertThat(response.id()).isEqualTo(11L);
            assertThat(response.academicYear()).isEqualTo("2024-2025");
            assertThat(response.semester()).isEqualTo(InternshipSemester.FALL);
            assertThat(response.isActive()).isTrue();
            assertThat(response.createdById()).isEqualTo(COORDINATOR_ID);
        }
    }

    // -----------------------------------------------------------------------
    // getAllPeriods / getActivePeriods
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getAllPeriods()")
    class GetAllPeriods {

        @Test
        @DisplayName("repo sonucunu DTO listesine dönüştürür")
        void mapsAllPeriods() {
            InternshipPeriod a = savedPeriod(1L, "2024-2025", InternshipSemester.FALL,
                    LocalDate.of(2024, 9, 1), LocalDate.of(2024, 11, 1), true);
            InternshipPeriod b = savedPeriod(2L, "2023-2024", InternshipSemester.SPRING,
                    LocalDate.of(2024, 2, 1), LocalDate.of(2024, 5, 1), false);

            when(periodRepository.findAllOrderByCreatedAtDesc()).thenReturn(List.of(a, b));

            List<InternshipPeriodResponse> result = service.getAllPeriods();

            assertThat(result).extracting(InternshipPeriodResponse::id).containsExactly(1L, 2L);
            assertThat(result.get(1).isActive()).isFalse();
        }

        @Test
        @DisplayName("hiç period yoksa boş liste döner")
        void emptyResult() {
            when(periodRepository.findAllOrderByCreatedAtDesc()).thenReturn(List.of());

            assertThat(service.getAllPeriods()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getActivePeriods()")
    class GetActivePeriods {

        @Test
        @DisplayName("repo'nun aktif sonucunu DTO listesine dönüştürür")
        void returnsActivePeriods() {
            InternshipPeriod active = savedPeriod(3L, "2024-2025", InternshipSemester.SPRING,
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30), true);
            when(periodRepository.findActivePeriods()).thenReturn(List.of(active));

            List<InternshipPeriodResponse> result = service.getActivePeriods();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).id()).isEqualTo(3L);
            assertThat(result.get(0).isActive()).isTrue();
        }
    }

    // -----------------------------------------------------------------------
    // updateDeadline
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("updateDeadline(id, request)")
    class UpdateDeadline {

        @Test
        @DisplayName("başlangıç tarihi son tarihten önce değilse IllegalArgumentException fırlatır")
        void invalidDateRange_throws() {
            UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                    LocalDate.of(2025, 6, 1), LocalDate.of(2025, 5, 1), null);

            assertThatThrownBy(() -> service.updateDeadline(7L, req))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(periodRepository, never()).findById(any());
        }

        @Test
        @DisplayName("period bulunamazsa InternshipPeriodNotFoundException fırlatır")
        void periodMissing_throws() {
            UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30), null);

            when(periodRepository.findById(7L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.updateDeadline(7L, req))
                    .isInstanceOf(InternshipPeriodNotFoundException.class);

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("geçerli istek tarihleri ve description'ı günceller")
        void valid_updatesAndPersists() {
            InternshipPeriod existing = savedPeriod(7L, "2024-2025", InternshipSemester.SPRING,
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30), true);
            UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                    LocalDate.of(2025, 2, 15), LocalDate.of(2025, 6, 15), "Adjusted window");

            when(periodRepository.findById(7L)).thenReturn(Optional.of(existing));
            when(periodRepository.save(any(InternshipPeriod.class))).thenAnswer(inv -> inv.getArgument(0));

            InternshipPeriodResponse response = service.updateDeadline(7L, req);

            assertThat(existing.getSubmissionStartDate()).isEqualTo(LocalDate.of(2025, 2, 15));
            assertThat(existing.getSubmissionDeadline()).isEqualTo(LocalDate.of(2025, 6, 15));
            assertThat(existing.getDescription()).isEqualTo("Adjusted window");
            assertThat(response.submissionDeadline()).isEqualTo(LocalDate.of(2025, 6, 15));
        }

        @Test
        @DisplayName("description null ise mevcut description korunur")
        void nullDescription_preservesExisting() {
            InternshipPeriod existing = savedPeriod(7L, "2024-2025", InternshipSemester.SPRING,
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30), true);
            existing.setDescription("Original");
            UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                    LocalDate.of(2025, 2, 15), LocalDate.of(2025, 6, 15), null);

            when(periodRepository.findById(7L)).thenReturn(Optional.of(existing));
            when(periodRepository.save(any(InternshipPeriod.class))).thenAnswer(inv -> inv.getArgument(0));

            service.updateDeadline(7L, req);

            assertThat(existing.getDescription()).isEqualTo("Original");
        }
    }

    // -----------------------------------------------------------------------
    // deactivatePeriod
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("deactivatePeriod(id)")
    class DeactivatePeriod {

        @Test
        @DisplayName("period bulunamazsa InternshipPeriodNotFoundException fırlatır")
        void periodMissing_throws() {
            when(periodRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.deactivatePeriod(99L))
                    .isInstanceOf(InternshipPeriodNotFoundException.class);

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("varsa isActive=false yapar")
        void valid_setsInactive() {
            InternshipPeriod existing = savedPeriod(4L, "2024-2025", InternshipSemester.SPRING,
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30), true);

            when(periodRepository.findById(4L)).thenReturn(Optional.of(existing));
            when(periodRepository.save(any(InternshipPeriod.class))).thenAnswer(inv -> inv.getArgument(0));

            InternshipPeriodResponse response = service.deactivatePeriod(4L);

            assertThat(existing.getIsActive()).isFalse();
            assertThat(response.isActive()).isFalse();
        }
    }
}

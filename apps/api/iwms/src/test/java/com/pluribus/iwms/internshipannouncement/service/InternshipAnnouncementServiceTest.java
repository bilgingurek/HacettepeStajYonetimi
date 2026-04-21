package com.pluribus.iwms.internshipannouncement.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internshipannouncement.domain.InternshipAnnouncement;
import com.pluribus.iwms.internshipannouncement.dto.request.CreateAnnouncementRequest;
import com.pluribus.iwms.internshipannouncement.dto.response.AnnouncementResponse;
import com.pluribus.iwms.internshipannouncement.exception.AnnouncementNotFoundException;
import com.pluribus.iwms.internshipannouncement.repository.InternshipAnnouncementRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternshipAnnouncementServiceTest {

    @Mock private InternshipAnnouncementRepository announcementRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private InternshipAnnouncementService service;

    private User adminUser;
    private static final OffsetDateTime NOW = OffsetDateTime.now();

    // -----------------------------------------------------------------------
    // Setup
    // -----------------------------------------------------------------------

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .email("admin@pluribus.com")
                .firstName("Admin")
                .lastName("User")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private CreateAnnouncementRequest validRequest() {
        return new CreateAnnouncementRequest(
                "Summer Internship 2025",
                "Apply now for our summer internship program.",
                "Pluribus Tech",
                LocalDate.of(2025, 5, 1)
        );
    }

    private InternshipAnnouncement buildSavedAnnouncement(Long id, CreateAnnouncementRequest req, boolean isActive) {
        return InternshipAnnouncement.builder()
                .id(id)
                .title(req.title())
                .content(req.content())
                .companyName(req.companyName())
                .applicationDeadline(req.applicationDeadline())
                .createdBy(adminUser)
                .isActive(isActive)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
    }

    // -----------------------------------------------------------------------
    // createAnnouncement — happy path
    // -----------------------------------------------------------------------

    @Test
    void createAnnouncement_savesAndReturnsResponse() {
        var request = validRequest();
        var saved = buildSavedAnnouncement(1L, request, true);

        when(userRepository.findByEmail("admin@pluribus.com")).thenReturn(Optional.of(adminUser));
        when(announcementRepository.save(any(InternshipAnnouncement.class))).thenReturn(saved);

        AnnouncementResponse response = service.createAnnouncement(request, "admin@pluribus.com");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Summer Internship 2025");
        assertThat(response.content()).isEqualTo("Apply now for our summer internship program.");
        assertThat(response.companyName()).isEqualTo("Pluribus Tech");
        assertThat(response.isActive()).isTrue();
        assertThat(response.createdById()).isEqualTo(1L);
        assertThat(response.createdByFullName()).isEqualTo("Admin User");

        verify(announcementRepository).save(any(InternshipAnnouncement.class));
    }

    // -----------------------------------------------------------------------
    // createAnnouncement — opsiyonel alanlar null olabilir
    // -----------------------------------------------------------------------

    @Test
    void createAnnouncement_withNullOptionalFields_savesSuccessfully() {
        var request = new CreateAnnouncementRequest(
                "Open Internship",
                "Details TBA.",
                null,
                null
        );
        var saved = InternshipAnnouncement.builder()
                .id(2L)
                .title(request.title())
                .content(request.content())
                .companyName(null)
                .applicationDeadline(null)
                .createdBy(adminUser)
                .isActive(Boolean.TRUE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        when(userRepository.findByEmail("admin@pluribus.com")).thenReturn(Optional.of(adminUser));
        when(announcementRepository.save(any(InternshipAnnouncement.class))).thenReturn(saved);

        AnnouncementResponse response = service.createAnnouncement(request, "admin@pluribus.com");

        assertThat(response.companyName()).isNull();
        assertThat(response.applicationDeadline()).isNull();
        assertThat(response.isActive()).isTrue();
    }

    // -----------------------------------------------------------------------
    // createAnnouncement — bilinmeyen email → UserNotFoundException
    // -----------------------------------------------------------------------

    @Test
    void createAnnouncement_unknownEmail_throwsUserNotFoundException() {
        when(userRepository.findByEmail("ghost@pluribus.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createAnnouncement(validRequest(), "ghost@pluribus.com"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("ghost@pluribus.com");

        verify(announcementRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // getAllActiveAnnouncements — birden fazla aktif ilan
    // -----------------------------------------------------------------------

    @Test
    void getAllActiveAnnouncements_returnsAllActiveOnes() {
        var req = validRequest();
        var a1 = buildSavedAnnouncement(1L, req, true);
        var a2 = InternshipAnnouncement.builder()
                .id(2L)
                .title("Winter Internship")
                .content("Winter program details.")
                .companyName("Another Co")
                .applicationDeadline(LocalDate.of(2025, 11, 30))
                .createdBy(adminUser)
                .isActive(Boolean.TRUE)
                .createdAt(NOW.minusDays(1))
                .updatedAt(NOW.minusDays(1))
                .build();

        when(announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc())
                .thenReturn(List.of(a1, a2));

        List<AnnouncementResponse> responses = service.getAllActiveAnnouncements();

        assertThat(responses).hasSize(2);
        assertThat(responses).allMatch(AnnouncementResponse::isActive);
    }

    // -----------------------------------------------------------------------
    // getAllActiveAnnouncements — boş repository
    // -----------------------------------------------------------------------

    @Test
    void getAllActiveAnnouncements_emptyRepository_returnsEmptyList() {
        when(announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc())
                .thenReturn(List.of());

        assertThat(service.getAllActiveAnnouncements()).isEmpty();
    }

    // -----------------------------------------------------------------------
    // getAllAnnouncementsForAdmin — aktif ve pasif ilanlar birlikte gelir
    // -----------------------------------------------------------------------

    @Test
    void getAllAnnouncementsForAdmin_returnsActiveAndInactiveAnnouncements() {
        var req = validRequest();
        var active = buildSavedAnnouncement(1L, req, true);
        var inactive = InternshipAnnouncement.builder()
                .id(3L)
                .title("Old Internship")
                .content("This one is closed.")
                .companyName("OldCo")
                .applicationDeadline(LocalDate.of(2024, 1, 1))
                .createdBy(adminUser)
                .isActive(Boolean.FALSE)
                .createdAt(NOW.minusMonths(6))
                .updatedAt(NOW.minusMonths(5))
                .build();

        when(announcementRepository.findAllOrderByCreatedAtDesc())
                .thenReturn(List.of(active, inactive));

        List<AnnouncementResponse> responses = service.getAllAnnouncementsForAdmin();

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(AnnouncementResponse::isActive)
                .containsExactly(true, false);
    }

    // -----------------------------------------------------------------------
    // deactivateAnnouncement — happy path
    // -----------------------------------------------------------------------

    @Test
    void deactivateAnnouncement_setsIsActiveToFalseAndReturnsResponse() {
        var announcement = buildSavedAnnouncement(1L, validRequest(), true);
        var deactivated = InternshipAnnouncement.builder()
                .id(1L)
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .companyName(announcement.getCompanyName())
                .applicationDeadline(announcement.getApplicationDeadline())
                .createdBy(adminUser)
                .isActive(Boolean.FALSE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        when(announcementRepository.findById(1L)).thenReturn(Optional.of(announcement));
        when(announcementRepository.save(announcement)).thenReturn(deactivated);

        AnnouncementResponse response = service.deactivateAnnouncement(1L);

        assertThat(response.isActive()).isFalse();
        verify(announcementRepository).save(announcement);
    }

    // -----------------------------------------------------------------------
    // deactivateAnnouncement — bulunamayan id → AnnouncementNotFoundException
    // -----------------------------------------------------------------------

    @Test
    void deactivateAnnouncement_notFound_throwsAnnouncementNotFoundException() {
        when(announcementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deactivateAnnouncement(99L))
                .isInstanceOf(AnnouncementNotFoundException.class)
                .hasMessageContaining("99");

        verify(announcementRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // deactivateAnnouncement — zaten pasif olan ilan tekrar kaydedilir
    // -----------------------------------------------------------------------

    @Test
    void deactivateAnnouncement_alreadyInactive_stillSavesWithFalse() {
        var alreadyInactive = InternshipAnnouncement.builder()
                .id(5L)
                .title("Old Internship")
                .content("Already closed.")
                .createdBy(adminUser)
                .isActive(Boolean.FALSE)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();

        when(announcementRepository.findById(5L)).thenReturn(Optional.of(alreadyInactive));
        when(announcementRepository.save(alreadyInactive)).thenReturn(alreadyInactive);

        AnnouncementResponse response = service.deactivateAnnouncement(5L);

        assertThat(response.isActive()).isFalse();
        verify(announcementRepository).save(alreadyInactive);
    }
}

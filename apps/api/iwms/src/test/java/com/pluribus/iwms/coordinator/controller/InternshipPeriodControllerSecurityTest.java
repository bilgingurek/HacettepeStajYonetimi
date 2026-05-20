package com.pluribus.iwms.coordinator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;
import com.pluribus.iwms.coordinator.dto.request.CreateInternshipPeriodRequest;
import com.pluribus.iwms.coordinator.dto.request.UpdateDeadlineRequest;
import com.pluribus.iwms.coordinator.dto.response.InternshipPeriodResponse;
import com.pluribus.iwms.coordinator.service.InternshipPeriodService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternshipPeriodController.class)
@Import(SecurityConfig.class)
@DisplayName("InternshipPeriodController Security Tests")
class InternshipPeriodControllerSecurityTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private InternshipPeriodService periodService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final String BASE_URL = "/api/coordinator/periods";

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private InternshipPeriodResponse sampleResponse() {
        return new InternshipPeriodResponse(
                1L,
                "2024-2025",
                InternshipSemester.SPRING,
                LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 5, 30),
                "Spring 2025",
                Boolean.TRUE,
                9L,
                "Coord User",
                OffsetDateTime.parse("2025-01-15T10:00:00+03:00"),
                OffsetDateTime.parse("2025-01-15T10:00:00+03:00")
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        // Make JwtAuthFilter a pass-through so @WithMockUser-set SecurityContext survives.
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());
    }

    // -----------------------------------------------------------------------
    // POST /api/coordinator/periods
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(username = "coord@cs.edu", roles = "COORDINATOR")
    @DisplayName("COORDINATOR createPeriod → 201 + DTO")
    void coordinator_canCreatePeriod() throws Exception {
        CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                "2024-2025", InternshipSemester.SPRING,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30),
                "Spring 2025"
        );
        // @AuthenticationPrincipal binds to the principal object Spring Security
        // produced for @WithMockUser, not necessarily a String, so we accept
        // any value for the email argument here.
        when(periodService.createPeriod(any(CreateInternshipPeriodRequest.class), any()))
                .thenReturn(sampleResponse());

        mockMvc.perform(post(BASE_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.academicYear").value("2024-2025"))
                .andExpect(jsonPath("$.semester").value("SPRING"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT createPeriod erişemez → 403")
    void student_cannotCreatePeriod() throws Exception {
        CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                "2024-2025", InternshipSemester.SPRING,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30),
                null
        );
        mockMvc.perform(post(BASE_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        verify(periodService, never()).createPeriod(any(), any());
    }

    @Test
    @DisplayName("Anonymous createPeriod erişemez → 401/403")
    void anonymous_cannotCreatePeriod() throws Exception {
        CreateInternshipPeriodRequest req = new CreateInternshipPeriodRequest(
                "2024-2025", InternshipSemester.SPRING,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30),
                null
        );
        mockMvc.perform(post(BASE_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().is4xxClientError());

        verify(periodService, never()).createPeriod(any(), any());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("Geçersiz createPeriod payload → 400")
    void invalidPayload_returns400() throws Exception {
        // Bad academicYear format (missing dash) — violates @Pattern.
        String bad = """
            {
              "academicYear": "20242025",
              "semester": "SPRING",
              "submissionStartDate": "2025-02-01",
              "submissionDeadline": "2025-05-30"
            }
            """;
        mockMvc.perform(post(BASE_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bad))
                .andExpect(status().isBadRequest());

        verify(periodService, never()).createPeriod(any(), any());
    }

    // -----------------------------------------------------------------------
    // GET /api/coordinator/periods
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("COORDINATOR getAllPeriods → 200 + list")
    void coordinator_canGetAll() throws Exception {
        when(periodService.getAllPeriods()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].academicYear").value("2024-2025"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT getAllPeriods erişemez → 403")
    void student_cannotGetAll() throws Exception {
        mockMvc.perform(get(BASE_URL)).andExpect(status().isForbidden());
        verify(periodService, never()).getAllPeriods();
    }

    // -----------------------------------------------------------------------
    // GET /api/coordinator/periods/active
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT getActivePeriods → 200 (herhangi bir authenticated kullanıcı için açık)")
    void anyAuthenticated_canGetActive() throws Exception {
        when(periodService.getActivePeriods()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get(BASE_URL + "/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @DisplayName("Anonymous getActivePeriods erişemez → 401/403")
    void anonymous_cannotGetActive() throws Exception {
        mockMvc.perform(get(BASE_URL + "/active"))
                .andExpect(status().is4xxClientError());
    }

    // -----------------------------------------------------------------------
    // PATCH /api/coordinator/periods/{id}/deadline
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("COORDINATOR updateDeadline → 200 + güncellenmiş tarihler")
    void coordinator_canUpdateDeadline() throws Exception {
        UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                LocalDate.of(2025, 2, 15), LocalDate.of(2025, 6, 15), "Adjusted"
        );
        when(periodService.updateDeadline(any(Long.class), any(UpdateDeadlineRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(patch(BASE_URL + "/1/deadline")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT updateDeadline erişemez → 403")
    void student_cannotUpdateDeadline() throws Exception {
        UpdateDeadlineRequest req = new UpdateDeadlineRequest(
                LocalDate.of(2025, 2, 15), LocalDate.of(2025, 6, 15), null
        );
        mockMvc.perform(patch(BASE_URL + "/1/deadline")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
        verify(periodService, never()).updateDeadline(any(), any());
    }

    // -----------------------------------------------------------------------
    // PATCH /api/coordinator/periods/{id}/deactivate
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("COORDINATOR deactivatePeriod → 200")
    void coordinator_canDeactivate() throws Exception {
        InternshipPeriodResponse inactive = new InternshipPeriodResponse(
                1L, "2024-2025", InternshipSemester.SPRING,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 5, 30),
                "Spring 2025", Boolean.FALSE, 9L, "Coord User",
                OffsetDateTime.parse("2025-01-15T10:00:00+03:00"),
                OffsetDateTime.parse("2025-01-15T10:00:00+03:00")
        );
        when(periodService.deactivatePeriod(1L)).thenReturn(inactive);

        mockMvc.perform(patch(BASE_URL + "/1/deactivate").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("ADMIN deactivatePeriod erişemez → 403 (sadece COORDINATOR)")
    void admin_cannotDeactivate() throws Exception {
        mockMvc.perform(patch(BASE_URL + "/1/deactivate").with(csrf()))
                .andExpect(status().isForbidden());
        verify(periodService, never()).deactivatePeriod(any());
    }
}

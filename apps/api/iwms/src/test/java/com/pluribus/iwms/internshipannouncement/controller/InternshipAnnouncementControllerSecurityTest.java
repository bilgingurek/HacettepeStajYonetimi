package com.pluribus.iwms.internshipannouncement.controller;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.internshipannouncement.dto.request.CreateAnnouncementRequest;
import com.pluribus.iwms.internshipannouncement.dto.response.AnnouncementResponse;
import com.pluribus.iwms.internshipannouncement.exception.AnnouncementNotFoundException;
import com.pluribus.iwms.internshipannouncement.service.InternshipAnnouncementService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternshipAnnouncementController.class)
@Import(SecurityConfig.class)
class InternshipAnnouncementControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private InternshipAnnouncementService announcementService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final OffsetDateTime NOW = OffsetDateTime.now();

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private AnnouncementResponse activeResponse() {
        return new AnnouncementResponse(
                1L,
                "Summer Internship 2025",
                "Apply now for our summer internship program.",
                "Pluribus Tech",
                LocalDate.of(2025, 5, 1),
                1L,
                "Admin User",
                true,
                NOW,
                NOW
        );
    }

    private AnnouncementResponse inactiveResponse() {
        return new AnnouncementResponse(
                1L,
                "Summer Internship 2025",
                "Apply now for our summer internship program.",
                "Pluribus Tech",
                LocalDate.of(2025, 5, 1),
                1L,
                "Admin User",
                false,
                NOW,
                NOW
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        // Make the JWT filter a pass-through so @WithMockUser security context is preserved
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(announcementService.createAnnouncement(any(), any())).thenReturn(activeResponse());
        when(announcementService.getAllActiveAnnouncements()).thenReturn(List.of(activeResponse()));
        when(announcementService.getAllAnnouncementsForAdmin()).thenReturn(List.of(activeResponse(), inactiveResponse()));
        when(announcementService.deactivateAnnouncement(anyLong())).thenReturn(inactiveResponse());
    }

    // -----------------------------------------------------------------------
    // POST /api/internship-announcements — rol bazlı erişim
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest(
                "Summer Internship 2025",
                "Apply now for our summer internship program.",
                "Pluribus Tech",
                LocalDate.of(2025, 5, 1)
        );

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Summer Internship 2025"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.createdByFullName").value("Admin User"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest("Title", "Content", null, null);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest("Title", "Content", null, null);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest("Title", "Content", null, null);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest("Title", "Content", null, null);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_create_announcement() throws Exception {
        var request = new CreateAnnouncementRequest("Title", "Content", null, null);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // POST — request body validasyonu
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_with_blank_title_returns_400() throws Exception {
        String body = """
                {"title": "   ", "content": "Some content"}
                """;

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_with_blank_content_returns_400() throws Exception {
        String body = """
                {"title": "Valid Title", "content": ""}
                """;

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.content").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_with_title_exceeding_200_chars_returns_400() throws Exception {
        String longTitle = "A".repeat(201);
        String body = String.format("{\"title\": \"%s\", \"content\": \"Content\"}", longTitle);

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_with_company_name_exceeding_150_chars_returns_400() throws Exception {
        String longName = "B".repeat(151);
        String body = String.format(
                "{\"title\": \"Valid Title\", \"content\": \"Content\", \"companyName\": \"%s\"}",
                longName
        );

        mockMvc.perform(post("/api/internship-announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.companyName").exists());
    }

    // -----------------------------------------------------------------------
    // GET /api/internship-announcements — rol bazlı erişim
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_get_active_announcements() throws Exception {
        mockMvc.perform(get("/api/internship-announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").value("Summer Internship 2025"))
                .andExpect(jsonPath("$[0].isActive").value(true));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_active_announcements() throws Exception {
        mockMvc.perform(get("/api/internship-announcements"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_get_active_announcements() throws Exception {
        mockMvc.perform(get("/api/internship-announcements"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_can_get_active_announcements() throws Exception {
        mockMvc.perform(get("/api/internship-announcements"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticated_cannot_get_active_announcements() throws Exception {
        mockMvc.perform(get("/api/internship-announcements"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // GET /api/internship-announcements/admin — rol bazlı erişim
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_get_all_announcements_for_admin() throws Exception {
        mockMvc.perform(get("/api/internship-announcements/admin"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // PATCH /api/internship-announcements/{id}/deactivate — rol bazlı erişim
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_deactivate_announcement() throws Exception {
        mockMvc.perform(patch("/api/internship-announcements/1/deactivate"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // Exception handling — GlobalExceptionHandler entegrasyonu
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void deactivate_nonexistent_announcement_returns_404() throws Exception {
        when(announcementService.deactivateAnnouncement(99L))
                .thenThrow(new AnnouncementNotFoundException(99L));

        mockMvc.perform(patch("/api/internship-announcements/99/deactivate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Internship announcement not found with id: 99"));
    }
}

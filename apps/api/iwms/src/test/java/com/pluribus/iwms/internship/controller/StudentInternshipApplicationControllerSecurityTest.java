package com.pluribus.iwms.internship.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.service.StudentInternshipApplicationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentInternshipApplicationController.class)
@Import(SecurityConfig.class)
class StudentInternshipApplicationControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private StudentInternshipApplicationService service;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private InternshipDetailsResponse detailsResponse(InternshipStatus status) {
        return InternshipDetailsResponse.builder()
                .internshipId(1L)
                .courseCode(CourseCode.BBM325)
                .status(status)
                .title("Test Internship")
                .startDate(LocalDate.of(2025, 6, 1))
                .endDate(LocalDate.of(2025, 8, 31))
                .workingDays(60)
                .reportUploaded(true)
                .reportFileName("report.pdf")
                .resultUploaded(true)
                .resultFileName("result.pdf")
                .deadlinePassed(false)
                .ruleEvaluationSummary(null)
                .build();
    }

    private InternshipDraftResponse draftResponse() {
        return new InternshipDraftResponse(1L, CourseCode.BBM325, InternshipStatus.DRAFT);
    }

    private StudentInternshipOverviewResponse overviewResponse() {
        return new StudentInternshipOverviewResponse(null, null);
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

        when(service.overview(any())).thenReturn(overviewResponse());
        when(service.createOrGetDraft(any(), any())).thenReturn(draftResponse());
        when(service.details(any(), anyLong())).thenReturn(detailsResponse(InternshipStatus.DRAFT));
        when(service.updateDetails(any(), anyLong(), any())).thenReturn(detailsResponse(InternshipStatus.DRAFT));
        when(service.submitDocuments(any(), anyLong(), any())).thenReturn(detailsResponse(InternshipStatus.UNDER_REVIEW));
        when(service.deleteDocument(any(), anyLong(), any())).thenReturn(detailsResponse(InternshipStatus.DRAFT));
    }

    // -----------------------------------------------------------------------
    // Role guard — all endpoints require STUDENT role
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_get_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannot_access_student_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_access_student_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_access_student_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_access_student_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_access_overview() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/overview"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // POST /api/student/internship-applications/draft
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_create_draft() throws Exception {
        mockMvc.perform(post("/api/student/internship-applications/draft")
                        .param("courseCode", "BBM325"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.internshipId").value(1))
                .andExpect(jsonPath("$.courseCode").value("BBM325"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannot_create_draft() throws Exception {
        mockMvc.perform(post("/api/student/internship-applications/draft")
                        .param("courseCode", "BBM325"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // GET /api/student/internship-applications/{internshipId}
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_get_details() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.internshipId").value(1))
                .andExpect(jsonPath("$.courseCode").value("BBM325"))
                .andExpect(jsonPath("$.title").value("Test Internship"))
                .andExpect(jsonPath("$.reportUploaded").value(true))
                .andExpect(jsonPath("$.deadlinePassed").value(false));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_get_student_details() throws Exception {
        mockMvc.perform(get("/api/student/internship-applications/1"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // PUT /api/student/internship-applications/{internshipId}
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_update_details() throws Exception {
        String body = """
                {
                  "title": "Updated Title",
                  "startDate": "2025-06-01",
                  "endDate": "2025-08-31",
                  "workingDays": 60,
                  "supervisorEmail": "supervisor@test.com",
                  "supervisorName": "John Doe",
                  "companyName": "Acme Corp"
                }
                """;

        mockMvc.perform(put("/api/student/internship-applications/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannot_update_student_internship() throws Exception {
        String body = """
                {"title": "Title", "startDate": "2025-06-01", "endDate": "2025-08-31", "workingDays": 60, "supervisorEmail": "supervisor@test.com", "supervisorName": "John Doe", "companyName": "Acme Corp"}
                """;
        mockMvc.perform(put("/api/student/internship-applications/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // POST /api/student/internship-applications/{internshipId}/submit
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_submit_application() throws Exception {
        var req = new SubmitDocumentsRequest(true, true);

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.ruleEvaluationSummary").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannot_submit_student_application() throws Exception {
        var req = new SubmitDocumentsRequest(true, true);

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannot_submit_student_application() throws Exception {
        var req = new SubmitDocumentsRequest(true, true);

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_submit() throws Exception {
        var req = new SubmitDocumentsRequest(true, true);

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // POST /submit — @AssertTrue validation on SubmitDocumentsRequest
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void submit_with_disclaimer_false_returns_400() throws Exception {
        String body = "{\"disclaimerAccepted\": false, \"reportIsEnglish\": true}";

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void submit_with_report_not_english_returns_400() throws Exception {
        String body = "{\"disclaimerAccepted\": true, \"reportIsEnglish\": false}";

        mockMvc.perform(post("/api/student/internship-applications/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // -----------------------------------------------------------------------
    // DELETE /api/student/internship-applications/{internshipId}/documents/{type}
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_delete_document() throws Exception {
        mockMvc.perform(delete("/api/student/internship-applications/1/documents/REPORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportUploaded").value(true)); // still true in mock
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannot_delete_student_document() throws Exception {
        mockMvc.perform(delete("/api/student/internship-applications/1/documents/REPORT"))
                .andExpect(status().isForbidden());
    }
}

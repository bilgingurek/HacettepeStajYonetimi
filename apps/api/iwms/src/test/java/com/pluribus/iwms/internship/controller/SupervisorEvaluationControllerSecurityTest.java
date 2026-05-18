package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.SupervisorApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.SupervisorApplicationSummaryResponse;
import com.pluribus.iwms.internship.service.SupervisorEvaluationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupervisorEvaluationController.class)
@Import(SecurityConfig.class)
@DisplayName("SupervisorEvaluationController Security Tests")
class SupervisorEvaluationControllerSecurityTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private SupervisorEvaluationService evaluationService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final String LIST_URL = "/api/supervisor/internship-evaluations";
    private static final String DETAIL_URL = "/api/supervisor/internship-evaluations/1";
    private static final String EVALUATE_URL = "/api/supervisor/internship-evaluations/1/evaluate";

    private static final String VALID_BODY = """
            {
              "technicalSkills": 4,
              "communication": 5,
              "punctuality": 4,
              "overallPerformance": 5,
              "comments": "Great work."
            }
            """;

    private SupervisorApplicationSummaryResponse summary() {
        return SupervisorApplicationSummaryResponse.builder()
                .internshipId(1L)
                .studentName("Can Yilmaz")
                .studentNumber("22000001")
                .studentEmail("student@cs.edu")
                .courseCode("BBM325")
                .status(InternshipStatus.WAITING_COMPANY_CONFIRMATION)
                .title("Backend Internship")
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .build();
    }

    private SupervisorApplicationDetailResponse detail(InternshipStatus status) {
        return SupervisorApplicationDetailResponse.builder()
                .internshipId(1L)
                .studentName("Can Yilmaz")
                .studentNumber("22000001")
                .studentEmail("student@cs.edu")
                .courseCode(CourseCode.BBM325)
                .status(status)
                .title("Backend Internship")
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .build();
    }

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(evaluationService.listApplications()).thenReturn(List.of(summary()));
        when(evaluationService.getDetail(anyLong()))
                .thenReturn(detail(InternshipStatus.WAITING_COMPANY_CONFIRMATION));
        when(evaluationService.submitEvaluation(anyLong(), any(), any()))
                .thenReturn(detail(InternshipStatus.UNDER_REVIEW));
    }

    // -----------------------------------------------------------------------
    // GET / (list)
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/supervisor/internship-evaluations (list)")
    class ListEndpoint {

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("SUPERVISOR erişebilir → 200 OK")
        void supervisor_canList() throws Exception {
            mockMvc.perform(get(LIST_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].internshipId").value(1))
                    .andExpect(jsonPath("$[0].status").value("WAITING_COMPANY_CONFIRMATION"));
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT erişemez → 403")
        void student_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR erişemez → 403")
        void coordinator_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "TEACHING_ASSISTANT")
        @DisplayName("TEACHING_ASSISTANT erişemez → 403")
        void ta_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("ADMIN erişemez → 403")
        void admin_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Auth yoksa → 403")
        void unauthenticated_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }
    }

    // -----------------------------------------------------------------------
    // GET /{id} (detail)
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/supervisor/internship-evaluations/{id} (detail)")
    class DetailEndpoint {

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("SUPERVISOR detayı alabilir → 200")
        void supervisor_canGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.internshipId").value(1))
                    .andExpect(jsonPath("$.status").value("WAITING_COMPANY_CONFIRMATION"));
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT erişemez → 403")
        void student_cannotGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR erişemez → 403")
        void coordinator_cannotGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL)).andExpect(status().isForbidden());
        }
    }

    // -----------------------------------------------------------------------
    // POST /{id}/evaluate
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("POST /api/supervisor/internship-evaluations/{id}/evaluate")
    class EvaluateEndpoint {

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("SUPERVISOR evaluation gönderebilir → 200 + UNDER_REVIEW")
        void supervisor_canSubmitEvaluation() throws Exception {
            mockMvc.perform(post(EVALUATE_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT evaluation gönderemez → 403")
        void student_cannotSubmitEvaluation() throws Exception {
            mockMvc.perform(post(EVALUATE_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR evaluation gönderemez → 403")
        void coordinator_cannotSubmitEvaluation() throws Exception {
            mockMvc.perform(post(EVALUATE_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("eksik rating ile 400")
        void missingRating_returns400() throws Exception {
            String body = """
                    {"technicalSkills": 4, "communication": 4, "punctuality": 4}
                    """;
            mockMvc.perform(post(EVALUATE_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("rating aralığı dışında (6) ise 400")
        void outOfRangeRating_returns400() throws Exception {
            String body = """
                    {"technicalSkills": 6, "communication": 4, "punctuality": 4, "overallPerformance": 4}
                    """;
            mockMvc.perform(post(EVALUATE_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }
    }
}

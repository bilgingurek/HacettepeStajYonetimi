package com.pluribus.iwms.internship.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.ApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.ApplicationSummaryResponse;
import com.pluribus.iwms.internship.service.InternshipReviewService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternshipReviewController.class)
@Import(SecurityConfig.class)
@DisplayName("InternshipReviewController Security Tests")
class InternshipReviewControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private InternshipReviewService reviewService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final String LIST_URL = "/api/review/internship-applications";
    private static final String DETAIL_URL = "/api/review/internship-applications/1";
    private static final String REVIEW_URL = "/api/review/internship-applications/1/review";

    private ApplicationSummaryResponse summary() {
        return ApplicationSummaryResponse.builder()
                .internshipId(1L)
                .studentName("Can Yilmaz")
                .studentNumber("22000001")
                .studentEmail("student@cs.edu")
                .studentUserId(13L)
                .courseCode("BBM325")
                .status(InternshipStatus.UNDER_REVIEW)
                .title("Backend Internship")
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .build();
    }

    private ApplicationDetailResponse detail(InternshipStatus status) {
        return ApplicationDetailResponse.builder()
                .internshipId(1L)
                .studentName("Can Yilmaz")
                .studentNumber("22000001")
                .studentEmail("student@cs.edu")
                .studentUserId(13L)
                .courseCode(CourseCode.BBM325)
                .status(status)
                .title("Backend Internship")
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .build();
    }

    @BeforeEach
    void setUp() throws Exception {
        // Make JwtAuthFilter pass-through so @WithMockUser security context is preserved
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        Page<ApplicationSummaryResponse> page = new PageImpl<>(List.of(summary()));
        when(reviewService.listApplicationsPaged(any(), any(), any(Pageable.class))).thenReturn(page);
        when(reviewService.getDetail(anyLong())).thenReturn(detail(InternshipStatus.UNDER_REVIEW));
        when(reviewService.submitReview(anyLong(), any(), any()))
                .thenReturn(detail(InternshipStatus.APPROVED));
    }

    // -----------------------------------------------------------------------
    // GET /api/review/internship-applications  — role guard
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/review/internship-applications (list)")
    class ListEndpoint {

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR erişebilir → 200 OK")
        void coordinator_canList() throws Exception {
            mockMvc.perform(get(LIST_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].internshipId").value(1))
                    .andExpect(jsonPath("$.content[0].studentName").value("Can Yilmaz"))
                    .andExpect(jsonPath("$.content[0].status").value("UNDER_REVIEW"));
        }

        @Test
        @WithMockUser(roles = "TEACHING_ASSISTANT")
        @DisplayName("TEACHING_ASSISTANT erişebilir → 200 OK")
        void teachingAssistant_canList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT erişemez → 403")
        void student_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("ADMIN erişemez → 403")
        void admin_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "SUPERVISOR")
        @DisplayName("SUPERVISOR erişemez → 403")
        void supervisor_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Auth yoksa → 403")
        void unauthenticated_cannotList() throws Exception {
            mockMvc.perform(get(LIST_URL)).andExpect(status().isForbidden());
        }
    }

    // -----------------------------------------------------------------------
    // GET /api/review/internship-applications/{id}
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/review/internship-applications/{id} (detail)")
    class DetailEndpoint {

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR detayı alabilir → 200")
        void coordinator_canGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.internshipId").value(1))
                    .andExpect(jsonPath("$.courseCode").value("BBM325"))
                    .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
        }

        @Test
        @WithMockUser(roles = "TEACHING_ASSISTANT")
        @DisplayName("TEACHING_ASSISTANT detayı alabilir → 200")
        void teachingAssistant_canGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL)).andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT detayı alamaz → 403")
        void student_cannotGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL)).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("ADMIN detayı alamaz → 403")
        void admin_cannotGetDetail() throws Exception {
            mockMvc.perform(get(DETAIL_URL)).andExpect(status().isForbidden());
        }
    }

    // -----------------------------------------------------------------------
    // POST /api/review/internship-applications/{id}/review
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("POST /api/review/internship-applications/{id}/review (submit)")
    class ReviewEndpoint {

        private static final String VALID_BODY = """
                {"decision":"APPROVED","message":"Looks good."}
                """;

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("COORDINATOR review gönderebilir → 200 + güncel detay")
        void coordinator_canSubmitReview() throws Exception {
            mockMvc.perform(post(REVIEW_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"));
        }

        @Test
        @WithMockUser(roles = "TEACHING_ASSISTANT")
        @DisplayName("TEACHING_ASSISTANT review gönderebilir → 200")
        void teachingAssistant_canSubmitReview() throws Exception {
            mockMvc.perform(post(REVIEW_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "STUDENT")
        @DisplayName("STUDENT review gönderemez → 403")
        void student_cannotSubmitReview() throws Exception {
            mockMvc.perform(post(REVIEW_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("ADMIN review gönderemez → 403")
        void admin_cannotSubmitReview() throws Exception {
            mockMvc.perform(post(REVIEW_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("decision boş ise 400 (validation)")
        void missingDecision_returns400() throws Exception {
            String body = """
                    {"message":"feedback"}
                    """;
            mockMvc.perform(post(REVIEW_URL).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "COORDINATOR")
        @DisplayName("REJECTED + REVISION_REQUIRED için tüm decision değerleri kabul edilir")
        void allValidDecisions_accepted() throws Exception {
            for (ReviewDecision d : ReviewDecision.values()) {
                String body = "{\"decision\":\"" + d.name() + "\",\"message\":\"msg\"}";
                mockMvc.perform(post(REVIEW_URL).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                        .andExpect(status().isOk());
            }
        }
    }
}

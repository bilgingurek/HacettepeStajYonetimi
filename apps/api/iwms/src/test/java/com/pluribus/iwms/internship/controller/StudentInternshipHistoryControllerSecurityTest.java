package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.InternshipHistoryDetailResponse;
import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
import com.pluribus.iwms.internship.service.StudentInternshipHistoryService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentInternshipHistoryController.class)
@Import(SecurityConfig.class)
@DisplayName("StudentInternshipHistoryController Security Tests")
class StudentInternshipHistoryControllerSecurityTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private StudentInternshipHistoryService historyService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final String HISTORY_URL = "/api/student/internships/history";
    private static final String HISTORY_DETAIL_URL = "/api/student/internships/history/1";

    private InternshipHistoryDetailResponse historyDetail() {
        return InternshipHistoryDetailResponse.builder()
                .internshipId(1L)
                .courseCode(CourseCode.BBM325)
                .title("Backend Internship")
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 8, 1))
                .workingDays(45)
                .status(InternshipStatus.COMPLETED)
                .companyName("TechCo")
                .supervisorName("Hasan Ozturk")
                .supervisorEmail("supervisor@cs.edu")
                .reportUploaded(true)
                .reportFileName("report.pdf")
                .resultUploaded(false)
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .reviewDecision(ReviewDecision.APPROVED)
                .reviewMessage("Looks good.")
                .reviewerEmail("coordinator@cs.edu")
                .reviewedAt(Instant.parse("2026-04-25T10:00:00Z"))
                .build();
    }

    private InternshipHistoryItemResponse historyItem() {
        return InternshipHistoryItemResponse.builder()
                .internshipId(1L)
                .courseCode(CourseCode.BBM325)
                .title("Backend Internship")
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 8, 1))
                .workingDays(45)
                .status(InternshipStatus.APPROVED)
                .reviewDecision(ReviewDecision.APPROVED)
                .reviewMessage("Looks good.")
                .reviewerEmail("coordinator@cs.edu")
                .reviewedAt(Instant.parse("2026-04-25T10:00:00Z"))
                .submittedAt(Instant.parse("2026-04-26T10:00:00Z"))
                .build();
    }

    @BeforeEach
    void setUp() throws Exception {
        // JwtAuthFilter pass-through so @WithMockUser security context is preserved
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(historyService.getHistory(any())).thenReturn(List.of(historyItem()));
        when(historyService.getHistoryDetail(any(), anyLong())).thenReturn(historyDetail());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT history'sini alabilir → 200 + DTO alanları")
    void student_canGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].internshipId").value(1))
                .andExpect(jsonPath("$[0].courseCode").value("BBM325"))
                .andExpect(jsonPath("$[0].status").value("APPROVED"))
                .andExpect(jsonPath("$[0].reviewDecision").value("APPROVED"))
                .andExpect(jsonPath("$[0].reviewerEmail").value("coordinator@cs.edu"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("COORDINATOR erişemez → 403")
    void coordinator_cannotGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    @DisplayName("TEACHING_ASSISTANT erişemez → 403")
    void teachingAssistant_cannotGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("ADMIN erişemez → 403")
    void admin_cannotGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    @DisplayName("SUPERVISOR erişemez → 403")
    void supervisor_cannotGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL)).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Auth yoksa → 403")
    void unauthenticated_cannotGetHistory() throws Exception {
        mockMvc.perform(get(HISTORY_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    @DisplayName("STUDENT history detail alabilir → 200 + DTO alanları")
    void student_canGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.internshipId").value(1))
                .andExpect(jsonPath("$.courseCode").value("BBM325"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.companyName").value("TechCo"))
                .andExpect(jsonPath("$.reportUploaded").value(true))
                .andExpect(jsonPath("$.reviewDecision").value("APPROVED"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    @DisplayName("COORDINATOR history detail alamaz → 403")
    void coordinator_cannotGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    @DisplayName("TEACHING_ASSISTANT history detail alamaz → 403")
    void teachingAssistant_cannotGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("ADMIN history detail alamaz → 403")
    void admin_cannotGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    @DisplayName("SUPERVISOR history detail alamaz → 403")
    void supervisor_cannotGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL)).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Detail auth yoksa → 403")
    void unauthenticated_cannotGetHistoryDetail() throws Exception {
        mockMvc.perform(get(HISTORY_DETAIL_URL)).andExpect(status().isForbidden());
    }
}

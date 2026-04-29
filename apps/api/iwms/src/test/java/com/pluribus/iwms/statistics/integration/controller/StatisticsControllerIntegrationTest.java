package com.pluribus.iwms.statistics.integration.controller;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = "classpath:db/uc08_statistics_test_data.sql")
@Sql(scripts = "classpath:db/uc08_statistics_cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@DisplayName("UC-08 StatisticsController Integration Tests")
class StatisticsControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    @MockitoBean private EmailService emailService;

    private String coordinatorToken;
    private String adminToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        coordinatorToken = token("coordinator@hacettepe.edu.tr", "COORDINATOR");
        adminToken = token("admin@hacettepe.edu.tr", "ADMIN");
        studentToken = token("student.cs@hacettepe.edu.tr", "STUDENT");
    }

    @Test
    void getStatistics_asCoordinator_returnsRealAggregatesFromDatabase() throws Exception {
        mockMvc.perform(get("/api/coordinator/statistics")
                        .param("academicPeriodId", "1")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(6)))
                .andExpect(jsonPath("$.approvedCount", is(2)))
                .andExpect(jsonPath("$.rejectedCount", is(1)))
                .andExpect(jsonPath("$.completedCount", is(1)))
                .andExpect(jsonPath("$.underReviewCount", is(1)))
                .andExpect(jsonPath("$.draftCount", is(1)))
                .andExpect(jsonPath("$.approvalRate", is(75.0)))
                .andExpect(jsonPath("$.totalRuleViolations", is(4)))
                .andExpect(jsonPath("$.internshipsWithViolations", is(3)))
                .andExpect(jsonPath("$.complianceScore", is(40.0)))
                .andExpect(jsonPath("$.lateSubmissionCount", is(2)))
                .andExpect(jsonPath("$.lateSubmissionRate", is(40)))
                .andExpect(jsonPath("$.departmentBreakdown", hasSize(2)))
                .andExpect(jsonPath("$.departmentBreakdown[*].department",
                        containsInAnyOrder("Computer Engineering", "Artificial Intelligence Engineering")))
                .andExpect(jsonPath("$.ruleBreakdown[*].ruleCode",
                        containsInAnyOrder("DEADLINE_SUBMISSION_WINDOW", "MINIMUM_DURATION", "DUPLICATE_ORGANIZATION")));
    }

    @Test
    void getStatistics_withDateFilter_limitsRowsBeforeCalculatingRates() throws Exception {
        mockMvc.perform(get("/api/coordinator/statistics")
                        .param("academicPeriodId", "1")
                        .param("startDate", "2025-06-01")
                        .param("endDate", "2025-08-31")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.completedCount", is(1)))
                .andExpect(jsonPath("$.approvedCount", is(1)))
                .andExpect(jsonPath("$.underReviewCount", is(1)))
                .andExpect(jsonPath("$.lateSubmissionCount", is(1)))
                .andExpect(jsonPath("$.lateSubmissionRate", is(33)))
                .andExpect(jsonPath("$.departmentBreakdown", hasSize(2)));
    }

    @Test
    void getStatistics_asAdmin_isAllowed() throws Exception {
        mockMvc.perform(get("/api/coordinator/statistics")
                        .param("academicPeriodId", "1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void getStatistics_asStudentIsForbidden() throws Exception {
        mockMvc.perform(get("/api/coordinator/statistics")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void getStatistics_withoutTokenIsForbidden() throws Exception {
        mockMvc.perform(get("/api/coordinator/statistics"))
                .andExpect(status().isForbidden());
    }

    private String token(String email, String role) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return jwtTokenProvider.generateToken(user.getId(), user.getEmail(), role);
    }
}

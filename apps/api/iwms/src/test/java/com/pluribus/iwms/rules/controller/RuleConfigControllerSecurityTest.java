package com.pluribus.iwms.rules.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.rules.dto.RuleConfigDTO;
import com.pluribus.iwms.rules.dto.RuleResultDTO;
import com.pluribus.iwms.rules.dto.UpdateRuleConfigRequest;
import com.pluribus.iwms.rules.service.RuleConfigService;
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

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RuleConfigController.class)
@Import(SecurityConfig.class)
class RuleConfigControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private RuleConfigService ruleConfigService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private RuleConfigDTO configDTO(Long id, String ruleCode, String key) {
        return new RuleConfigDTO(
                id, ruleCode, key, "20",
                "INT", true, "GLOBAL",
                null, Instant.now(), "admin@test.com"
        );
    }

    private RuleResultDTO violationDTO(String ruleCode, String severity) {
        return new RuleResultDTO(
                ruleCode, "Rule " + ruleCode,
                "APPLICATION", "FAILED",
                severity, "Validation failed for rule " + ruleCode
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

        when(ruleConfigService.getAllConfigs()).thenReturn(List.of(
                configDTO(1L, "MINIMUM_DURATION", "MIN_WORKING_DAYS"),
                configDTO(2L, "ENGLISH_REPORT", "BLOCKING")
        ));

        when(ruleConfigService.updateConfig(anyLong(), any(), any()))
                .thenReturn(configDTO(1L, "MINIMUM_DURATION", "MIN_WORKING_DAYS"));

        when(ruleConfigService.getViolationsForInternship(anyLong()))
                .thenReturn(List.of(violationDTO("MINIMUM_DURATION", "BLOCKING")));
    }

    // -----------------------------------------------------------------------
    // GET /api/rules/configs — role-based access
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_all_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].ruleCode").value("MINIMUM_DURATION"))
                .andExpect(jsonPath("$[0].enabled").value(true))
                .andExpect(jsonPath("$[1].ruleCode").value("ENGLISH_REPORT"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_get_all_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_get_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_get_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_get_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_get_configs() throws Exception {
        mockMvc.perform(get("/api/rules/configs"))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // PUT /api/rules/configs/{id} — role-based access
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_update_config() throws Exception {
        var req = new UpdateRuleConfigRequest("25", true);

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ruleCode").value("MINIMUM_DURATION"))
                .andExpect(jsonPath("$.updatedBy").value("admin@test.com"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_update_config() throws Exception {
        var req = new UpdateRuleConfigRequest("30", false);

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_update_config() throws Exception {
        var req = new UpdateRuleConfigRequest("25", true);

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_update_config() throws Exception {
        var req = new UpdateRuleConfigRequest("25", true);

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_update_config() throws Exception {
        var req = new UpdateRuleConfigRequest("25", true);

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // PUT — request body validation
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void update_with_blank_parameterValue_returns_400() throws Exception {
        String body = "{\"parameterValue\": \"   \", \"enabled\": true}";

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void update_with_null_enabled_returns_400() throws Exception {
        String body = "{\"parameterValue\": \"25\"}";

        mockMvc.perform(put("/api/rules/configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // -----------------------------------------------------------------------
    // PUT — exception handling → GlobalExceptionHandler
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void update_nonexistent_config_returns_404_or_500() throws Exception {
        when(ruleConfigService.updateConfig(eq(99L), any(), any()))
                .thenThrow(new NoSuchElementException("ruleConfigNotFound"));

        var req = new UpdateRuleConfigRequest("25", true);

        // NoSuchElementException is mapped to 500 by GlobalExceptionHandler
        // (no specific 404 mapping exists for this exception in the handler)
        mockMvc.perform(put("/api/rules/configs/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(result ->
                        org.assertj.core.api.Assertions.assertThat(
                                result.getResponse().getStatus()
                        ).isIn(404, 500)
                );
    }

    // -----------------------------------------------------------------------
    // GET /api/rules/evaluations/{internshipId} — role-based access
    // -----------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_violations_for_internship() throws Exception {
        mockMvc.perform(get("/api/rules/evaluations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].ruleCode").value("MINIMUM_DURATION"))
                .andExpect(jsonPath("$[0].status").value("FAILED"))
                .andExpect(jsonPath("$[0].severity").value("BLOCKING"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_get_violations_for_internship() throws Exception {
        mockMvc.perform(get("/api/rules/evaluations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_get_violations() throws Exception {
        mockMvc.perform(get("/api/rules/evaluations/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_get_violations() throws Exception {
        mockMvc.perform(get("/api/rules/evaluations/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void violations_for_internship_with_no_failures_returns_empty_array() throws Exception {
        when(ruleConfigService.getViolationsForInternship(42L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/rules/evaluations/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}

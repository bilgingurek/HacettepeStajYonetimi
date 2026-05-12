package com.pluribus.iwms.coordinator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.coordinator.dto.CreateUserRequest;
import com.pluribus.iwms.coordinator.dto.CreateUserResponse;
import com.pluribus.iwms.coordinator.service.UserImportService;
import com.pluribus.iwms.common.config.SecurityConfig;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserCreationController.class)
@Import(SecurityConfig.class)
class UserCreationControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private UserImportService userImportService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private String validBody;

    @BeforeEach
    void setUp() throws Exception {
        // Make the JWT filter a pass-through so @WithMockUser security context is preserved
        doAnswer(inv -> {
            HttpServletRequest req  = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain       = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        // Minimal valid request body (Jackson-serialised map avoids coupling to DTO internals)
        validBody = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "Test",
                "lastName",  "User",
                "email",     "test@example.com",
                "role",      "COORDINATOR"
        ));

        when(userImportService.createUser(any(CreateUserRequest.class)))
                .thenReturn(CreateUserResponse.builder()
                        .userId(1L)
                        .email("test@example.com")
                        .firstName("Test")
                        .lastName("User")
                        .role("COORDINATOR")
                        .message("COORDINATOR account created successfully")
                        .build());
    }

    // ── Authorised roles ──────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_create_user() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("COORDINATOR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_create_user() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isCreated());
    }

    // ── Forbidden roles ───────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_gets_forbidden() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_gets_forbidden() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_gets_forbidden() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden());
    }

    // ── Unauthenticated ───────────────────────────────────────────────────────

    @Test
    void unauthenticated_request_is_rejected() throws Exception {
        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden());
    }

    // ── Bean validation (missing role) ────────────────────────────────────────

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void missing_role_field_returns_400() throws Exception {
        String bodyWithoutRole = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "Test",
                "lastName",  "User",
                "email",     "test@example.com"
        ));

        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithoutRole))
                .andExpect(status().isBadRequest());
    }

    // ── Invalid role string (unknown enum value) ──────────────────────────────

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void invalid_role_string_returns_400() throws Exception {
        String bodyWithBadRole = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "Test",
                "lastName",  "User",
                "email",     "test@example.com",
                "role",      "WIZARD"
        ));

        mockMvc.perform(post("/api/coordinator/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithBadRole))
                .andExpect(status().isBadRequest());
    }
}

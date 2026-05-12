package com.pluribus.iwms.profile.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.profile.dto.ProfileResponse;
import com.pluribus.iwms.profile.service.ProfileService;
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

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private ProfileService profileService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final ProfileResponse STUB_PROFILE = ProfileResponse.builder()
            .userId(1L)
            .email("student@example.com")
            .firstName("Alice")
            .lastName("Smith")
            .displayName("Alice Smith")
            .accountStatus("ACTIVE")
            .roles(Set.of(RoleName.STUDENT))
            .build();

    @BeforeEach
    void setUp() throws Exception {
        // Make JWT filter a pass-through so @WithMockUser security context is preserved
        doAnswer(inv -> {
            HttpServletRequest req  = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain       = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(profileService.getProfile(nullable(String.class))).thenReturn(STUB_PROFILE);
        when(profileService.updateProfile(nullable(String.class), any())).thenReturn(STUB_PROFILE);
    }

    // ── GET /api/profile/me ───────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_get_own_profile() throws Exception {
        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student@example.com"));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_get_own_profile() throws Exception {
        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_own_profile() throws Exception {
        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticated_get_is_rejected() throws Exception {
        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isForbidden());
    }

    // ── PATCH /api/profile/me ─────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_can_patch_own_profile() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "Alice",
                "lastName",  "Updated"
        ));
        mockMvc.perform(patch("/api/profile/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void patch_with_blank_firstName_returns_400() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "",
                "lastName",  "Smith"
        ));
        mockMvc.perform(patch("/api/profile/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticated_patch_is_rejected() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "firstName", "X",
                "lastName",  "Y"
        ));
        mockMvc.perform(patch("/api/profile/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }
}

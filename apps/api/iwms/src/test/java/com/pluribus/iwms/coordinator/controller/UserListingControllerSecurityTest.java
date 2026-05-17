package com.pluribus.iwms.coordinator.controller;

import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.coordinator.dto.UserListResponse;
import com.pluribus.iwms.coordinator.dto.UserStatsDTO;
import com.pluribus.iwms.coordinator.service.UserListingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserListingController.class)
@Import(SecurityConfig.class)
class UserListingControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private UserListingService userListingService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(userListingService.listUsers(anyInt(), anyInt(), isNull(), isNull(), isNull()))
                .thenReturn(new UserListResponse(List.of(), 0, 20, 0, 0));
        when(userListingService.getStats())
                .thenReturn(new UserStatsDTO(0, 0, 0));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_cannot_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_cannot_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_list_users() throws Exception {
        mockMvc.perform(get("/api/coordinator/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_get_stats() throws Exception {
        mockMvc.perform(get("/api/coordinator/users/stats"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_get_stats() throws Exception {
        mockMvc.perform(get("/api/coordinator/users/stats"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannot_get_stats() throws Exception {
        mockMvc.perform(get("/api/coordinator/users/stats"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_cannot_get_stats() throws Exception {
        mockMvc.perform(get("/api/coordinator/users/stats"))
                .andExpect(status().isForbidden());
    }
}

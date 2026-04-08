package com.pluribus.iwms.coordinator.controller;

import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.service.StudentImportService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.context.annotation.Import;

import com.pluribus.iwms.common.config.SecurityConfig;

@WebMvcTest(StudentImportController.class)
@Import(SecurityConfig.class)
class StudentImportControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private StudentImportService studentImportService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private MockMultipartFile validFile;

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

        validFile = new MockMultipartFile(
                "file", "students.xlsx",
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                new byte[]{1, 2, 3}
        );

        when(studentImportService.importStudents(any()))
                .thenReturn(StudentImportResultResponse.success(0, 0, 0));
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_can_call_import_endpoint() throws Exception {
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_call_import_endpoint() throws Exception {
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_gets_forbidden() throws Exception {
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SUPERVISOR")
    void supervisor_gets_forbidden() throws Exception {
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TEACHING_ASSISTANT")
    void teaching_assistant_gets_forbidden() throws Exception {
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticated_request_is_rejected() throws Exception {
        // SecurityConfig has no custom AuthenticationEntryPoint, so stateless anonymous
        // requests receive 403 (not 401) from Spring Security's default behavior.
        mockMvc.perform(multipart("/api/coordinator/students/import")
                        .file(validFile))
                .andExpect(status().isForbidden());
    }
}

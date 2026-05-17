package com.pluribus.iwms.common.audit.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.common.audit.entity.AuditLog;
import com.pluribus.iwms.common.audit.repository.AuditLogRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("AdminAuditController Integration Tests")
class AdminAuditControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    private String adminToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        auditLogRepository.deleteAll();
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ADMIN).build());
        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());

        User admin = userRepository.save(User.builder()
                .email("admin@test.com")
                .firstName("Admin").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        
        User student = userRepository.save(User.builder()
                .email("student@test.com")
                .firstName("Student").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(admin).role(adminRole).build());
        userRoleRepository.save(UserRole.builder().user(student).role(studentRole).build());

        adminToken = jwtTokenProvider.generateToken(admin.getId(), admin.getEmail(), "ADMIN");
        studentToken = jwtTokenProvider.generateToken(student.getId(), student.getEmail(), "STUDENT");

        // Seed sample log
        auditLogRepository.save(AuditLog.builder()
                .email("admin@test.com")
                .actionType("AUTH")
                .status("SUCCESS")
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Test
    @DisplayName("GET /api/admin/audit-logs - ADMIN can fetch logs")
    void getAuditLogs_AsAdmin_ReturnsLogs() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("admin@test.com")));
    }

    @Test
    @DisplayName("GET /api/admin/audit-logs - STUDENT is forbidden")
    void getAuditLogs_AsStudent_Returns403() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/admin/audit-logs - No token returns 403")
    void getAuditLogs_NoToken_Returns403() throws Exception {
        mockMvc.perform(get("/api/admin/audit-logs"))
                .andExpect(status().isForbidden());
    }
}

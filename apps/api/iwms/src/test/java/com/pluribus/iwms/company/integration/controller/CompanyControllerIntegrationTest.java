package com.pluribus.iwms.company.integration.controller;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.EmailService;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.repository.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = "classpath:db/uc08_statistics_test_data.sql")
@Sql(scripts = "classpath:db/uc08_statistics_cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@DisplayName("UC-08 CompanyController Integration Tests")
class CompanyControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CompanyRepository companyRepository;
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
    void findAll_returnsApprovedCompaniesWithInternshipCounts() throws Exception {
        mockMvc.perform(get("/api/coordinator/companies")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("ASELSAN Test")))
                .andExpect(jsonPath("$[0].internshipCount", is(3)))
                .andExpect(jsonPath("$[1].name", is("BAYKAR Test")))
                .andExpect(jsonPath("$[1].internshipCount", is(3)));
    }

    @Test
    void findById_returnsCompanyDetailForCoordinator() throws Exception {
        Long aselsanId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(0).getId();

        mockMvc.perform(get("/api/coordinator/companies/{id}", aselsanId)
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("ASELSAN Test")))
                .andExpect(jsonPath("$.sector", is("TECHNOLOGY")))
                .andExpect(jsonPath("$.internshipCount", is(3)));
    }

    @Test
    void findById_unknownCompanyReturns404() throws Exception {
        mockMvc.perform(get("/api/coordinator/companies/{id}", 99999L)
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAllForAdmin_returnsCompaniesAcrossStatuses() throws Exception {
        mockMvc.perform(get("/api/coordinator/companies/all")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[1].name", is("Archived Test")))
                .andExpect(jsonPath("$[1].status", is("ARCHIVED")));
    }

    @Test
    void adminCanCreateUpdateChangeStatusAndArchiveCompany() throws Exception {
        String createBody = """
                {
                  "name": " Pluribus Tech ",
                  "sector": "SOFTWARE",
                  "description": "Partner company"
                }
                """;

        mockMvc.perform(post("/api/coordinator/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Pluribus Tech")))
                .andExpect(jsonPath("$.status", is("APPROVED")));

        Long companyId = companyRepository.findAllByOrderByNameAsc().stream()
                .filter(company -> company.getName().equals("Pluribus Tech"))
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(put("/api/coordinator/companies/{id}", companyId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Pluribus Labs",
                                  "sector": "",
                                  "address": "Ankara"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Pluribus Labs")))
                .andExpect(jsonPath("$.address", is("Ankara")));

        mockMvc.perform(patch("/api/coordinator/companies/{id}/status", companyId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "newStatus": "SUSPENDED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SUSPENDED")));

        mockMvc.perform(delete("/api/coordinator/companies/{id}", companyId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/coordinator/companies/{id}", companyId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ARCHIVED")));
    }

    @Test
    void adminCanHardDeleteCompanyWithoutInternships() throws Exception {
        mockMvc.perform(post("/api/coordinator/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Delete Me Ltd",
                                  "sector": "SOFTWARE"
                                }
                                """))
                .andExpect(status().isCreated());

        Long companyId = companyRepository.findAllByOrderByNameAsc().stream()
                .filter(company -> company.getName().equals("Delete Me Ltd"))
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(delete("/api/coordinator/companies/{id}/hard", companyId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/coordinator/companies/{id}", companyId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void hardDeleteCompanyWithInternshipsReturnsConflict() throws Exception {
        Long aselsanId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(0).getId();

        mockMvc.perform(delete("/api/coordinator/companies/{id}/hard", aselsanId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("companyHasInternships")));
    }

    @Test
    void createCompany_invalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/coordinator/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void findInternships_returnsCompanyInternshipTableRows() throws Exception {
        Long aselsanId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(0).getId();

        mockMvc.perform(get("/api/coordinator/companies/{id}/internships", aselsanId)
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].studentName").exists())
                .andExpect(jsonPath("$[0].studentNumber").exists())
                .andExpect(jsonPath("$[0].status").exists());
    }

    @Test
    void studentCannotAccessCompanyEndpoints() throws Exception {
        mockMvc.perform(get("/api/coordinator/companies")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotAccessCompanyEndpoints() throws Exception {
        mockMvc.perform(get("/api/coordinator/companies"))
                .andExpect(status().isForbidden());
    }

    private String token(String email, String role) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return jwtTokenProvider.generateToken(user.getId(), user.getEmail(), role);
    }
}

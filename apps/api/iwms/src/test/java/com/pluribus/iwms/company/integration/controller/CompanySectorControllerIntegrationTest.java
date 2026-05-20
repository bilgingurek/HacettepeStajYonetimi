package com.pluribus.iwms.company.integration.controller;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.EmailService;
import com.pluribus.iwms.company.domain.CompanySector;
import com.pluribus.iwms.company.repository.CompanySectorRepository;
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

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = "classpath:db/uc08_statistics_test_data.sql")
@Sql(statements = "DELETE FROM company_sectors", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@Sql(scripts = "classpath:db/uc08_statistics_cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@DisplayName("CompanySectorController Integration Tests")
class CompanySectorControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CompanySectorRepository companySectorRepository;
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

        companySectorRepository.deleteAll();
        companySectorRepository.saveAll(List.of(
                sector("SOFTWARE", "Software", true),
                sector("DEFENSE", "Defense", true),
                sector("ARCHIVED", "Archived", false)
        ));
    }

    @Test
    void findActive_returnsActiveSectorsAlphabetically() throws Exception {
        mockMvc.perform(get("/api/coordinator/company-sectors")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].code", is("DEFENSE")))
                .andExpect(jsonPath("$[0].name", is("Defense")))
                .andExpect(jsonPath("$[0].active", is(true)))
                .andExpect(jsonPath("$[1].code", is("SOFTWARE")));
    }

    @Test
    void findAll_returnsSectorsAcrossStatuses() throws Exception {
        mockMvc.perform(get("/api/coordinator/company-sectors/all")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].name", is("Archived")))
                .andExpect(jsonPath("$[0].active", is(false)))
                .andExpect(jsonPath("$[1].name", is("Defense")))
                .andExpect(jsonPath("$[2].name", is("Software")));
    }

    @Test
    void adminCanCreateUpdateAndArchiveSector() throws Exception {
        mockMvc.perform(post("/api/coordinator/company-sectors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " Advanced Analytics "
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Advanced Analytics")))
                .andExpect(jsonPath("$.code", is("ADVANCED_ANALYTICS")))
                .andExpect(jsonPath("$.active", is(true)));

        CompanySector created = companySectorRepository.findAllByOrderByNameAsc().stream()
                .filter(sector -> sector.getCode().equals("ADVANCED_ANALYTICS"))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(put("/api/coordinator/company-sectors/{id}", created.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Data Platforms",
                                  "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("ADVANCED_ANALYTICS")))
                .andExpect(jsonPath("$.name", is("Data Platforms")))
                .andExpect(jsonPath("$.active", is(false)));

        mockMvc.perform(delete("/api/coordinator/company-sectors/{id}", created.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertThat(companySectorRepository.findById(created.getId()))
                .isPresent()
                .get()
                .extracting(CompanySector::isActive)
                .isEqualTo(false);
    }

    @Test
    void createDuplicateSectorNameReturns400() throws Exception {
        mockMvc.perform(post("/api/coordinator/company-sectors")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " software "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("sectorNameAlreadyExists")));
    }

    @Test
    void createInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/coordinator/company-sectors")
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
    void updateUnknownSectorReturns404() throws Exception {
        mockMvc.perform(put("/api/coordinator/company-sectors/{id}", 99999L)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Cloud"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("companySectorNotFound:99999")));
    }

    @Test
    void studentCannotAccessCompanySectorEndpoints() throws Exception {
        mockMvc.perform(get("/api/coordinator/company-sectors")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotAccessCompanySectorEndpoints() throws Exception {
        mockMvc.perform(get("/api/coordinator/company-sectors"))
                .andExpect(status().isForbidden());
    }

    private String token(String email, String role) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return jwtTokenProvider.generateToken(user.getId(), user.getEmail(), role);
    }

    private static CompanySector sector(String code, String name, boolean active) {
        return CompanySector.builder()
                .code(code)
                .name(name)
                .active(active)
                .build();
    }
}

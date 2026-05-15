package com.pluribus.iwms.faq.integration.controller;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.BlacklistedTokenRepository;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.EmailService;
import com.pluribus.iwms.faq.domain.Faq;
import com.pluribus.iwms.faq.repository.FaqRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("FaqController Integration Tests")
class FaqControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private FaqRepository faqRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private BlacklistedTokenRepository blacklistedTokenRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    @MockitoBean private EmailService emailService;

    private User admin;
    private User student;
    private User coordinator;
    private User supervisor;

    private String adminToken;
    private String studentToken;
    private String coordinatorToken;
    private String supervisorToken;

    // -----------------------------------------------------------------------
    // Mock data setup (migration-style seed in @BeforeEach)
    // -----------------------------------------------------------------------

    @BeforeEach
    void setUp() {
        faqRepository.deleteAll();
        userRoleRepository.deleteAll();
        blacklistedTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ADMIN).build());
        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
        Role coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
        Role supervisorRole = roleRepository.save(Role.builder().name(RoleName.SUPERVISOR).build());

        admin = userRepository.save(User.builder()
                .email("admin@hacettepe.edu.tr").firstName("Admin").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        student = userRepository.save(User.builder()
                .email("student@hacettepe.edu.tr").firstName("Ali").lastName("Veli")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        coordinator = userRepository.save(User.builder()
                .email("coordinator@hacettepe.edu.tr").firstName("Koordinator").lastName("Hoca")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        supervisor = userRepository.save(User.builder()
                .email("supervisor@hacettepe.edu.tr").firstName("Super").lastName("Visor")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(admin).role(adminRole).build());
        userRoleRepository.save(UserRole.builder().user(student).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(coordinator).role(coordinatorRole).build());
        userRoleRepository.save(UserRole.builder().user(supervisor).role(supervisorRole).build());

        adminToken = jwtTokenProvider.generateToken(admin.getId(), admin.getEmail(), "ADMIN");
        studentToken = jwtTokenProvider.generateToken(student.getId(), student.getEmail(), "STUDENT");
        coordinatorToken = jwtTokenProvider.generateToken(coordinator.getId(), coordinator.getEmail(), "COORDINATOR");
        supervisorToken = jwtTokenProvider.generateToken(supervisor.getId(), supervisor.getEmail(), "SUPERVISOR");
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Faq persistFaq(String question, String answer, boolean active) {
        return faqRepository.save(Faq.builder()
                .question(question)
                .answer(answer)
                .active(active)
                .build());
    }

    private Faq persistFaqWithTr(String q, String a, String qTr, String aTr, boolean active) {
        return faqRepository.save(Faq.builder()
                .question(q).answer(a).questionTr(qTr).answerTr(aTr).active(active).build());
    }

    private String toJson(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    // =======================================================================
    // GET /api/faqs — herhangi bir authenticated user
    // =======================================================================

    @Test
    @DisplayName("GET /api/faqs - öğrenci sadece aktif FAQ'ları alabilmeli (soft-delete edilenler gelmez)")
    void getActiveFaqs_asStudent_returnsOnlyActive() throws Exception {
        persistFaq("Active Q1", "Active A1", true);
        persistFaq("Active Q2", "Active A2", true);
        persistFaq("Inactive Q", "Inactive A", false);

        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].isActive", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/faqs - boş DB için boş liste dönmeli")
    void getActiveFaqs_emptyDb_returnsEmpty() throws Exception {
        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/faqs - Türkçe alanlar response'ta yer almalı")
    void getActiveFaqs_returnsBothLanguages() throws Exception {
        persistFaqWithTr("What is IWMS?", "Management system.", "IWMS nedir?", "Yönetim sistemi.", true);

        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question", is("What is IWMS?")))
                .andExpect(jsonPath("$[0].questionTr", is("IWMS nedir?")))
                .andExpect(jsonPath("$[0].answerTr", is("Yönetim sistemi.")));
    }

    @Test
    @DisplayName("GET /api/faqs - token yoksa 403")
    void getActiveFaqs_noToken_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs - geçersiz token ile 403")
    void getActiveFaqs_invalidToken_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // GET /api/faqs/admin — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("GET /api/faqs/admin - ADMIN tüm FAQ'ları (active+inactive) alabilmeli")
    void getAllFaqsForAdmin_asAdmin_returnsAllIncludingInactive() throws Exception {
        persistFaq("Active", "A", true);
        persistFaq("Inactive", "A", false);

        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/faqs/admin - STUDENT erişemez, 403")
    void getAllFaqsForAdmin_asStudent_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - COORDINATOR erişemez, 403")
    void getAllFaqsForAdmin_asCoordinator_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - SUPERVISOR erişemez, 403")
    void getAllFaqsForAdmin_asSupervisor_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + supervisorToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - token yoksa 403")
    void getAllFaqsForAdmin_noToken_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // POST /api/faqs — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("POST /api/faqs - ADMIN yeni FAQ oluşturabilmeli, DB'ye yazılmalı")
    void createFaq_asAdmin_persistsToDatabase() throws Exception {
        String body = toJson(Map.of(
                "question", "How to apply?",
                "answer", "Visit the portal.",
                "questionTr", "Nasıl başvurulur?",
                "answerTr", "Portalı ziyaret edin.",
                "category", "Application",
                "isActive", true
        ));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.question", is("How to apply?")))
                .andExpect(jsonPath("$.questionTr", is("Nasıl başvurulur?")))
                .andExpect(jsonPath("$.category", is("Application")))
                .andExpect(jsonPath("$.isActive", is(true)))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));

        // Verify DB state
        var allFaqs = faqRepository.findAll();
        org.assertj.core.api.Assertions.assertThat(allFaqs).hasSize(1);
        org.assertj.core.api.Assertions.assertThat(allFaqs.get(0).getQuestion()).isEqualTo("How to apply?");
    }

    @Test
    @DisplayName("POST /api/faqs - ADMIN whitespace'li input gönderirse servis trim eder")
    void createFaq_trimsWhitespace() throws Exception {
        String body = toJson(Map.of(
                "question", "  Trimmed question?  ",
                "answer", "  Trimmed answer.  ",
                "questionTr", "  Kırpılmış soru?  ",
                "answerTr", "  Kırpılmış cevap.  ",
                "category", "General",
                "isActive", true
        ));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.question", is("Trimmed question?")))
                .andExpect(jsonPath("$.answer", is("Trimmed answer.")))
                .andExpect(jsonPath("$.questionTr", is("Kırpılmış soru?")))
                .andExpect(jsonPath("$.answerTr", is("Kırpılmış cevap.")));
    }

    @Test
    @DisplayName("POST /api/faqs - isActive alanı yoksa default true olmalı")
    void createFaq_missingIsActive_defaultsToTrue() throws Exception {
        String body = toJson(Map.of(
                "question", "Q",
                "answer", "A",
                "category", "General"
        ));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isActive", is(true)));
    }

    @Test
    @DisplayName("POST /api/faqs - isActive=false ile inactive olarak kaydedilir")
    void createFaq_isActiveFalse_persistsAsInactive() throws Exception {
        String body = toJson(Map.of(
                "question", "Q",
                "answer", "A",
                "category", "General",
                "isActive", false
        ));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isActive", is(false)));
    }

    @Test
    @DisplayName("POST /api/faqs - STUDENT erişemez, 403 ve DB'ye yazılmaz")
    void createFaq_asStudent_returns403AndDoesNotPersist() throws Exception {
        String body = toJson(Map.of("question", "Q", "answer", "A", "category", "General"));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThat(faqRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("POST /api/faqs - ADMIN geçersiz body (boş question) ile 400 alır, DB'ye yazılmaz")
    void createFaq_blankQuestion_returns400() throws Exception {
        String body = toJson(Map.of("question", "", "answer", "A", "category", "General"));

        mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        org.assertj.core.api.Assertions.assertThat(faqRepository.findAll()).isEmpty();
    }

    // =======================================================================
    // PUT /api/faqs/{id} — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("PUT /api/faqs/{id} - ADMIN mevcut FAQ'yı güncelleyebilmeli")
    void updateFaq_asAdmin_updatesExistingFaq() throws Exception {
        Faq existing = persistFaq("Old Q", "Old A", true);

        String body = toJson(Map.of(
                "question", "New Q",
                "answer", "New A",
                "category", "Technical",
                "isActive", false
        ));

        mockMvc.perform(put("/api/faqs/" + existing.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(existing.getId().intValue())))
                .andExpect(jsonPath("$.question", is("New Q")))
                .andExpect(jsonPath("$.answer", is("New A")))
                .andExpect(jsonPath("$.category", is("Technical")))
                .andExpect(jsonPath("$.isActive", is(false)));

        Faq updated = faqRepository.findById(existing.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(updated.getQuestion()).isEqualTo("New Q");
        org.assertj.core.api.Assertions.assertThat(updated.isActive()).isFalse();
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - olmayan id için 404")
    void updateFaq_nonExistentId_returns404() throws Exception {
        String body = toJson(Map.of("question", "Q", "answer", "A", "category", "General"));

        mockMvc.perform(put("/api/faqs/99999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("FAQ not found: 99999")));
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - STUDENT güncelleyemez, 403 ve DB değişmez")
    void updateFaq_asStudent_returns403AndDoesNotModify() throws Exception {
        Faq existing = persistFaq("Original Q", "Original A", true);
        String body = toJson(Map.of("question", "Hacked", "answer", "Hacked", "category", "General"));

        mockMvc.perform(put("/api/faqs/" + existing.getId())
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        Faq unchanged = faqRepository.findById(existing.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(unchanged.getQuestion()).isEqualTo("Original Q");
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - geçersiz body ile 400")
    void updateFaq_blankAnswer_returns400() throws Exception {
        Faq existing = persistFaq("Q", "A", true);
        String body = toJson(Map.of("question", "Valid?", "answer", "", "category", "General"));

        mockMvc.perform(put("/api/faqs/" + existing.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // =======================================================================
    // DELETE /api/faqs/{id} — soft delete, sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/faqs/{id} - ADMIN soft delete yapabilir, kayıt DB'de kalır ama inactive olur")
    void deleteFaq_asAdmin_softDeletesFaq() throws Exception {
        Faq existing = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + existing.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("FAQ deactivated successfully")));

        Faq afterDelete = faqRepository.findById(existing.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(afterDelete.isActive()).isFalse();
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - soft delete sonrası GET /api/faqs listesinde görünmez")
    void deleteFaq_softDeleted_notReturnedByActiveList() throws Exception {
        Faq faq = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + faq.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - soft delete sonrası admin listesinde görünür (inactive olarak)")
    void deleteFaq_softDeleted_stillVisibleInAdminList() throws Exception {
        Faq faq = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + faq.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].isActive", is(false)));
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - olmayan id için 404")
    void deleteFaq_nonExistentId_returns404() throws Exception {
        mockMvc.perform(delete("/api/faqs/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("FAQ not found: 99999")));
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - STUDENT erişemez, 403 ve kayıt değişmez")
    void deleteFaq_asStudent_returns403() throws Exception {
        Faq existing = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + existing.getId())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThat(
                faqRepository.findById(existing.getId()).orElseThrow().isActive()
        ).isTrue();
    }

    // =======================================================================
    // DELETE /api/faqs/{id}/hard — hard delete, sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - ADMIN kalıcı silebilir, DB'de kayıt kalmaz")
    void hardDeleteFaq_asAdmin_removesFromDatabase() throws Exception {
        Faq existing = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + existing.getId() + "/hard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("FAQ deleted permanently")));

        org.assertj.core.api.Assertions.assertThat(faqRepository.findById(existing.getId())).isEmpty();
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - olmayan id için 404")
    void hardDeleteFaq_nonExistentId_returns404() throws Exception {
        mockMvc.perform(delete("/api/faqs/99999/hard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - STUDENT erişemez, 403 ve kayıt silinmez")
    void hardDeleteFaq_asStudent_returns403() throws Exception {
        Faq existing = persistFaq("Q", "A", true);

        mockMvc.perform(delete("/api/faqs/" + existing.getId() + "/hard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThat(faqRepository.findById(existing.getId())).isPresent();
    }

    // =======================================================================
    // Full user journey — end-to-end workflow
    // =======================================================================

    @Test
    @DisplayName("E2E: Admin FAQ oluşturur → öğrenci görür → admin günceller → öğrenci yeni halini görür → admin soft-delete eder → öğrenci görmez")
    void adminLifecycleWorkflow_endToEnd() throws Exception {
        // 1. Admin creates FAQ
        String createBody = toJson(Map.of(
                "question", "Original Q",
                "answer", "Original A",
                "category", "General",
                "isActive", true
        ));
        String createResponse = mockMvc.perform(post("/api/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer id = (Integer) objectMapper.readValue(createResponse, Map.class).get("id");

        // 2. Student sees it
        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].question", is("Original Q")));

        // 3. Admin updates it
        String updateBody = toJson(Map.of(
                "question", "Updated Q",
                "answer", "Updated A",
                "category", "Technical",
                "isActive", true
        ));
        mockMvc.perform(put("/api/faqs/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk());

        // 4. Student sees updated version
        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question", is("Updated Q")));

        // 5. Admin soft-deletes
        mockMvc.perform(delete("/api/faqs/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 6. Student no longer sees it
        mockMvc.perform(get("/api/faqs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 7. Admin still sees it as inactive
        mockMvc.perform(get("/api/faqs/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].isActive", is(false)));
    }
}

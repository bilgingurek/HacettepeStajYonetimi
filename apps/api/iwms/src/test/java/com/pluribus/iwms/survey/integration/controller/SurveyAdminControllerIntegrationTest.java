package com.pluribus.iwms.survey.integration.controller;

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
import com.pluribus.iwms.survey.domain.Survey;
import com.pluribus.iwms.survey.domain.SurveyQuestion;
import com.pluribus.iwms.survey.domain.SurveySubmission;
import com.pluribus.iwms.survey.domain.enums.QuestionType;
import com.pluribus.iwms.survey.repository.SurveyQuestionRepository;
import com.pluribus.iwms.survey.repository.SurveyRepository;
import com.pluribus.iwms.survey.repository.SurveySubmissionRepository;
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

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("SurveyAdminController Integration Tests")
class SurveyAdminControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private SurveyRepository surveyRepository;
    @Autowired private SurveyQuestionRepository questionRepository;
    @Autowired private SurveySubmissionRepository submissionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private BlacklistedTokenRepository blacklistedTokenRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    @MockitoBean private EmailService emailService;

    private String adminToken;
    private String coordinatorToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        submissionRepository.deleteAll();
        surveyRepository.deleteAll();
        userRoleRepository.deleteAll();
        blacklistedTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ADMIN).build());
        Role coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());

        User admin = userRepository.save(User.builder()
                .email("admin@hacettepe.edu.tr").firstName("Admin").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        User coordinator = userRepository.save(User.builder()
                .email("coordinator@hacettepe.edu.tr").firstName("Coord").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        User student = userRepository.save(User.builder()
                .email("student@hacettepe.edu.tr").firstName("Ali").lastName("Veli")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(admin).role(adminRole).build());
        userRoleRepository.save(UserRole.builder().user(coordinator).role(coordinatorRole).build());
        userRoleRepository.save(UserRole.builder().user(student).role(studentRole).build());

        adminToken = jwtTokenProvider.generateToken(admin.getId(), admin.getEmail(), "ADMIN");
        coordinatorToken = jwtTokenProvider.generateToken(coordinator.getId(), coordinator.getEmail(), "COORDINATOR");
        studentToken = jwtTokenProvider.generateToken(student.getId(), student.getEmail(), "STUDENT");
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private Survey persistSurvey(String title, Long periodId, boolean active) {
        return surveyRepository.save(Survey.builder()
                .academicPeriodId(periodId)
                .title(title)
                .active(active)
                .build());
    }

    private SurveyQuestion persistRatingQuestion(Survey survey, int orderIndex) {
        return questionRepository.save(SurveyQuestion.builder()
                .survey(survey)
                .questionText("Stajı nasıl değerlendirirsiniz?")
                .questionType(QuestionType.RATING)
                .orderIndex(orderIndex)
                .archived(false)
                .build());
    }

    private String toJson(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    // =======================================================================
    // GET /api/admin/surveys — anket listesi
    // =======================================================================

    @Test
    @DisplayName("GET /api/admin/surveys - ADMIN boş liste alabilmeli")
    void listSurveys_asAdmin_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/admin/surveys - ADMIN mevcut anketleri alabilmeli")
    void listSurveys_asAdmin_returnsSurveys() throws Exception {
        persistSurvey("Anket 1", 1L, true);
        persistSurvey("Anket 2", 2L, false);

        mockMvc.perform(get("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/admin/surveys - COORDINATOR erişebilmeli")
    void listSurveys_asCoordinator_returns200() throws Exception {
        mockMvc.perform(get("/api/admin/surveys")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/admin/surveys - STUDENT erişememeli, 403")
    void listSurveys_asStudent_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/surveys")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // POST /api/admin/surveys — anket oluşturma
    // =======================================================================

    @Test
    @DisplayName("POST /api/admin/surveys - ADMIN geçerli anket oluşturabilmeli")
    void createSurvey_asAdmin_creates201AndPersists() throws Exception {
        String body = toJson(Map.of(
                "academicPeriodId", 1,
                "title", "2024 Güz Staj Anketi"
        ));

        mockMvc.perform(post("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("2024 Güz Staj Anketi")))
                .andExpect(jsonPath("$.academicPeriodId", is(1)))
                .andExpect(jsonPath("$.active", is(true)));

        assertThat(surveyRepository.findAll()).hasSize(1);
        assertThat(surveyRepository.findAll().get(0).getTitle()).isEqualTo("2024 Güz Staj Anketi");
    }

    @Test
    @DisplayName("POST /api/admin/surveys - aynı dönem için anket zaten varsa 400")
    void createSurvey_duplicatePeriod_returns400() throws Exception {
        persistSurvey("Mevcut Anket", 1L, true);

        String body = toJson(Map.of("academicPeriodId", 1, "title", "Tekrar"));

        mockMvc.perform(post("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("surveyAlreadyExistsForPeriod")));

        assertThat(surveyRepository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("POST /api/admin/surveys - boş title ile 400 (validation)")
    void createSurvey_blankTitle_returns400() throws Exception {
        String body = toJson(Map.of("academicPeriodId", 1, "title", ""));

        mockMvc.perform(post("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        assertThat(surveyRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("POST /api/admin/surveys - STUDENT oluşturamaz, 403")
    void createSurvey_asStudent_returns403() throws Exception {
        String body = toJson(Map.of("academicPeriodId", 1, "title", "Anket"));

        mockMvc.perform(post("/api/admin/surveys")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        assertThat(surveyRepository.findAll()).isEmpty();
    }

    // =======================================================================
    // GET /api/admin/surveys/{id} — anket detayı
    // =======================================================================

    @Test
    @DisplayName("GET /api/admin/surveys/{id} - mevcut anket için detay döner")
    void getSurvey_existingId_returns200WithDetail() throws Exception {
        Survey survey = persistSurvey("Test Anketi", 5L, true);

        mockMvc.perform(get("/api/admin/surveys/" + survey.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(survey.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Test Anketi")))
                .andExpect(jsonPath("$.academicPeriodId", is(5)))
                .andExpect(jsonPath("$.questions", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/admin/surveys/{id} - olmayan id için 404")
    void getSurvey_nonExistentId_returns404() throws Exception {
        mockMvc.perform(get("/api/admin/surveys/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    // =======================================================================
    // PUT /api/admin/surveys/{id} — anket güncelleme
    // =======================================================================

    @Test
    @DisplayName("PUT /api/admin/surveys/{id} - ADMIN güncelleyebilmeli, DB'ye yazılır")
    void updateSurvey_asAdmin_updates200AndPersists() throws Exception {
        Survey survey = persistSurvey("Eski Başlık", 3L, false);

        String body = toJson(Map.of(
                "title", "Yeni Başlık",
                "active", true
        ));

        mockMvc.perform(put("/api/admin/surveys/" + survey.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Yeni Başlık")))
                .andExpect(jsonPath("$.active", is(true)));

        Survey updated = surveyRepository.findById(survey.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("Yeni Başlık");
        assertThat(updated.isActive()).isTrue();
    }

    @Test
    @DisplayName("PUT /api/admin/surveys/{id} - olmayan id için 404")
    void updateSurvey_nonExistentId_returns404() throws Exception {
        String body = toJson(Map.of("title", "T"));

        mockMvc.perform(put("/api/admin/surveys/99999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    // =======================================================================
    // DELETE /api/admin/surveys/{id} — anket silme
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/admin/surveys/{id} - submission olmayan anketi silebilir, 204")
    void deleteSurvey_noSubmissions_returns204AndDeletes() throws Exception {
        Survey survey = persistSurvey("Silinecek Anket", 7L, false);

        mockMvc.perform(delete("/api/admin/surveys/" + survey.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertThat(surveyRepository.findById(survey.getId())).isEmpty();
    }

    @Test
    @DisplayName("DELETE /api/admin/surveys/{id} - submission olan anketi silemez, 400")
    void deleteSurvey_withSubmissions_returns400() throws Exception {
        Survey survey = persistSurvey("Doldurulmuş Anket", 8L, true);
        submissionRepository.save(SurveySubmission.builder()
                .survey(survey)
                .internshipId(999L)
                .build());

        mockMvc.perform(delete("/api/admin/surveys/" + survey.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("cannotDeleteSurveyWithSubmissions")));

        assertThat(surveyRepository.findById(survey.getId())).isPresent();
    }

    // =======================================================================
    // POST /api/admin/surveys/{id}/questions — soru ekleme
    // =======================================================================

    @Test
    @DisplayName("POST /api/admin/surveys/{id}/questions - RATING sorusu eklenir, 201")
    void addQuestion_ratingType_returns201() throws Exception {
        Survey survey = persistSurvey("Anket", 10L, false);

        String body = toJson(Map.of(
                "questionText", "Stajınızı 1-5 arası puanlayın",
                "questionType", "RATING"
        ));

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId() + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.questionText", is("Stajınızı 1-5 arası puanlayın")))
                .andExpect(jsonPath("$.questionType", is("RATING")))
                .andExpect(jsonPath("$.orderIndex", is(0)))
                .andExpect(jsonPath("$.archived", is(false)));

        assertThat(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(survey.getId()))
                .hasSize(1);
    }

    @Test
    @DisplayName("POST /api/admin/surveys/{id}/questions - MULTIPLE_CHOICE seçeneklerle eklenir, 201")
    void addQuestion_multipleChoiceWithOptions_returns201() throws Exception {
        Survey survey = persistSurvey("Anket", 11L, false);

        String body = toJson(Map.of(
                "questionText", "Staj döneminde en çok hangi konuda destek aldınız?",
                "questionType", "MULTIPLE_CHOICE",
                "options", List.of("Teknik destek", "Mentorluk", "Eğitim imkânı", "Kariyer rehberliği")
        ));

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId() + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.questionType", is("MULTIPLE_CHOICE")))
                .andExpect(jsonPath("$.options", hasSize(4)));
    }

    @Test
    @DisplayName("POST /api/admin/surveys/{id}/questions - TEXT sorusu eklenir, 201")
    void addQuestion_textType_returns201() throws Exception {
        Survey survey = persistSurvey("Anket", 12L, false);

        String body = toJson(Map.of(
                "questionText", "Staj sürecinde neler öğrendiniz?",
                "questionType", "TEXT"
        ));

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId() + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.questionType", is("TEXT")));
    }

    @Test
    @DisplayName("POST /api/admin/surveys/{id}/questions - olmayan anket id için 404")
    void addQuestion_nonExistentSurvey_returns404() throws Exception {
        String body = toJson(Map.of("questionText", "S?", "questionType", "RATING"));

        mockMvc.perform(post("/api/admin/surveys/99999/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/admin/surveys/{id}/questions - STUDENT ekleyemez, 403")
    void addQuestion_asStudent_returns403() throws Exception {
        Survey survey = persistSurvey("Anket", 13L, false);
        String body = toJson(Map.of("questionText", "S?", "questionType", "RATING"));

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId() + "/questions")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // DELETE /api/admin/surveys/{id}/questions/{qId} — soru arşivleme
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/admin/surveys/{id}/questions/{qId} - soruyu arşivler, 204")
    void archiveQuestion_existingQuestion_returns204AndArchives() throws Exception {
        Survey survey = persistSurvey("Anket", 20L, false);
        SurveyQuestion question = persistRatingQuestion(survey, 0);

        mockMvc.perform(delete("/api/admin/surveys/" + survey.getId() + "/questions/" + question.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        SurveyQuestion archived = questionRepository.findById(question.getId()).orElseThrow();
        assertThat(archived.isArchived()).isTrue();
        assertThat(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(survey.getId()))
                .isEmpty();
    }

    @Test
    @DisplayName("DELETE /api/admin/surveys/{id}/questions/{qId} - olmayan soru için 404")
    void archiveQuestion_nonExistentQuestion_returns404() throws Exception {
        Survey survey = persistSurvey("Anket", 21L, false);

        mockMvc.perform(delete("/api/admin/surveys/" + survey.getId() + "/questions/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST archive/restore - arşivlenen soru geri alınabilir")
    void restoreQuestion_archivedQuestion_returns204AndRestores() throws Exception {
        Survey survey = persistSurvey("Anket", 22L, false);
        SurveyQuestion question = persistRatingQuestion(survey, 0);

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId()
                        + "/questions/" + question.getId() + "/archive")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertThat(questionRepository.findById(question.getId()).orElseThrow().isArchived()).isTrue();

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId()
                        + "/questions/" + question.getId() + "/restore")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        SurveyQuestion restored = questionRepository.findById(question.getId()).orElseThrow();
        assertThat(restored.isArchived()).isFalse();
    }

    @Test
    @DisplayName("DELETE hard-delete - soruyu kalıcı siler")
    void hardDeleteQuestion_existingQuestion_returns204AndDeletes() throws Exception {
        Survey survey = persistSurvey("Anket", 23L, false);
        SurveyQuestion question = persistRatingQuestion(survey, 0);

        mockMvc.perform(delete("/api/admin/surveys/" + survey.getId()
                        + "/questions/" + question.getId() + "/hard-delete")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertThat(questionRepository.findById(question.getId())).isEmpty();
    }

    // =======================================================================
    // POST /api/admin/surveys/{id}/questions/{qId}/move-up|move-down
    // =======================================================================

    @Test
    @DisplayName("POST move-up - soruyu öncekiyle yer değiştirir, 200")
    void moveQuestionUp_twoQuestions_swapsOrder() throws Exception {
        Survey survey = persistSurvey("Anket", 30L, false);
        SurveyQuestion q1 = persistRatingQuestion(survey, 0);
        SurveyQuestion q2 = questionRepository.save(SurveyQuestion.builder()
                .survey(survey)
                .questionText("Soru 2")
                .questionType(QuestionType.TEXT)
                .orderIndex(1)
                .archived(false)
                .build());

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId() + "/questions/" + q2.getId() + "/move-up")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        assertThat(questionRepository.findById(q2.getId()).orElseThrow().getOrderIndex()).isEqualTo(0);
        assertThat(questionRepository.findById(q1.getId()).orElseThrow().getOrderIndex()).isEqualTo(1);
    }

    // =======================================================================
    // POST /api/admin/surveys/{id}/questions/{qId}/options — seçenek ekleme
    // =======================================================================

    @Test
    @DisplayName("POST options - MULTIPLE_CHOICE sorusuna seçenek ekler, 201")
    void addOption_multipleChoiceQuestion_returns201() throws Exception {
        Survey survey = persistSurvey("Anket", 40L, false);
        SurveyQuestion question = questionRepository.save(SurveyQuestion.builder()
                .survey(survey)
                .questionText("Hangi şirkette?")
                .questionType(QuestionType.MULTIPLE_CHOICE)
                .orderIndex(0)
                .archived(false)
                .build());

        String body = toJson(Map.of("text", "Yazılım şirketi"));

        mockMvc.perform(post("/api/admin/surveys/" + survey.getId()
                        + "/questions/" + question.getId() + "/options")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.optionText", is("Yazılım şirketi")));
    }

    // =======================================================================
    // E2E: Admin anket oluşturur → soru ekler → yayınlar
    // =======================================================================

    @Test
    @DisplayName("E2E: Admin anket oluşturur, soru ekler, yayınlar → STUDENT admin listesine erişemez")
    void endToEnd_adminCreatesAndPublishesSurvey() throws Exception {
        // 1. Create survey
        String createBody = toJson(Map.of("academicPeriodId", 99, "title", "E2E Anketi"));
        String createResponse = mockMvc.perform(post("/api/admin/surveys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer surveyId = (Integer) objectMapper.readValue(createResponse, Map.class).get("id");

        // 2. Add a RATING question
        String qBody = toJson(Map.of("questionText", "Soru 1", "questionType", "RATING"));
        mockMvc.perform(post("/api/admin/surveys/" + surveyId + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(qBody))
                .andExpect(status().isCreated());

        // 3. Verify detail includes the question
        mockMvc.perform(get("/api/admin/surveys/" + surveyId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions", hasSize(1)));

        // 4. Publish the survey
        String publishBody = toJson(Map.of("title", "E2E Anketi", "active", true));
        mockMvc.perform(put("/api/admin/surveys/" + surveyId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(publishBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(true)));

        // 5. Student cannot access admin endpoint
        mockMvc.perform(get("/api/admin/surveys")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }
}

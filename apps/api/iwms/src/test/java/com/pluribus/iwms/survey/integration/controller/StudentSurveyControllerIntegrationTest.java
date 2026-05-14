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
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("StudentSurveyController Integration Tests")
class StudentSurveyControllerIntegrationTest {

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
    @MockitoBean private InternshipRepository internshipRepository;

    private static final String STUDENT_EMAIL = "student@hacettepe.edu.tr";
    private static final Long INTERNSHIP_ID = 1L;
    private static final Long ACADEMIC_PERIOD_ID = 5L;

    private String studentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        submissionRepository.deleteAll();
        surveyRepository.deleteAll();
        userRoleRepository.deleteAll();
        blacklistedTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ADMIN).build());

        User student = userRepository.save(User.builder()
                .email(STUDENT_EMAIL).firstName("Ali").lastName("Veli")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        User admin = userRepository.save(User.builder()
                .email("admin@hacettepe.edu.tr").firstName("Admin").lastName("User")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(student).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(admin).role(adminRole).build());

        studentToken = jwtTokenProvider.generateToken(student.getId(), student.getEmail(), "STUDENT");
        adminToken = jwtTokenProvider.generateToken(admin.getId(), admin.getEmail(), "ADMIN");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Survey persistActiveSurvey(Long periodId) {
        return surveyRepository.save(Survey.builder()
                .academicPeriodId(periodId)
                .title("Test Anketi")
                .active(true)
                .build());
    }

    private Survey persistInactiveSurvey(Long periodId) {
        return surveyRepository.save(Survey.builder()
                .academicPeriodId(periodId)
                .title("Pasif Anket")
                .active(false)
                .build());
    }

    private SurveyQuestion persistRatingQuestion(Survey survey) {
        return questionRepository.save(SurveyQuestion.builder()
                .survey(survey)
                .questionText("Stajı nasıl değerlendirirsiniz?")
                .questionType(QuestionType.RATING)
                .orderIndex(0)
                .archived(false)
                .build());
    }

    private void mockCompletedInternship(String email, Long periodId) {
        Internship internship = mock(Internship.class, RETURNS_DEEP_STUBS);
        when(internship.getStudent().getUser().getEmail()).thenReturn(email);
        when(internship.getCurrentStatus()).thenReturn(InternshipStatus.COMPLETED);
        when(internship.getAcademicPeriodId()).thenReturn(periodId);
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));
    }

    private String toJson(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    // =======================================================================
    // GET /api/student/surveys/internship/{id}/status — anket durum sorgusu
    // =======================================================================

    @Test
    @DisplayName("GET status - dönem için anket yoksa surveyExists=false döner")
    void getSurveyStatus_noSurveyForPeriod_returnsSurveyExistsFalse() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);

        mockMvc.perform(get("/api/student/surveys/internship/" + INTERNSHIP_ID + "/status")
                        .param("academicPeriodId", ACADEMIC_PERIOD_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surveyExists", is(false)))
                .andExpect(jsonPath("$.alreadySubmitted", is(false)));
    }

    @Test
    @DisplayName("GET status - anket var ve doldurulmamışsa alreadySubmitted=false döner")
    void getSurveyStatus_surveyNotSubmitted_returnsNotSubmitted() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        persistActiveSurvey(ACADEMIC_PERIOD_ID);

        mockMvc.perform(get("/api/student/surveys/internship/" + INTERNSHIP_ID + "/status")
                        .param("academicPeriodId", ACADEMIC_PERIOD_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surveyExists", is(true)))
                .andExpect(jsonPath("$.alreadySubmitted", is(false)))
                .andExpect(jsonPath("$.editable", is(true)));
    }

    @Test
    @DisplayName("GET status - anket doldurulmuşsa alreadySubmitted=true döner")
    void getSurveyStatus_surveyAlreadySubmitted_returnsSubmitted() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        submissionRepository.save(SurveySubmission.builder()
                .survey(survey)
                .internshipId(INTERNSHIP_ID)
                .build());

        mockMvc.perform(get("/api/student/surveys/internship/" + INTERNSHIP_ID + "/status")
                        .param("academicPeriodId", ACADEMIC_PERIOD_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadySubmitted", is(true)))
                .andExpect(jsonPath("$.submittedAt").exists());
    }

    @Test
    @DisplayName("GET status - ADMIN öğrenci endpoint'ine erişemez, 403")
    void getSurveyStatus_asAdmin_returns403() throws Exception {
        mockMvc.perform(get("/api/student/surveys/internship/" + INTERNSHIP_ID + "/status")
                        .param("academicPeriodId", ACADEMIC_PERIOD_ID.toString())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET status - staj sahibi olmayan öğrenci erişemez, 403")
    void getSurveyStatus_wrongStudent_returnsForbidden() throws Exception {
        mockCompletedInternship("different@hacettepe.edu.tr", ACADEMIC_PERIOD_ID);

        mockMvc.perform(get("/api/student/surveys/internship/" + INTERNSHIP_ID + "/status")
                        .param("academicPeriodId", ACADEMIC_PERIOD_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // GET /api/student/surveys/{id}?internshipId=... — anket detayı
    // =======================================================================

    @Test
    @DisplayName("GET /api/student/surveys/{id} - aktif anket için detay döner")
    void getSurvey_activeSurvey_returns200() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        persistRatingQuestion(survey);

        mockMvc.perform(get("/api/student/surveys/" + survey.getId())
                        .param("internshipId", INTERNSHIP_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(survey.getId().intValue())))
                .andExpect(jsonPath("$.active", is(true)))
                .andExpect(jsonPath("$.alreadySubmitted", is(false)))
                .andExpect(jsonPath("$.editable", is(true)));
    }

    @Test
    @DisplayName("GET /api/student/surveys/{id} - pasif anket ve submission yoksa 400")
    void getSurvey_inactiveSurveyNoSubmission_returns400() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistInactiveSurvey(ACADEMIC_PERIOD_ID);

        mockMvc.perform(get("/api/student/surveys/" + survey.getId())
                        .param("internshipId", INTERNSHIP_ID.toString())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("surveyNotActive")));
    }

    @Test
    @DisplayName("GET /api/student/surveys/{id} - ADMIN öğrenci endpoint'ine erişemez, 403")
    void getSurvey_asAdmin_returns403() throws Exception {
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);

        mockMvc.perform(get("/api/student/surveys/" + survey.getId())
                        .param("internshipId", INTERNSHIP_ID.toString())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // POST /api/student/surveys/{id}/internship/{id}/submit — anket gönderme
    // =======================================================================

    @Test
    @DisplayName("POST submit - geçerli RATING cevabıyla anket gönderilir, 200")
    void submitSurvey_validRatingAnswer_returns200AndPersists() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        SurveyQuestion question = persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 4))
        ));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        assertThat(submissionRepository.findBySurveyIdAndInternshipId(survey.getId(), INTERNSHIP_ID))
                .isPresent();
    }

    @Test
    @DisplayName("POST submit - aynı anket ikinci kez gönderilebilir (güncelleme), 200")
    void submitSurvey_secondSubmit_updatesExistingSubmission() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        SurveyQuestion question = persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 3))
        ));

        // First submit
        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // Second submit (update)
        String updateBody = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 5))
        ));
        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk());

        assertThat(submissionRepository.countBySurveyId(survey.getId())).isEqualTo(1L);
    }

    @Test
    @DisplayName("POST submit - pasif anket için 400 (surveyNotActive)")
    void submitSurvey_inactiveSurvey_returns400() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistInactiveSurvey(ACADEMIC_PERIOD_ID);
        SurveyQuestion question = persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 4))
        ));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("surveyNotActive")));

        assertThat(submissionRepository.findBySurveyIdAndInternshipId(survey.getId(), INTERNSHIP_ID))
                .isEmpty();
    }

    @Test
    @DisplayName("POST submit - eksik cevaplarla gönderim 400 (surveyAnswersIncomplete)")
    void submitSurvey_missingAnswers_returns400() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", 99999, "ratingValue", 4))
        ));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("surveyAnswersIncomplete")));
    }

    @Test
    @DisplayName("POST submit - geçersiz RATING değeri (0) ile 400 (surveyAnswerInvalid)")
    void submitSurvey_invalidRatingValue_returns400() throws Exception {
        mockCompletedInternship(STUDENT_EMAIL, ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        SurveyQuestion question = persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 0))
        ));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("surveyAnswerInvalid")));
    }

    @Test
    @DisplayName("POST submit - ADMIN öğrenci endpoint'ine erişemez, 403")
    void submitSurvey_asAdmin_returns403() throws Exception {
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);

        String body = toJson(Map.of("answers", List.of()));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST submit - staj sahibi olmayan öğrenci gönderemez, 403")
    void submitSurvey_notInternshipOwner_returnsForbidden() throws Exception {
        mockCompletedInternship("other@hacettepe.edu.tr", ACADEMIC_PERIOD_ID);
        Survey survey = persistActiveSurvey(ACADEMIC_PERIOD_ID);
        SurveyQuestion question = persistRatingQuestion(survey);

        String body = toJson(Map.of(
                "answers", List.of(Map.of("questionId", question.getId(), "ratingValue", 4))
        ));

        mockMvc.perform(post("/api/student/surveys/" + survey.getId()
                        + "/internship/" + INTERNSHIP_ID + "/submit")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }
}

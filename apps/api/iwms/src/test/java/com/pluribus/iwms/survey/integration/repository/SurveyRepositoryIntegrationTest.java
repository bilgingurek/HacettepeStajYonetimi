package com.pluribus.iwms.survey.integration.repository;

import com.pluribus.iwms.survey.domain.Survey;
import com.pluribus.iwms.survey.domain.SurveyAnswer;
import com.pluribus.iwms.survey.domain.SurveyQuestion;
import com.pluribus.iwms.survey.domain.SurveySubmission;
import com.pluribus.iwms.survey.domain.enums.QuestionType;
import com.pluribus.iwms.survey.repository.SurveyAnswerRepository;
import com.pluribus.iwms.survey.repository.SurveyQuestionRepository;
import com.pluribus.iwms.survey.repository.SurveyRepository;
import com.pluribus.iwms.survey.repository.SurveySubmissionRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Survey Repository Integration Tests")
class SurveyRepositoryIntegrationTest {

    @Autowired private SurveyRepository surveyRepository;
    @Autowired private SurveyQuestionRepository questionRepository;
    @Autowired private SurveySubmissionRepository submissionRepository;
    @Autowired private SurveyAnswerRepository answerRepository;
    @Autowired private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        answerRepository.deleteAll();
        answerRepository.flush();
        submissionRepository.deleteAll();
        submissionRepository.flush();
        surveyRepository.deleteAll();
        surveyRepository.flush();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Survey saveSurvey(String title, Long periodId, boolean active) {
        Survey s = surveyRepository.save(Survey.builder()
                .academicPeriodId(periodId)
                .title(title)
                .active(active)
                .build());
        surveyRepository.flush();
        return s;
    }

    private SurveyQuestion saveQuestion(Survey survey, String text, QuestionType type,
                                        int orderIndex, boolean archived) {
        SurveyQuestion q = questionRepository.save(SurveyQuestion.builder()
                .survey(survey)
                .questionText(text)
                .questionType(type)
                .orderIndex(orderIndex)
                .archived(archived)
                .build());
        questionRepository.flush();
        return q;
    }

    private SurveySubmission saveSubmission(Survey survey, Long internshipId) {
        SurveySubmission s = submissionRepository.save(SurveySubmission.builder()
                .survey(survey)
                .internshipId(internshipId)
                .build());
        submissionRepository.flush();
        return s;
    }

    private SurveyAnswer saveAnswer(SurveySubmission submission, Long questionId,
                                    Integer ratingValue, Long optionId, String textValue) {
        SurveyAnswer answer = answerRepository.save(SurveyAnswer.builder()
                .submission(submission)
                .questionId(questionId)
                .ratingValue(ratingValue)
                .optionId(optionId)
                .textValue(textValue)
                .build());
        answerRepository.flush();
        return answer;
    }

    // =======================================================================
    // SurveyRepository
    // =======================================================================

    @Nested
    @DisplayName("SurveyRepository")
    class SurveyRepositoryTests {

        @Test
        @DisplayName("findAllByOrderByCreatedAtDesc: boş repo için boş liste döner")
        void findAll_emptyRepository_returnsEmpty() {
            assertThat(surveyRepository.findAllByOrderByCreatedAtDesc()).isEmpty();
        }

        @Test
        @DisplayName("findAllByOrderByCreatedAtDesc: tüm anketleri createdAt DESC sıralamayla döner")
        void findAll_multipleSurveys_orderedByCreatedAtDesc() throws InterruptedException {
            Survey first = saveSurvey("İlk Anket", 1L, true);
            Thread.sleep(5);
            Survey second = saveSurvey("İkinci Anket", 2L, false);
            Thread.sleep(5);
            Survey third = saveSurvey("Üçüncü Anket", 3L, true);

            List<Survey> result = surveyRepository.findAllByOrderByCreatedAtDesc();

            assertThat(result).hasSize(3);
            assertThat(result.get(0).getId()).isEqualTo(third.getId());
            assertThat(result.get(2).getId()).isEqualTo(first.getId());
        }

        @Test
        @DisplayName("findAllByOrderByCreatedAtDesc: active ve inactive anketlerin ikisini de döner")
        void findAll_mixedActive_returnsAll() {
            saveSurvey("Aktif", 1L, true);
            saveSurvey("Pasif", 2L, false);

            assertThat(surveyRepository.findAllByOrderByCreatedAtDesc()).hasSize(2);
        }

        @Test
        @DisplayName("findByAcademicPeriodId: mevcut dönem için anket döner")
        void findByAcademicPeriodId_exists_returnsSurvey() {
            Survey survey = saveSurvey("Güz Dönemi Anketi", 10L, true);

            Optional<Survey> result = surveyRepository.findByAcademicPeriodId(10L);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(survey.getId());
            assertThat(result.get().getTitle()).isEqualTo("Güz Dönemi Anketi");
        }

        @Test
        @DisplayName("findByAcademicPeriodId: olmayan dönem için empty döner")
        void findByAcademicPeriodId_notExists_returnsEmpty() {
            assertThat(surveyRepository.findByAcademicPeriodId(999L)).isEmpty();
        }

        @Test
        @DisplayName("existsByAcademicPeriodId: mevcut dönem için true döner")
        void existsByAcademicPeriodId_exists_returnsTrue() {
            saveSurvey("Anket", 20L, true);

            assertThat(surveyRepository.existsByAcademicPeriodId(20L)).isTrue();
        }

        @Test
        @DisplayName("existsByAcademicPeriodId: olmayan dönem için false döner")
        void existsByAcademicPeriodId_notExists_returnsFalse() {
            assertThat(surveyRepository.existsByAcademicPeriodId(999L)).isFalse();
        }

        @Test
        @DisplayName("save: @PrePersist ile createdAt ve updatedAt otomatik atanır")
        void save_setsCreatedAtAndUpdatedAt() {
            Survey saved = saveSurvey("Test", 30L, true);

            assertThat(saved.getCreatedAt()).isNotNull();
            assertThat(saved.getUpdatedAt()).isNotNull();
            assertThat(saved.getCreatedAt()).isEqualTo(saved.getUpdatedAt());
        }

        @Test
        @DisplayName("save: @PreUpdate ile updatedAt güncellenir, createdAt değişmez")
        void save_onUpdate_updatedAtChanges() throws InterruptedException {
            Survey saved = saveSurvey("Test", 31L, false);
            entityManager.clear();
            Survey persisted = surveyRepository.findById(saved.getId()).orElseThrow();
            var originalCreated = persisted.getCreatedAt();
            entityManager.clear();
            Thread.sleep(10);

            Survey fetched = surveyRepository.findById(saved.getId()).orElseThrow();
            fetched.setTitle("Güncellenmiş Başlık");
            Survey updated = surveyRepository.saveAndFlush(fetched);

            assertThat(updated.getCreatedAt()).isEqualTo(originalCreated);
            assertThat(updated.getUpdatedAt()).isAfter(originalCreated);
        }
    }

    // =======================================================================
    // SurveyQuestionRepository
    // =======================================================================

    @Nested
    @DisplayName("SurveyQuestionRepository")
    class SurveyQuestionRepositoryTests {

        @Test
        @DisplayName("findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc: arşivlenmemiş soruları sıralı döner")
        void findActiveQuestions_returnsOnlyActiveOrderedByIndex() {
            Survey survey = saveSurvey("Anket", 50L, true);
            saveQuestion(survey, "Soru 3", QuestionType.TEXT, 2, false);
            saveQuestion(survey, "Soru 1", QuestionType.RATING, 0, false);
            saveQuestion(survey, "Soru 2", QuestionType.MULTIPLE_CHOICE, 1, false);
            saveQuestion(survey, "Arşiv Soru", QuestionType.RATING, 3, true);

            List<SurveyQuestion> result = questionRepository
                    .findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(survey.getId());

            assertThat(result).hasSize(3);
            assertThat(result.get(0).getOrderIndex()).isEqualTo(0);
            assertThat(result.get(1).getOrderIndex()).isEqualTo(1);
            assertThat(result.get(2).getOrderIndex()).isEqualTo(2);
            assertThat(result).allMatch(q -> !q.isArchived());
        }

        @Test
        @DisplayName("findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc: tüm sorular arşivliyse boş liste döner")
        void findActiveQuestions_allArchived_returnsEmpty() {
            Survey survey = saveSurvey("Anket", 51L, true);
            saveQuestion(survey, "Arşiv 1", QuestionType.RATING, 0, true);
            saveQuestion(survey, "Arşiv 2", QuestionType.TEXT, 1, true);

            assertThat(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(survey.getId()))
                    .isEmpty();
        }

        @Test
        @DisplayName("findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc: başka anketin sorularını getirmez")
        void findActiveQuestions_isolatedToSurvey() {
            Survey survey1 = saveSurvey("Anket 1", 52L, true);
            Survey survey2 = saveSurvey("Anket 2", 53L, true);
            saveQuestion(survey1, "Anket1 Sorusu", QuestionType.RATING, 0, false);
            saveQuestion(survey2, "Anket2 Sorusu", QuestionType.RATING, 0, false);

            List<SurveyQuestion> result = questionRepository
                    .findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(survey1.getId());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getQuestionText()).isEqualTo("Anket1 Sorusu");
        }

        @Test
        @DisplayName("findMaxOrderIndexBySurveyId: soru yokken -1 döner")
        void findMaxOrderIndex_noQuestions_returnsMinusOne() {
            Survey survey = saveSurvey("Anket", 60L, true);

            assertThat(questionRepository.findMaxOrderIndexBySurveyId(survey.getId())).isEqualTo(-1);
        }

        @Test
        @DisplayName("findMaxOrderIndexBySurveyId: en yüksek orderIndex değerini döner")
        void findMaxOrderIndex_returnsMaxActiveOrderIndex() {
            Survey survey = saveSurvey("Anket", 61L, true);
            saveQuestion(survey, "S1", QuestionType.RATING, 0, false);
            saveQuestion(survey, "S2", QuestionType.TEXT, 1, false);
            saveQuestion(survey, "S3", QuestionType.RATING, 2, false);
            saveQuestion(survey, "Arşiv", QuestionType.TEXT, 99, true);

            assertThat(questionRepository.findMaxOrderIndexBySurveyId(survey.getId())).isEqualTo(2);
        }

        @Test
        @DisplayName("findByIdAndSurveyId: doğru anket ile soru bulunur")
        void findByIdAndSurveyId_correctSurvey_returnsQuestion() {
            Survey survey = saveSurvey("Anket", 70L, true);
            SurveyQuestion question = saveQuestion(survey, "Soru?", QuestionType.RATING, 0, false);

            Optional<SurveyQuestion> result = questionRepository.findByIdAndSurveyId(
                    question.getId(), survey.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getQuestionText()).isEqualTo("Soru?");
        }

        @Test
        @DisplayName("findByIdAndSurveyId: yanlış anket id ile empty döner")
        void findByIdAndSurveyId_wrongSurvey_returnsEmpty() {
            Survey survey1 = saveSurvey("Anket 1", 71L, true);
            Survey survey2 = saveSurvey("Anket 2", 72L, true);
            SurveyQuestion question = saveQuestion(survey1, "Soru?", QuestionType.RATING, 0, false);

            Optional<SurveyQuestion> result = questionRepository.findByIdAndSurveyId(
                    question.getId(), survey2.getId());

            assertThat(result).isEmpty();
        }
    }

    // =======================================================================
    // SurveySubmissionRepository
    // =======================================================================

    @Nested
    @DisplayName("SurveySubmissionRepository")
    class SurveySubmissionRepositoryTests {

        @Test
        @DisplayName("findBySurveyIdAndInternshipId: mevcut submission için döner")
        void findBySurveyAndInternship_exists_returnsSubmission() {
            Survey survey = saveSurvey("Anket", 80L, true);
            SurveySubmission submission = saveSubmission(survey, 42L);

            Optional<SurveySubmission> result = submissionRepository
                    .findBySurveyIdAndInternshipId(survey.getId(), 42L);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(submission.getId());
            assertThat(result.get().getInternshipId()).isEqualTo(42L);
        }

        @Test
        @DisplayName("findBySurveyIdAndInternshipId: olmayan submission için empty döner")
        void findBySurveyAndInternship_notExists_returnsEmpty() {
            Survey survey = saveSurvey("Anket", 81L, true);

            assertThat(submissionRepository.findBySurveyIdAndInternshipId(survey.getId(), 99L))
                    .isEmpty();
        }

        @Test
        @DisplayName("findBySurveyIdAndInternshipId: farklı staj id ile empty döner")
        void findBySurveyAndInternship_differentInternship_returnsEmpty() {
            Survey survey = saveSurvey("Anket", 82L, true);
            saveSubmission(survey, 10L);

            assertThat(submissionRepository.findBySurveyIdAndInternshipId(survey.getId(), 20L))
                    .isEmpty();
        }

        @Test
        @DisplayName("countBySurveyId: submission olmayan anket için 0 döner")
        void countBySurveyId_noSubmissions_returnsZero() {
            Survey survey = saveSurvey("Anket", 90L, true);

            assertThat(submissionRepository.countBySurveyId(survey.getId())).isZero();
        }

        @Test
        @DisplayName("countBySurveyId: doğru submission sayısını döner")
        void countBySurveyId_multipleSubmissions_returnsCorrectCount() {
            Survey survey = saveSurvey("Anket", 91L, true);
            saveSubmission(survey, 1L);
            saveSubmission(survey, 2L);
            saveSubmission(survey, 3L);

            assertThat(submissionRepository.countBySurveyId(survey.getId())).isEqualTo(3L);
        }

        @Test
        @DisplayName("countBySurveyId: başka anketin submissionları sayıma dahil edilmez")
        void countBySurveyId_otherSurveySubmissions_notCounted() {
            Survey survey1 = saveSurvey("Anket 1", 92L, true);
            Survey survey2 = saveSurvey("Anket 2", 93L, true);
            saveSubmission(survey1, 1L);
            saveSubmission(survey2, 2L);
            saveSubmission(survey2, 3L);

            assertThat(submissionRepository.countBySurveyId(survey1.getId())).isEqualTo(1L);
            assertThat(submissionRepository.countBySurveyId(survey2.getId())).isEqualTo(2L);
        }

        @Test
        @DisplayName("save: @PrePersist ile submittedAt, createdAt ve updatedAt otomatik atanır")
        void save_setsTimestampsOnPersist() {
            Survey survey = saveSurvey("Anket", 95L, true);
            SurveySubmission saved = saveSubmission(survey, 1L);

            assertThat(saved.getSubmittedAt()).isNotNull();
            assertThat(saved.getCreatedAt()).isNotNull();
            assertThat(saved.getUpdatedAt()).isNotNull();
        }
    }

    // =======================================================================
    // SurveyAnswerRepository
    // =======================================================================

    @Nested
    @DisplayName("SurveyAnswerRepository")
    class SurveyAnswerRepositoryTests {

        @Test
        @DisplayName("deleteByQuestionIdAndSurveyId: sadece ilgili anketin ilgili soru cevaplarını siler")
        void deleteByQuestionIdAndSurveyId_deletesOnlyMatchingQuestionAnswers() {
            Survey survey = saveSurvey("Anket 1", 100L, true);
            Survey otherSurvey = saveSurvey("Anket 2", 101L, true);
            SurveyQuestion targetQuestion = saveQuestion(survey, "Puan?", QuestionType.RATING, 0, false);
            SurveyQuestion otherQuestion = saveQuestion(survey, "Yorum?", QuestionType.TEXT, 1, false);
            SurveyQuestion otherSurveyQuestion = saveQuestion(otherSurvey, "Diğer?", QuestionType.RATING, 0, false);
            SurveySubmission firstSubmission = saveSubmission(survey, 1L);
            SurveySubmission secondSubmission = saveSubmission(survey, 2L);
            SurveySubmission otherSurveySubmission = saveSubmission(otherSurvey, 3L);
            saveAnswer(firstSubmission, targetQuestion.getId(), 5, null, null);
            saveAnswer(secondSubmission, targetQuestion.getId(), 4, null, null);
            saveAnswer(firstSubmission, otherQuestion.getId(), null, null, "Güzel geçti");
            saveAnswer(otherSurveySubmission, otherSurveyQuestion.getId(), 3, null, null);

            answerRepository.deleteByQuestionIdAndSurveyId(targetQuestion.getId(), survey.getId());

            assertThat(answerRepository.findByQuestionIdAndSurveyId(targetQuestion.getId(), survey.getId()))
                    .isEmpty();
            assertThat(answerRepository.findByQuestionIdAndSurveyId(otherQuestion.getId(), survey.getId()))
                    .hasSize(1);
            assertThat(answerRepository.findByQuestionIdAndSurveyId(otherSurveyQuestion.getId(), otherSurvey.getId()))
                    .hasSize(1);
        }
    }
}

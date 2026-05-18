package com.pluribus.iwms.survey.service;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.survey.domain.Survey;
import com.pluribus.iwms.survey.domain.SurveyQuestion;
import com.pluribus.iwms.survey.domain.SurveySubmission;
import com.pluribus.iwms.survey.domain.enums.QuestionType;
import com.pluribus.iwms.survey.dto.*;
import com.pluribus.iwms.survey.exception.SurveyNotFoundException;
import com.pluribus.iwms.survey.mapper.SurveyMapper;
import com.pluribus.iwms.survey.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SurveyService Unit Tests")
class SurveyServiceTest {

    @Mock private SurveyRepository surveyRepository;
    @Mock private SurveyQuestionRepository questionRepository;
    @Mock private SurveyQuestionOptionRepository optionRepository;
    @Mock private SurveySubmissionRepository submissionRepository;
    @Mock private SurveyAnswerRepository answerRepository;
    @Mock private InternshipRepository internshipRepository;
    @Mock private SurveyMapper mapper;

    @InjectMocks private SurveyService surveyService;

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Survey survey(Long id, Long periodId, boolean active, LocalDate deadline) {
        Survey s = Survey.builder()
                .id(id)
                .academicPeriodId(periodId)
                .title("Staj Değerlendirme Anketi")
                .active(active)
                .responseEditDeadline(deadline)
                .build();
        return s;
    }

    private SurveyQuestion ratingQuestion(Long id, Survey survey, int orderIndex) {
        SurveyQuestion q = SurveyQuestion.builder()
                .id(id)
                .questionText("Stajı nasıl değerlendirirsiniz?")
                .questionType(QuestionType.RATING)
                .orderIndex(orderIndex)
                .archived(false)
                .build();
        q.setSurvey(survey);
        return q;
    }

    private SurveySubmission submission(Long id, Survey survey, Long internshipId) {
        return SurveySubmission.builder()
                .id(id)
                .survey(survey)
                .internshipId(internshipId)
                .submittedAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    private SurveyDetailResponse detailResponse(Long id) {
        return SurveyDetailResponse.builder()
                .id(id).title("Test").academicPeriodId(1L).active(true)
                .questions(List.of()).createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
    }

    private SurveySummaryResponse summaryResponse(Long id) {
        return SurveySummaryResponse.builder()
                .id(id).title("Test").academicPeriodId(1L).active(true)
                .submissionCount(0L).createdAt(Instant.now())
                .build();
    }

    private SurveyQuestionResponse questionResponse(Long id) {
        return SurveyQuestionResponse.builder()
                .id(id).questionText("Test?").questionType(QuestionType.RATING)
                .orderIndex(0).archived(false).options(List.of())
                .build();
    }

    private Internship mockInternship(String email, Long periodId, InternshipStatus status) {
        Internship i = mock(Internship.class, RETURNS_DEEP_STUBS);
        lenient().when(i.getStudent().getUser().getEmail()).thenReturn(email);
        lenient().when(i.getCurrentStatus()).thenReturn(status);
        lenient().when(i.getInternshipPeriod()).thenReturn(periodId);
        return i;
    }

    private SubmitSurveyRequest buildSubmitRequest(Long questionId, Integer rating) {
        SubmitSurveyRequest.AnswerItem item = mock(SubmitSurveyRequest.AnswerItem.class);
        lenient().when(item.getQuestionId()).thenReturn(questionId);
        lenient().when(item.getRatingValue()).thenReturn(rating);
        lenient().when(item.getOptionId()).thenReturn(null);
        lenient().when(item.getTextValue()).thenReturn(null);

        SubmitSurveyRequest req = mock(SubmitSurveyRequest.class);
        lenient().when(req.getAnswers()).thenReturn(List.of(item));
        return req;
    }

    // ── createSurvey ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("createSurvey()")
    class CreateSurvey {

        @Test
        @DisplayName("happy path: anket oluşturulur ve detay response döner")
        void happyPath_savesAndReturnsDetail() {
            CreateSurveyRequest req = mock(CreateSurveyRequest.class);
            when(req.getAcademicPeriodId()).thenReturn(1L);
            lenient().when(req.getTitle()).thenReturn("Anket");
            lenient().when(req.getDescription()).thenReturn(null);
            lenient().when(req.getResponseEditDeadline()).thenReturn(null);

            Survey saved = survey(1L, 1L, true, null);
            SurveyDetailResponse dto = detailResponse(1L);

            when(surveyRepository.existsByAcademicPeriodId(1L)).thenReturn(false);
            when(surveyRepository.save(any())).thenReturn(saved);
            when(mapper.toDetailResponse(saved)).thenReturn(dto);

            SurveyDetailResponse result = surveyService.createSurvey(req);

            assertThat(result.getId()).isEqualTo(1L);
            verify(surveyRepository).save(any(Survey.class));
        }

        @Test
        @DisplayName("aynı dönem için anket zaten varsa IllegalArgumentException fırlatır")
        void duplicatePeriod_throwsIllegalArgument() {
            CreateSurveyRequest req = mock(CreateSurveyRequest.class);
            when(req.getAcademicPeriodId()).thenReturn(1L);
            lenient().when(req.getTitle()).thenReturn("Anket");

            when(surveyRepository.existsByAcademicPeriodId(1L)).thenReturn(true);

            assertThatThrownBy(() -> surveyService.createSurvey(req))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("surveyAlreadyExistsForPeriod");

            verify(surveyRepository, never()).save(any());
        }
    }

    // ── listSurveys ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("listSurveys()")
    class ListSurveys {

        @Test
        @DisplayName("anketleri submission sayısıyla birlikte döner")
        void returnsMappedSummaries() {
            Survey s1 = survey(1L, 1L, true, null);
            Survey s2 = survey(2L, 2L, false, null);

            when(surveyRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(s1, s2));
            when(submissionRepository.countBySurveyId(1L)).thenReturn(5L);
            when(submissionRepository.countBySurveyId(2L)).thenReturn(0L);
            when(mapper.toSummaryResponse(s1, 5L)).thenReturn(summaryResponse(1L));
            when(mapper.toSummaryResponse(s2, 0L)).thenReturn(summaryResponse(2L));

            List<SurveySummaryResponse> result = surveyService.listSurveys();

            assertThat(result).hasSize(2);
            verify(submissionRepository, times(2)).countBySurveyId(any());
        }

        @Test
        @DisplayName("repository boşsa boş liste döner")
        void emptyRepository_returnsEmptyList() {
            when(surveyRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

            assertThat(surveyService.listSurveys()).isEmpty();
        }
    }

    // ── getSurveyDetail ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("getSurveyDetail()")
    class GetSurveyDetail {

        @Test
        @DisplayName("mevcut anket için detay döner")
        void found_returnsDetail() {
            Survey s = survey(1L, 1L, true, null);
            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(mapper.toDetailResponseWithArchived(s)).thenReturn(detailResponse(1L));

            SurveyDetailResponse result = surveyService.getSurveyDetail(1L);
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("bulunamazsa SurveyNotFoundException fırlatır")
        void notFound_throwsSurveyNotFoundException() {
            when(surveyRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> surveyService.getSurveyDetail(99L))
                    .isInstanceOf(SurveyNotFoundException.class);
        }
    }

    // ── deleteSurvey ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("deleteSurvey()")
    class DeleteSurvey {

        @Test
        @DisplayName("submission olmayan anketi siler")
        void noSubmissions_deletesSuccessfully() {
            Survey s = survey(1L, 1L, true, null);
            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(submissionRepository.countBySurveyId(1L)).thenReturn(0L);

            surveyService.deleteSurvey(1L);

            verify(surveyRepository).delete(s);
        }

        @Test
        @DisplayName("submission olan anketi silmeye çalışınca IllegalArgumentException fırlatır")
        void withSubmissions_throwsIllegalArgument() {
            Survey s = survey(1L, 1L, true, null);
            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(submissionRepository.countBySurveyId(1L)).thenReturn(3L);

            assertThatThrownBy(() -> surveyService.deleteSurvey(1L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("cannotDeleteSurveyWithSubmissions");

            verify(surveyRepository, never()).delete(any());
        }
    }

    // ── addQuestion ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("addQuestion()")
    class AddQuestion {

        @Test
        @DisplayName("RATING sorusu doğru orderIndex ile eklenir")
        void ratingQuestion_createsWithCorrectOrderIndex() {
            Survey s = survey(1L, 1L, true, null);
            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(questionRepository.findMaxOrderIndexBySurveyId(1L)).thenReturn(1);

            SurveyQuestion saved = ratingQuestion(10L, s, 2);
            when(questionRepository.save(any())).thenReturn(saved);
            when(mapper.toQuestionResponse(saved)).thenReturn(questionResponse(10L));

            CreateQuestionRequest req = mock(CreateQuestionRequest.class);
            when(req.getQuestionText()).thenReturn("Stajı nasıl buldunuz?");
            when(req.getQuestionType()).thenReturn(QuestionType.RATING);
            lenient().when(req.getOptions()).thenReturn(null);

            SurveyQuestionResponse result = surveyService.addQuestion(1L, req);

            assertThat(result.getId()).isEqualTo(10L);
            verify(questionRepository).save(argThat(q -> q.getOrderIndex() == 2));
        }
    }

    // ── archiveQuestion ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("archiveQuestion()")
    class ArchiveQuestion {

        @Test
        @DisplayName("soruyu archived=true yapar")
        void setsArchivedToTrue() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q = ratingQuestion(10L, s, 0);

            when(questionRepository.findByIdAndSurveyId(10L, 1L)).thenReturn(Optional.of(q));
            when(questionRepository.save(q)).thenReturn(q);

            surveyService.archiveQuestion(1L, 10L);

            assertThat(q.isArchived()).isTrue();
            verify(questionRepository).save(q);
        }

        @Test
        @DisplayName("restoreQuestion: archived=false yapar ve aktif listenin sonuna alır")
        void restoreQuestion_setsArchivedFalseAndMovesToEnd() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q = ratingQuestion(10L, s, 0);
            q.setArchived(true);

            when(questionRepository.findByIdAndSurveyId(10L, 1L)).thenReturn(Optional.of(q));
            when(questionRepository.findMaxOrderIndexBySurveyId(1L)).thenReturn(1);
            when(questionRepository.save(q)).thenReturn(q);

            surveyService.restoreQuestion(1L, 10L);

            assertThat(q.isArchived()).isFalse();
            assertThat(q.getOrderIndex()).isEqualTo(2);
            verify(questionRepository).save(q);
        }

        @Test
        @DisplayName("deleteQuestion: cevapleri temizler ve soruyu kalıcı siler")
        void deleteQuestion_deletesAnswersAndQuestion() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q = ratingQuestion(10L, s, 0);

            when(questionRepository.findByIdAndSurveyId(10L, 1L)).thenReturn(Optional.of(q));

            surveyService.deleteQuestion(1L, 10L);

            verify(answerRepository).deleteByQuestionIdAndSurveyId(10L, 1L);
            verify(questionRepository).delete(q);
        }
    }

    // ── moveQuestion ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("moveQuestionUp() / moveQuestionDown()")
    class MoveQuestion {

        @Test
        @DisplayName("moveQuestionUp: önceki soruyla orderIndex değiştirir")
        void moveUp_swapsWithPrevious() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q1 = ratingQuestion(1L, s, 0);
            SurveyQuestion q2 = ratingQuestion(2L, s, 1);

            when(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(1L))
                    .thenReturn(new ArrayList<>(List.of(q1, q2)));
            when(questionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            surveyService.moveQuestionUp(1L, 2L);

            assertThat(q2.getOrderIndex()).isEqualTo(0);
            assertThat(q1.getOrderIndex()).isEqualTo(1);
        }

        @Test
        @DisplayName("moveQuestionUp: ilk soruysa işlem yapmaz")
        void moveUp_firstQuestion_doesNothing() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q1 = ratingQuestion(1L, s, 0);

            when(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(1L))
                    .thenReturn(new ArrayList<>(List.of(q1)));

            surveyService.moveQuestionUp(1L, 1L);

            verify(questionRepository, never()).save(any());
        }

        @Test
        @DisplayName("moveQuestionDown: sonraki soruyla orderIndex değiştirir")
        void moveDown_swapsWithNext() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q1 = ratingQuestion(1L, s, 0);
            SurveyQuestion q2 = ratingQuestion(2L, s, 1);

            when(questionRepository.findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(1L))
                    .thenReturn(new ArrayList<>(List.of(q1, q2)));
            when(questionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            surveyService.moveQuestionDown(1L, 1L);

            assertThat(q1.getOrderIndex()).isEqualTo(1);
            assertThat(q2.getOrderIndex()).isEqualTo(0);
        }
    }

    // ── getSurveyStatusForInternship ─────────────────────────────────────────

    @Nested
    @DisplayName("getSurveyStatusForInternship()")
    class GetSurveyStatus {

        @Test
        @DisplayName("dönem için anket yoksa surveyExists=false döner")
        void noSurveyForPeriod_returnsSurveyExistsFalse() {
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
            when(surveyRepository.findByAcademicPeriodId(1L)).thenReturn(Optional.empty());

            SurveyStatusResponse result = surveyService.getSurveyStatusForInternship(1L, 1L, "student@test.com");

            assertThat(result.isSurveyExists()).isFalse();
            assertThat(result.isAlreadySubmitted()).isFalse();
        }

        @Test
        @DisplayName("anket var ve henüz doldurulmamışsa alreadySubmitted=false ve editable döner")
        void surveyExistsNotSubmitted_returnsEditableTrue() {
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);
            Survey s = survey(1L, 1L, true, null);

            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
            when(surveyRepository.findByAcademicPeriodId(1L)).thenReturn(Optional.of(s));
            when(submissionRepository.findBySurveyIdAndInternshipId(1L, 1L)).thenReturn(Optional.empty());

            SurveyStatusResponse result = surveyService.getSurveyStatusForInternship(1L, 1L, "student@test.com");

            assertThat(result.isSurveyExists()).isTrue();
            assertThat(result.isAlreadySubmitted()).isFalse();
            assertThat(result.isEditable()).isTrue();
        }

        @Test
        @DisplayName("anket doldurulmuşsa alreadySubmitted=true döner")
        void surveySubmitted_returnsAlreadySubmittedTrue() {
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);
            Survey s = survey(1L, 1L, true, null);
            SurveySubmission sub = submission(100L, s, 1L);

            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
            when(surveyRepository.findByAcademicPeriodId(1L)).thenReturn(Optional.of(s));
            when(submissionRepository.findBySurveyIdAndInternshipId(1L, 1L)).thenReturn(Optional.of(sub));

            SurveyStatusResponse result = surveyService.getSurveyStatusForInternship(1L, 1L, "student@test.com");

            assertThat(result.isAlreadySubmitted()).isTrue();
            assertThat(result.getSubmittedAt()).isNotNull();
        }
    }

    // ── submitSurvey ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("submitSurvey()")
    class SubmitSurvey {

        private Survey activeSurveyWithRatingQuestion() {
            Survey s = survey(1L, 1L, true, null);
            SurveyQuestion q = ratingQuestion(10L, s, 0);
            s.getQuestions().add(q);
            return s;
        }

        @Test
        @DisplayName("anket aktif değilse IllegalArgumentException fırlatır")
        void surveyNotActive_throwsIllegalArgument() {
            Survey s = survey(1L, 1L, false, null);
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);

            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

            SubmitSurveyRequest req = buildSubmitRequest(10L, 4);

            assertThatThrownBy(() -> surveyService.submitSurvey(1L, 1L, req, "student@test.com"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("surveyNotActive");

            verify(submissionRepository, never()).save(any());
        }

        @Test
        @DisplayName("cevap değiştirme süresi geçmişse IllegalStateException fırlatır")
        void deadlinePassed_throwsIllegalState() {
            Survey s = survey(1L, 1L, true, LocalDate.now().minusDays(1));
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);

            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

            SubmitSurveyRequest req = buildSubmitRequest(10L, 4);

            assertThatThrownBy(() -> surveyService.submitSurvey(1L, 1L, req, "student@test.com"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("surveyEditDeadlinePassed");

            verify(submissionRepository, never()).save(any());
        }

        @Test
        @DisplayName("yeni submission oluşturulur ve cevaplar kaydedilir")
        void newSubmission_savesSubmissionAndAnswers() {
            Survey s = activeSurveyWithRatingQuestion();
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);
            SurveySubmission savedSub = submission(100L, s, 1L);

            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
            when(submissionRepository.findBySurveyIdAndInternshipId(1L, 1L)).thenReturn(Optional.empty());
            when(submissionRepository.save(any())).thenReturn(savedSub);

            SubmitSurveyRequest req = buildSubmitRequest(10L, 4);
            surveyService.submitSurvey(1L, 1L, req, "student@test.com");

            verify(submissionRepository).save(any(SurveySubmission.class));
            verify(answerRepository).save(any());
        }

        @Test
        @DisplayName("eksik cevap gönderilirse IllegalArgumentException fırlatır")
        void incompleteAnswers_throwsIllegalArgument() {
            Survey s = activeSurveyWithRatingQuestion();
            Internship internship = mockInternship("student@test.com", 1L, InternshipStatus.COMPLETED);

            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

            // Wrong questionId — doesn't match the survey's question
            SubmitSurveyRequest req = buildSubmitRequest(999L, 4);

            assertThatThrownBy(() -> surveyService.submitSurvey(1L, 1L, req, "student@test.com"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("surveyAnswersIncomplete");
        }

        @Test
        @DisplayName("başkasının stajına erişmeye çalışınca IllegalStateException fırlatır")
        void wrongStudentEmail_throwsForbidden() {
            Survey s = activeSurveyWithRatingQuestion();
            Internship internship = mockInternship("other@test.com", 1L, InternshipStatus.COMPLETED);

            when(surveyRepository.findById(1L)).thenReturn(Optional.of(s));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

            SubmitSurveyRequest req = buildSubmitRequest(10L, 4);

            assertThatThrownBy(() -> surveyService.submitSurvey(1L, 1L, req, "attacker@test.com"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("forbidden");
        }
    }
}

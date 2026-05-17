package com.pluribus.iwms.survey.service;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.survey.domain.*;
import com.pluribus.iwms.survey.domain.enums.QuestionType;
import com.pluribus.iwms.survey.dto.*;
import com.pluribus.iwms.survey.exception.SurveyNotFoundException;
import com.pluribus.iwms.survey.mapper.SurveyMapper;
import com.pluribus.iwms.survey.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final SurveyQuestionRepository questionRepository;
    private final SurveyQuestionOptionRepository optionRepository;
    private final SurveySubmissionRepository submissionRepository;
    private final SurveyAnswerRepository answerRepository;
    private final InternshipRepository internshipRepository;
    private final SurveyMapper mapper;

    // ── Admin: Survey CRUD ──────────────────────────────────────────────────

    @Transactional
    public SurveyDetailResponse createSurvey(CreateSurveyRequest request) {
        if (surveyRepository.existsByAcademicPeriodId(request.getAcademicPeriodId())) {
            throw new IllegalArgumentException("surveyAlreadyExistsForPeriod");
        }
        Survey survey = Survey.builder()
                .academicPeriodId(request.getAcademicPeriodId())
                .title(request.getTitle())
                .description(request.getDescription())
                .responseEditDeadline(request.getResponseEditDeadline())
                .build();
        survey = surveyRepository.save(survey);
        log.info("Survey created: id={}, period={}", survey.getId(), survey.getAcademicPeriodId());
        return mapper.toDetailResponse(survey);
    }

    @Transactional(readOnly = true)
    public List<SurveySummaryResponse> listSurveys() {
        return surveyRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(s -> mapper.toSummaryResponse(s, submissionRepository.countBySurveyId(s.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public SurveyDetailResponse getSurveyDetail(Long surveyId) {
        Survey survey = findSurvey(surveyId);
        return mapper.toDetailResponseWithArchived(survey);
    }

    @Transactional
    public SurveyDetailResponse updateSurvey(Long surveyId, UpdateSurveyRequest request) {
        Survey survey = findSurvey(surveyId);
        survey.setTitle(request.getTitle());
        survey.setDescription(request.getDescription());
        survey.setResponseEditDeadline(request.getResponseEditDeadline());
        if (request.getActive() != null) {
            survey.setActive(request.getActive());
        }
        return mapper.toDetailResponseWithArchived(surveyRepository.save(survey));
    }

    @Transactional
    public void deleteSurvey(Long surveyId) {
        Survey survey = findSurvey(surveyId);
        if (submissionRepository.countBySurveyId(surveyId) > 0) {
            throw new IllegalArgumentException("cannotDeleteSurveyWithSubmissions");
        }
        surveyRepository.delete(survey);
        log.info("Survey deleted: id={}", surveyId);
    }

    // ── Admin: Question CRUD ────────────────────────────────────────────────

    @Transactional
    public SurveyQuestionResponse addQuestion(Long surveyId, CreateQuestionRequest request) {
        Survey survey = findSurvey(surveyId);
        int nextOrder = questionRepository.findMaxOrderIndexBySurveyId(surveyId) + 1;

        SurveyQuestion question = SurveyQuestion.builder()
                .survey(survey)
                .questionText(request.getQuestionText())
                .questionType(request.getQuestionType())
                .orderIndex(nextOrder)
                .build();

        question = questionRepository.save(question);

        if (request.getQuestionType() == QuestionType.MULTIPLE_CHOICE
                && request.getOptions() != null) {
            int idx = 0;
            for (String optText : request.getOptions()) {
                SurveyQuestionOption opt = SurveyQuestionOption.builder()
                        .question(question)
                        .optionText(optText)
                        .orderIndex(idx++)
                        .build();
                question.getOptions().add(optionRepository.save(opt));
            }
        }

        return mapper.toQuestionResponse(question);
    }

    @Transactional
    public SurveyQuestionResponse updateQuestion(Long surveyId, Long questionId, UpdateQuestionRequest request) {
        SurveyQuestion question = questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        question.setQuestionText(request.getQuestionText());
        return mapper.toQuestionResponse(questionRepository.save(question));
    }

    @Transactional
    public void archiveQuestion(Long surveyId, Long questionId) {
        SurveyQuestion question = questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        question.setArchived(true);
        questionRepository.save(question);
        log.info("Question archived: id={}", questionId);
    }

    @Transactional
    public void restoreQuestion(Long surveyId, Long questionId) {
        SurveyQuestion question = questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        if (question.isArchived()) {
            question.setArchived(false);
            question.setOrderIndex(questionRepository.findMaxOrderIndexBySurveyId(surveyId) + 1);
            questionRepository.save(question);
            log.info("Question restored: id={}", questionId);
        }
    }

    @Transactional
    public void deleteQuestion(Long surveyId, Long questionId) {
        SurveyQuestion question = questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        answerRepository.deleteByQuestionIdAndSurveyId(questionId, surveyId);
        questionRepository.delete(question);
        log.info("Question permanently deleted: id={}", questionId);
    }

    @Transactional
    public void moveQuestionUp(Long surveyId, Long questionId) {
        reorder(surveyId, questionId, -1);
    }

    @Transactional
    public void moveQuestionDown(Long surveyId, Long questionId) {
        reorder(surveyId, questionId, 1);
    }

    private void reorder(Long surveyId, Long questionId, int direction) {
        List<SurveyQuestion> active = questionRepository
                .findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(surveyId);

        int idx = -1;
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).getId().equals(questionId)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) throw new SurveyNotFoundException("Question not found: " + questionId);

        int swapIdx = idx + direction;
        if (swapIdx < 0 || swapIdx >= active.size()) return;

        SurveyQuestion current = active.get(idx);
        SurveyQuestion swap = active.get(swapIdx);
        int tempOrder = current.getOrderIndex();
        current.setOrderIndex(swap.getOrderIndex());
        swap.setOrderIndex(tempOrder);
        questionRepository.save(current);
        questionRepository.save(swap);
    }

    // ── Admin: Option CRUD ──────────────────────────────────────────────────

    @Transactional
    public SurveyOptionResponse addOption(Long surveyId, Long questionId, String optionText) {
        SurveyQuestion question = questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        int nextOrder = question.getOptions().size();
        SurveyQuestionOption option = SurveyQuestionOption.builder()
                .question(question)
                .optionText(optionText)
                .orderIndex(nextOrder)
                .build();
        return mapper.toOptionResponse(optionRepository.save(option));
    }

    @Transactional
    public void deleteOption(Long surveyId, Long questionId, Long optionId) {
        questionRepository.findByIdAndSurveyId(questionId, surveyId)
                .orElseThrow(() -> new SurveyNotFoundException("Question not found: " + questionId));
        SurveyQuestionOption option = optionRepository.findByIdAndQuestionId(optionId, questionId)
                .orElseThrow(() -> new SurveyNotFoundException("Option not found: " + optionId));
        optionRepository.delete(option);
    }

    // ── Student: Survey access & submit ────────────────────────────────────

    @Transactional(readOnly = true)
    public SurveyStatusResponse getSurveyStatusForInternship(
            Long internshipId,
            Long academicPeriodId,
            String studentEmail) {
        Internship internship = findStudentInternship(internshipId, studentEmail);
        if (!Objects.equals(internship.getInternshipPeriod(), academicPeriodId)) {
            throw new IllegalArgumentException("surveyPeriodMismatch");
        }

        return surveyRepository.findByAcademicPeriodId(academicPeriodId)
                .map(survey -> {
                    SurveySubmission submission = submissionRepository
                            .findBySurveyIdAndInternshipId(survey.getId(), internshipId)
                            .orElse(null);
                    boolean submitted = submission != null;
                    return SurveyStatusResponse.builder()
                            .surveyExists(true)
                            .alreadySubmitted(submitted)
                            .editable(canEditSurvey(survey))
                            .surveyId(survey.getId())
                            .surveyTitle(survey.getTitle())
                            .responseEditDeadline(survey.getResponseEditDeadline())
                            .submittedAt(submitted ? submission.getSubmittedAt() : null)
                            .submissionUpdatedAt(submitted ? submission.getUpdatedAt() : null)
                            .build();
                })
                .orElse(SurveyStatusResponse.builder()
                        .surveyExists(false)
                        .alreadySubmitted(false)
                        .editable(false)
                        .build());
    }

    @Transactional(readOnly = true)
    public StudentSurveyDetailResponse getSurveyForStudent(
            Long surveyId,
            Long internshipId,
            String studentEmail) {
        Survey survey = findSurvey(surveyId);
        Internship internship = findStudentInternship(internshipId, studentEmail);
        assertSurveyMatchesInternship(survey, internship);

        SurveySubmission submission = submissionRepository
                .findBySurveyIdAndInternshipId(surveyId, internshipId)
                .orElse(null);

        if (!survey.isActive() && submission == null) {
            throw new IllegalArgumentException("surveyNotActive");
        }
        return mapper.toStudentDetailResponse(survey, submission, canEditSurvey(survey));
    }

    @Transactional
    public void submitSurvey(
            Long surveyId,
            Long internshipId,
            SubmitSurveyRequest request,
            String studentEmail) {
        Survey survey = findSurvey(surveyId);
        Internship internship = findStudentInternship(internshipId, studentEmail);
        assertSurveyMatchesInternship(survey, internship);

        if (!survey.isActive()) {
            throw new IllegalArgumentException("surveyNotActive");
        }
        if (!canEditSurvey(survey)) {
            throw new IllegalStateException("surveyEditDeadlinePassed");
        }

        List<SubmitSurveyRequest.AnswerItem> answers = validateAnswers(survey, request);
        Set<Long> questionIds = answers.stream()
                .map(SubmitSurveyRequest.AnswerItem::getQuestionId)
                .collect(Collectors.toSet());

        SurveySubmission submission = submissionRepository
                .findBySurveyIdAndInternshipId(surveyId, internshipId)
                .orElseGet(() -> SurveySubmission.builder()
                        .survey(survey)
                        .internshipId(internshipId)
                        .build());
        boolean isUpdate = submission.getId() != null;
        if (isUpdate) {
            submission.setUpdatedAt(Instant.now());
        }
        submission = submissionRepository.save(submission);

        if (isUpdate && !questionIds.isEmpty()) {
            answerRepository.deleteBySubmissionIdAndQuestionIdIn(submission.getId(), questionIds);
            submission.getAnswers().removeIf(answer -> questionIds.contains(answer.getQuestionId()));
        }

        for (SubmitSurveyRequest.AnswerItem item : answers) {
            SurveyAnswer answer = SurveyAnswer.builder()
                    .submission(submission)
                    .questionId(item.getQuestionId())
                    .ratingValue(item.getRatingValue())
                    .optionId(item.getOptionId())
                    .textValue(item.getTextValue())
                    .build();
            answerRepository.save(answer);
        }

        log.info("Survey saved: surveyId={}, internshipId={}", surveyId, internshipId);
    }

    // ── Internal ────────────────────────────────────────────────────────────

    private boolean canEditSurvey(Survey survey) {
        return survey.isActive() && !isEditDeadlinePassed(survey);
    }

    private boolean isEditDeadlinePassed(Survey survey) {
        LocalDate deadline = survey.getResponseEditDeadline();
        return deadline != null && LocalDate.now().isAfter(deadline);
    }

    private Internship findStudentInternship(Long internshipId, String studentEmail) {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalStateException("internshipNotFound"));

        String ownerEmail = internship.getStudent().getUser().getEmail();
        if (!ownerEmail.equalsIgnoreCase(studentEmail)) {
            throw new IllegalStateException("forbidden");
        }
        if (internship.getCurrentStatus() != InternshipStatus.COMPLETED) {
            throw new IllegalStateException("internshipNotCompleted");
        }
        return internship;
    }

    private void assertSurveyMatchesInternship(Survey survey, Internship internship) {
        if (!Objects.equals(survey.getAcademicPeriodId(), internship.getInternshipPeriod())) {
            throw new IllegalArgumentException("surveyPeriodMismatch");
        }
    }

    private List<SubmitSurveyRequest.AnswerItem> validateAnswers(
            Survey survey,
            SubmitSurveyRequest request) {
        Map<Long, SurveyQuestion> activeQuestions = survey.getQuestions().stream()
                .filter(q -> !q.isArchived())
                .collect(Collectors.toMap(SurveyQuestion::getId, Function.identity()));

        Map<Long, SubmitSurveyRequest.AnswerItem> answersByQuestion = request.getAnswers().stream()
                .collect(Collectors.toMap(
                        SubmitSurveyRequest.AnswerItem::getQuestionId,
                        Function.identity(),
                        (first, second) -> second));

        if (!answersByQuestion.keySet().containsAll(activeQuestions.keySet())) {
            throw new IllegalArgumentException("surveyAnswersIncomplete");
        }

        for (SurveyQuestion question : activeQuestions.values()) {
            SubmitSurveyRequest.AnswerItem answer = answersByQuestion.get(question.getId());
            validateAnswer(question, answer);
        }

        return activeQuestions.keySet().stream()
                .map(answersByQuestion::get)
                .toList();
    }

    private void validateAnswer(SurveyQuestion question, SubmitSurveyRequest.AnswerItem answer) {
        if (question.getQuestionType() == QuestionType.RATING) {
            Integer rating = answer.getRatingValue();
            if (rating == null || rating < 1 || rating > 5) {
                throw new IllegalArgumentException("surveyAnswerInvalid");
            }
            return;
        }

        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            Long optionId = answer.getOptionId();
            boolean optionBelongsToQuestion = optionId != null && question.getOptions().stream()
                    .anyMatch(option -> option.getId().equals(optionId));
            if (!optionBelongsToQuestion) {
                throw new IllegalArgumentException("surveyAnswerInvalid");
            }
            return;
        }

        if (question.getQuestionType() == QuestionType.TEXT
                && (answer.getTextValue() == null || answer.getTextValue().isBlank())) {
            throw new IllegalArgumentException("surveyAnswerInvalid");
        }
    }

    private Survey findSurvey(Long id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new SurveyNotFoundException(id));
    }
}

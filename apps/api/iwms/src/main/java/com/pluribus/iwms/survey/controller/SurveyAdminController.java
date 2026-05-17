package com.pluribus.iwms.survey.controller;

import com.pluribus.iwms.survey.dto.*;
import com.pluribus.iwms.survey.service.SurveyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/surveys")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
public class SurveyAdminController {

    private final SurveyService surveyService;

    @GetMapping
    public ResponseEntity<List<SurveySummaryResponse>> listSurveys() {
        return ResponseEntity.ok(surveyService.listSurveys());
    }

    @PostMapping
    public ResponseEntity<SurveyDetailResponse> createSurvey(@Valid @RequestBody CreateSurveyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(surveyService.createSurvey(request));
    }

    @GetMapping("/{surveyId}")
    public ResponseEntity<SurveyDetailResponse> getSurvey(@PathVariable Long surveyId) {
        return ResponseEntity.ok(surveyService.getSurveyDetail(surveyId));
    }

    @PutMapping("/{surveyId}")
    public ResponseEntity<SurveyDetailResponse> updateSurvey(
            @PathVariable Long surveyId,
            @Valid @RequestBody UpdateSurveyRequest request) {
        return ResponseEntity.ok(surveyService.updateSurvey(surveyId, request));
    }

    @DeleteMapping("/{surveyId}")
    public ResponseEntity<Void> deleteSurvey(@PathVariable Long surveyId) {
        surveyService.deleteSurvey(surveyId);
        return ResponseEntity.noContent().build();
    }

    // ── Questions ───────────────────────────────────────────────────────────

    @PostMapping("/{surveyId}/questions")
    public ResponseEntity<SurveyQuestionResponse> addQuestion(
            @PathVariable Long surveyId,
            @Valid @RequestBody CreateQuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(surveyService.addQuestion(surveyId, request));
    }

    @PutMapping("/{surveyId}/questions/{questionId}")
    public ResponseEntity<SurveyQuestionResponse> updateQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId,
            @Valid @RequestBody UpdateQuestionRequest request) {
        return ResponseEntity.ok(surveyService.updateQuestion(surveyId, questionId, request));
    }

    @DeleteMapping("/{surveyId}/questions/{questionId}")
    public ResponseEntity<Void> archiveQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.archiveQuestion(surveyId, questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{surveyId}/questions/{questionId}/archive")
    public ResponseEntity<Void> archiveQuestionExplicit(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.archiveQuestion(surveyId, questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{surveyId}/questions/{questionId}/restore")
    public ResponseEntity<Void> restoreQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.restoreQuestion(surveyId, questionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{surveyId}/questions/{questionId}/hard-delete")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.deleteQuestion(surveyId, questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{surveyId}/questions/{questionId}/move-up")
    public ResponseEntity<Void> moveUp(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.moveQuestionUp(surveyId, questionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{surveyId}/questions/{questionId}/move-down")
    public ResponseEntity<Void> moveDown(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {
        surveyService.moveQuestionDown(surveyId, questionId);
        return ResponseEntity.ok().build();
    }

    // ── Options ─────────────────────────────────────────────────────────────

    @PostMapping("/{surveyId}/questions/{questionId}/options")
    public ResponseEntity<SurveyOptionResponse> addOption(
            @PathVariable Long surveyId,
            @PathVariable Long questionId,
            @Valid @RequestBody OptionTextRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(surveyService.addOption(surveyId, questionId, request.text()));
    }

    @DeleteMapping("/{surveyId}/questions/{questionId}/options/{optionId}")
    public ResponseEntity<Void> deleteOption(
            @PathVariable Long surveyId,
            @PathVariable Long questionId,
            @PathVariable Long optionId) {
        surveyService.deleteOption(surveyId, questionId, optionId);
        return ResponseEntity.noContent().build();
    }

    public record OptionTextRequest(@NotBlank String text) {}
}

package com.pluribus.iwms.survey.controller;

import com.pluribus.iwms.survey.dto.StudentSurveyDetailResponse;
import com.pluribus.iwms.survey.dto.SurveyStatusResponse;
import com.pluribus.iwms.survey.dto.SubmitSurveyRequest;
import com.pluribus.iwms.survey.service.SurveyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/surveys")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentSurveyController {

    private final SurveyService surveyService;

    @GetMapping("/internship/{internshipId}/status")
    public ResponseEntity<SurveyStatusResponse> getSurveyStatus(
            @PathVariable Long internshipId,
            @RequestParam Long academicPeriodId,
            Authentication authentication) {
        return ResponseEntity.ok(
                surveyService.getSurveyStatusForInternship(
                        internshipId,
                        academicPeriodId,
                        authentication.getName()));
    }

    @GetMapping("/{surveyId}")
    public ResponseEntity<StudentSurveyDetailResponse> getSurvey(
            @PathVariable Long surveyId,
            @RequestParam Long internshipId,
            Authentication authentication) {
        return ResponseEntity.ok(surveyService.getSurveyForStudent(
                surveyId,
                internshipId,
                authentication.getName()));
    }

    @PostMapping("/{surveyId}/internship/{internshipId}/submit")
    public ResponseEntity<Void> submitSurvey(
            @PathVariable Long surveyId,
            @PathVariable Long internshipId,
            @Valid @RequestBody SubmitSurveyRequest request,
            Authentication authentication) {
        surveyService.submitSurvey(surveyId, internshipId, request, authentication.getName());
        return ResponseEntity.ok().build();
    }
}

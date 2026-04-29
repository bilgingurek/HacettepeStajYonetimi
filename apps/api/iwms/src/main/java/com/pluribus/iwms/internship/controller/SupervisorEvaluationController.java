package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.service.SupervisorEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supervisor/evaluations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Supervisor Evaluation", description = "APIs for supervisor evaluation of internship applications")
@PreAuthorize("hasRole('SUPERVISOR')")
public class SupervisorEvaluationController {

    private final SupervisorEvaluationService supervisorEvaluationService;

    @GetMapping
    @Operation(
        summary = "Get evaluations assigned to supervisor",
        description = "Retrieve a paginated list of internship applications assigned to the authenticated supervisor for evaluation"
    )
    public ResponseEntity<Page<SupervisorEvaluationListResponse>> getEvaluations(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Filter by evaluation status") 
            @RequestParam(required = false) EvaluationStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Supervisor {} requesting evaluations with status: {}", email, status);
        
        Page<SupervisorEvaluationListResponse> evaluations = 
            supervisorEvaluationService.getEvaluationsByEmail(email, status, pageable);
        
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping("/{internshipId}")
    @Operation(
        summary = "Get detailed evaluation information",
        description = "Retrieve detailed information about a specific internship evaluation including student info, internship details, and reports"
    )
    public ResponseEntity<SupervisorEvaluationDetailResponse> getEvaluationDetail(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Internship ID") 
            @PathVariable Long internshipId) {
        
        log.info("Supervisor {} requesting evaluation detail for internship {}", email, internshipId);
        
        SupervisorEvaluationDetailResponse evaluation = 
            supervisorEvaluationService.getEvaluationDetailByEmail(internshipId, email);
        
        return ResponseEntity.ok(evaluation);
    }

    @PostMapping("/{internshipId}/draft")
    @Operation(
        summary = "Save evaluation draft",
        description = "Save or update an evaluation draft without final submission"
    )
    public ResponseEntity<SupervisorEvaluationDetailResponse> saveEvaluationDraft(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Internship ID") 
            @PathVariable Long internshipId,
            @Valid @RequestBody SaveEvaluationRequest request) {
        
        log.info("Supervisor {} saving evaluation draft for internship {}", email, internshipId);
        
        SupervisorEvaluationDetailResponse evaluation = 
            supervisorEvaluationService.saveEvaluationDraftByEmail(internshipId, email, request);
        
        return ResponseEntity.ok(evaluation);
    }

    @PostMapping("/{internshipId}/sign")
    @Operation(
        summary = "Sign evaluation document",
        description = "Sign the evaluation document to approve the report evaluation"
    )
    public ResponseEntity<SupervisorEvaluationDetailResponse> signEvaluation(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Internship ID") 
            @PathVariable Long internshipId,
            @Valid @RequestBody SignEvaluationRequest request) {
        
        log.info("Supervisor {} signing evaluation for internship {}", email, internshipId);
        
        SupervisorEvaluationDetailResponse evaluation = 
            supervisorEvaluationService.signEvaluationByEmail(internshipId, email, request);
        
        return ResponseEntity.ok(evaluation);
    }

    @PostMapping("/{internshipId}/submit")
    @Operation(
        summary = "Submit final evaluation",
        description = "Submit the final evaluation after completion and signing"
    )
    public ResponseEntity<SupervisorEvaluationDetailResponse> submitEvaluation(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Internship ID") 
            @PathVariable Long internshipId) {
        
        log.info("Supervisor {} submitting final evaluation for internship {}", email, internshipId);
        
        SupervisorEvaluationDetailResponse evaluation = 
            supervisorEvaluationService.submitEvaluationByEmail(internshipId, email);
        
        return ResponseEntity.ok(evaluation);
    }

    @GetMapping("/{internshipId}/reports/{reportId}")
    @Operation(
        summary = "Download internship report",
        description = "Download a specific internship report document for review"
    )
    public ResponseEntity<byte[]> downloadReport(
            @AuthenticationPrincipal String email,
            @Parameter(description = "Internship ID") 
            @PathVariable Long internshipId,
            @Parameter(description = "Report ID") 
            @PathVariable Long reportId) {
        
        log.info("Supervisor {} downloading report {} for internship {}", 
                email, reportId, internshipId);
        
        // TODO: Implement file download logic
        // This would typically involve:
        // 1. Validate supervisor access to the internship
        // 2. Retrieve the document from storage
        // 3. Return the file content with appropriate headers
        
        return ResponseEntity.notFound().build();
    }
}
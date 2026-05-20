package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.dto.SupervisorApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.SupervisorApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.SupervisorEvaluationRequest;
import com.pluribus.iwms.internship.service.SupervisorEvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supervisor/internship-evaluations")
@PreAuthorize("hasRole('SUPERVISOR')")
@RequiredArgsConstructor
public class SupervisorEvaluationController {

    private final SupervisorEvaluationService evaluationService;

    @GetMapping
    public ResponseEntity<List<SupervisorApplicationSummaryResponse>> listApplications() {
        return ResponseEntity.ok(evaluationService.listApplications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupervisorApplicationDetailResponse> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(evaluationService.getDetail(id));
    }

    @PostMapping("/{id}/evaluate")
    public ResponseEntity<SupervisorApplicationDetailResponse> submitEvaluation(
            @PathVariable Long id,
            @Valid @RequestBody SupervisorEvaluationRequest req,
            @AuthenticationPrincipal String supervisorEmail
    ) {
        return ResponseEntity.ok(evaluationService.submitEvaluation(id, req, supervisorEmail));
    }

    @GetMapping("/{id}/documents/{type}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            @PathVariable InternshipDocumentType type
    ) {
        return evaluationService.downloadDocument(id, type);
    }
}

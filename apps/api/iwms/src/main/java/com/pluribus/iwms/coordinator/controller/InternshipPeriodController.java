package com.pluribus.iwms.coordinator.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.coordinator.dto.request.CreateInternshipPeriodRequest;
import com.pluribus.iwms.coordinator.dto.request.UpdateDeadlineRequest;
import com.pluribus.iwms.coordinator.dto.response.InternshipPeriodResponse;
import com.pluribus.iwms.coordinator.service.InternshipPeriodService;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coordinator/periods")
@RequiredArgsConstructor
public class InternshipPeriodController {

    private final InternshipPeriodService periodService;

    @Auditable(actionType = "CREATE", targetEntity = "INTERNSHIP_PERIOD")
    @PostMapping
    @PreAuthorize("hasRole('COORDINATOR')")
    public ResponseEntity<InternshipPeriodResponse> createPeriod(
            @Valid @RequestBody CreateInternshipPeriodRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(periodService.createPeriod(request, email));
    }

    @GetMapping
    @PreAuthorize("hasRole('COORDINATOR')")
    public ResponseEntity<List<InternshipPeriodResponse>> getAllPeriods() {
        return ResponseEntity.ok(periodService.getAllPeriods());
    }

    @GetMapping("/active")
    public ResponseEntity<List<InternshipPeriodResponse>> getActivePeriods() {
        return ResponseEntity.ok(periodService.getActivePeriods());
    }

    @Auditable(actionType = "UPDATE", targetEntity = "INTERNSHIP_PERIOD")
    @PatchMapping("/{id}/deadline")
    @PreAuthorize("hasRole('COORDINATOR')")
    public ResponseEntity<InternshipPeriodResponse> updateDeadline(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeadlineRequest request) {
        return ResponseEntity.ok(periodService.updateDeadline(id, request));
    }

    @Auditable(actionType = "DELETE", targetEntity = "INTERNSHIP_PERIOD")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('COORDINATOR')")
    public ResponseEntity<InternshipPeriodResponse> deactivatePeriod(@PathVariable Long id) {
        return ResponseEntity.ok(periodService.deactivatePeriod(id));
    }
}

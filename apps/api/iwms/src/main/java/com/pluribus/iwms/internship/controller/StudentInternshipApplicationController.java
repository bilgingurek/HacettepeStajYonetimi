package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.service.StudentInternshipApplicationService;
import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student/internship-applications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentInternshipApplicationController {

    private final StudentInternshipApplicationService service;

    @GetMapping("/overview")
    public ResponseEntity<StudentInternshipOverviewResponse> overview(
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(service.overview(email));
    }

    @PostMapping("/draft")
    public ResponseEntity<InternshipDraftResponse> createOrGetDraft(
            @AuthenticationPrincipal String email,
            @RequestParam CourseCode courseCode
    ) {
        return ResponseEntity.ok(service.createOrGetDraft(email, courseCode));
    }

    @GetMapping("/{internshipId}")
    public ResponseEntity<InternshipDetailsResponse> details(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId
    ) {
        return ResponseEntity.ok(service.details(email, internshipId));
    }

    @Auditable(actionType = "UPDATE", targetEntity = "INTERNSHIP")
    @PutMapping("/{internshipId}")
    public ResponseEntity<InternshipDetailsResponse> updateDetails(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId,
            @Valid @RequestBody UpdateInternshipDetailsRequest req
    ) {
        return ResponseEntity.ok(service.updateDetails(email, internshipId, req));
    }

    @Auditable(actionType = "CREATE", targetEntity = "INTERNSHIP_DOCUMENT")
    @PostMapping("/{internshipId}/documents/{type}")
    public ResponseEntity<InternshipDetailsResponse> uploadDocument(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId,
            @PathVariable InternshipDocumentType type,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(service.uploadDocument(email, internshipId, type, file));
    }

    @GetMapping("/{internshipId}/documents/{type}/download")
    public ResponseEntity<Resource> downloadDocument(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId,
            @PathVariable InternshipDocumentType type
    ) {
        return service.downloadDocument(email, internshipId, type);
    }

    @Auditable(actionType = "DELETE", targetEntity = "INTERNSHIP_DOCUMENT")
    @DeleteMapping("/{internshipId}/documents/{type}")
    public ResponseEntity<InternshipDetailsResponse> deleteDocument(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId,
            @PathVariable InternshipDocumentType type
    ) {
        return ResponseEntity.ok(service.deleteDocument(email, internshipId, type));
    }

    @Auditable(actionType = "CREATE", targetEntity = "INTERNSHIP_SUBMISSION")
    @PostMapping("/{internshipId}/submit")
    public ResponseEntity<InternshipDetailsResponse> submit(
            @AuthenticationPrincipal String email,
            @PathVariable Long internshipId,
            @Valid @RequestBody SubmitDocumentsRequest req
    ) {
        return ResponseEntity.ok(service.submitDocuments(email, internshipId, req));
    }
}


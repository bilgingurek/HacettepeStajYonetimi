package com.pluribus.iwms.internship.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.ApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.ApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.ReviewDecisionRequest;
import com.pluribus.iwms.internship.service.InternshipReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/review/internship-applications")
@PreAuthorize("hasRole('COORDINATOR') or hasRole('TEACHING_ASSISTANT')")
@RequiredArgsConstructor
public class InternshipReviewController {

    private final InternshipReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<ApplicationSummaryResponse>> listApplications(
            @RequestParam(name = "status", required = false) List<InternshipStatus> statuses,
            @RequestParam(name = "search", required = false, defaultValue = "") String search,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(reviewService.listApplicationsPaged(statuses, search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDetailResponse> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getDetail(id));
    }

    @Auditable(actionType = "UPDATE", targetEntity = "INTERNSHIP_REVIEW")
    @PostMapping("/{id}/review")
    public ResponseEntity<ApplicationDetailResponse> review(
            @PathVariable Long id,
            @Valid @RequestBody ReviewDecisionRequest req,
            @AuthenticationPrincipal String reviewerEmail
    ) {
        return ResponseEntity.ok(reviewService.submitReview(id, req, reviewerEmail));
    }

    @GetMapping("/{id}/documents/{type}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            @PathVariable InternshipDocumentType type
    ) {
        return reviewService.downloadDocument(id, type);
    }
}

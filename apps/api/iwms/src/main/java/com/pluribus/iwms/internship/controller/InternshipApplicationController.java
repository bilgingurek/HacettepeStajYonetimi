package com.pluribus.iwms.internship.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.internship.dto.response.InternshipApplicationResponse;
import com.pluribus.iwms.internship.service.InternshipApplicationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/applications")
@RequiredArgsConstructor
public class InternshipApplicationController {

    private final InternshipApplicationService applicationService;

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<InternshipApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(applicationService.getMyApplications(email));
    }
}

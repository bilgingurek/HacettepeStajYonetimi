package com.pluribus.iwms.internshipannouncement.controller;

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

import com.pluribus.iwms.internshipannouncement.dto.request.CreateAnnouncementRequest;
import com.pluribus.iwms.internshipannouncement.dto.response.AnnouncementResponse;
import com.pluribus.iwms.internshipannouncement.service.InternshipAnnouncementService;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/internship-announcements")
@RequiredArgsConstructor
public class InternshipAnnouncementController {

    private final InternshipAnnouncementService announcementService;

    @Auditable(actionType = "CREATE", targetEntity = "ANNOUNCEMENT")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnnouncementResponse> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(announcementService.createAnnouncement(request, email));
    }

    @GetMapping
    public ResponseEntity<List<AnnouncementResponse>> getActiveAnnouncements() {
        return ResponseEntity.ok(announcementService.getAllActiveAnnouncements());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AnnouncementResponse>> getAllAnnouncementsForAdmin() {
        return ResponseEntity.ok(announcementService.getAllAnnouncementsForAdmin());
    }

    @Auditable(actionType = "DELETE", targetEntity = "ANNOUNCEMENT")
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnnouncementResponse> deactivateAnnouncement(@PathVariable Long id) {
        return ResponseEntity.ok(announcementService.deactivateAnnouncement(id));
    }
}

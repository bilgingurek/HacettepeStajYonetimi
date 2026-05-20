package com.pluribus.iwms.notification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.notification.dto.request.CreateStudentNotificationRequest;
import com.pluribus.iwms.notification.dto.request.UpdateStudentNotificationRequest;
import com.pluribus.iwms.notification.dto.response.NotificationRecipientResponse;
import com.pluribus.iwms.notification.dto.response.StudentNotificationResponse;
import com.pluribus.iwms.notification.service.StudentNotificationService;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class StudentNotificationController {

    private final StudentNotificationService studentNotificationService;

    @Auditable(actionType = "CREATE", targetEntity = "NOTIFICATION")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<List<StudentNotificationResponse>> createNotification(
            @Valid @RequestBody CreateStudentNotificationRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(studentNotificationService.createNotification(request, email));
    }

    @GetMapping("/recipients/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<List<NotificationRecipientResponse>> getStudentRecipients() {
        return ResponseEntity.ok(studentNotificationService.getStudentRecipients());
    }

    @GetMapping("/created")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<List<StudentNotificationResponse>> getCreatedNotifications(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(studentNotificationService.getNotificationsCreatedBy(email));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<StudentNotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(studentNotificationService.getNotificationsForStudent(email));
    }

    @PatchMapping("/{notificationId}/read")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentNotificationResponse> markAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(studentNotificationService.markAsRead(notificationId, email));
    }

    @Auditable(actionType = "UPDATE", targetEntity = "NOTIFICATION")
    @PutMapping("/dispatch/{dispatchGroupId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<List<StudentNotificationResponse>> updateDispatchGroup(
            @PathVariable String dispatchGroupId,
            @Valid @RequestBody UpdateStudentNotificationRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(studentNotificationService.updateDispatchGroup(dispatchGroupId, request, email));
    }

    @Auditable(actionType = "DELETE", targetEntity = "NOTIFICATION")
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> deleteMyNotification(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal String email) {
        studentNotificationService.deleteMyNotification(notificationId, email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Auditable(actionType = "DELETE", targetEntity = "NOTIFICATION")
    @DeleteMapping("/dispatch/{dispatchGroupId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    public ResponseEntity<Void> deleteDispatchGroup(
            @PathVariable String dispatchGroupId,
            @AuthenticationPrincipal String email) {
        studentNotificationService.deleteDispatchGroup(dispatchGroupId, email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}

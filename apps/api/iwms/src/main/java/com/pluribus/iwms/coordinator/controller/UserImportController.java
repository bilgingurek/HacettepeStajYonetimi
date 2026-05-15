package com.pluribus.iwms.coordinator.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import com.pluribus.iwms.coordinator.dto.CreateStudentRequest;
import com.pluribus.iwms.coordinator.dto.CreateStudentResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.service.UserImportService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coordinator/students")
@RequiredArgsConstructor
public class UserImportController {

    private final UserImportService userImportService;

    /**
     * Upload an .xlsx file to import or update student accounts in bulk.
     * COORDINATOR and ADMIN only.
     */
    @Auditable(actionType = "CREATE", targetEntity = "USER_IMPORT")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<StudentImportResultResponse> importStudents(
            @RequestParam("file") MultipartFile file) {

        StudentImportResultResponse result = userImportService.importStudents(file);
        return ResponseEntity.ok(result);
    }

    /**
     * Create a single student account (user + profile).
     * COORDINATOR and ADMIN only.
     */
    @Auditable(actionType = "CREATE", targetEntity = "USER")
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<CreateStudentResponse> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {

        CreateStudentResponse response = userImportService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

package com.pluribus.iwms.coordinator.controller;

import com.pluribus.iwms.coordinator.dto.CreateStudentRequest;
import com.pluribus.iwms.coordinator.dto.CreateStudentResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.service.StudentImportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

@RestController
@RequestMapping("/api/coordinator/students")
@RequiredArgsConstructor
public class StudentImportController {

    private final StudentImportService studentImportService;

    /**
     * Upload an .xlsx file to import or update student accounts in bulk.
     * COORDINATOR and ADMIN only.
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<StudentImportResultResponse> importStudents(
            @RequestParam("file") MultipartFile file) {

        StudentImportResultResponse result = studentImportService.importStudents(file);
        return ResponseEntity.ok(result);
    }

    /**
     * Create a single student account (user + profile).
     * COORDINATOR and ADMIN only.
     */
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<CreateStudentResponse> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {

        CreateStudentResponse response = studentImportService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

package com.pluribus.iwms.internship.controller;

import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
import com.pluribus.iwms.internship.service.StudentInternshipHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/internships")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentInternshipHistoryController {

    private final StudentInternshipHistoryService historyService;

    @GetMapping("/history")
    public ResponseEntity<List<InternshipHistoryItemResponse>> getHistory(
            @AuthenticationPrincipal String studentEmail
    ) {
        return ResponseEntity.ok(historyService.getHistory(studentEmail));
    }
}

package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import com.pluribus.iwms.internship.domain.enums.FinalDecision;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorEvaluationDetailResponse {
    
    // Evaluation info
    private Long evaluationId;
    private EvaluationStatus status;
    private Map<String, Object> surveyAnswers;
    private Integer attendanceRating;
    private Integer technicalCompetenceRating;
    private Integer professionalBehaviorRating;
    private Integer communicationRating;
    private Integer reportQualityRating;
    private Integer overallPerformanceRating;
    private String supervisorComments;
    private FinalDecision finalDecision;
    private boolean isSigned;
    private String signedBy;
    private Instant signedAt;
    private Instant submittedAt;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Internship info
    private InternshipInfo internship;
    
    // Student info
    private StudentInfo student;
    
    // Reports info
    private List<InternshipReportInfo> reports;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternshipInfo {
        private Long id;
        private String title;
        private String companyName;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer workingDays;
        private String internshipType;
        private String courseCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentInfo {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String studentNumber;
        private String department;
        private Integer classYear;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternshipReportInfo {
        private Long id;
        private String originalFilename;
        private String documentType;
        private Long fileSizeBytes;
        private Instant uploadedAt;
        private String downloadUrl;
    }
}
package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipEvaluation;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.SupervisorApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.SupervisorApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.SupervisorEvaluationRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipEvaluationRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupervisorEvaluationService {

    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final InternshipEvaluationRepository internshipEvaluationRepository;
    private final UserRepository userRepository;
    private final StudentNotificationRepository studentNotificationRepository;

    @Transactional(readOnly = true)
    public List<SupervisorApplicationSummaryResponse> listApplications() {
        return internshipRepository
                .findByCurrentStatusIn(List.of(InternshipStatus.WAITING_COMPANY_CONFIRMATION))
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupervisorApplicationDetailResponse getDetail(Long internshipId) {
        Internship internship = requireInternship(internshipId);
        return toDetail(internship);
    }

    @Transactional
    public SupervisorApplicationDetailResponse submitEvaluation(
            Long internshipId,
            SupervisorEvaluationRequest req,
            String supervisorEmail
    ) {
        Internship internship = requireInternship(internshipId);

        if (internship.getCurrentStatus() != InternshipStatus.WAITING_COMPANY_CONFIRMATION) {
            throw new IllegalStateException("invalidStateTransition");
        }

        User supervisor = userRepository.findByEmail(supervisorEmail)
                .orElseThrow(() -> new IllegalStateException("supervisorNotFound"));

        // Persist evaluation
        InternshipEvaluation evaluation = InternshipEvaluation.builder()
                .internship(internship)
                .supervisorUserId(supervisor.getId())
                .supervisorEmail(supervisorEmail)
                .technicalSkills(req.getTechnicalSkills())
                .communication(req.getCommunication())
                .punctuality(req.getPunctuality())
                .overallPerformance(req.getOverallPerformance())
                .comments(req.getComments())
                .signedAt(Instant.now())
                .build();
        internshipEvaluationRepository.save(evaluation);

        // Advance to coordinator review queue
        internship.setCurrentStatus(InternshipStatus.UNDER_REVIEW);
        internshipRepository.save(internship);

        // Notify the student
        sendStudentNotification(internship, supervisor);

        return toDetail(internship);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadDocument(Long internshipId, InternshipDocumentType type) {
        requireInternship(internshipId);

        InternshipDocument doc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internshipId, type)
                .orElseThrow(() -> new IllegalStateException("documentNotFound"));

        Path filePath = Path.of(doc.getStoragePath());
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            throw new RuntimeException("fileReadFailed", e);
        }

        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("fileNotReadable");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(doc.getOriginalFilename()).build().toString())
                .body(resource);
    }

    private void sendStudentNotification(Internship internship, User supervisor) {
        User student = internship.getStudent().getUser();

        String course = internship.getCourseCode() != null
                ? internship.getCourseCode().name()
                : "Internship";
        String title = course + " evaluated by supervisor";
        String body = "Your supervisor has signed your evaluation. The application is now under coordinator review.";

        StudentNotification notification = StudentNotification.builder()
                .recipientUser(student)
                .createdBy(supervisor)
                .dispatchGroupId(UUID.randomUUID().toString())
                .title(title)
                .message(body)
                .build();
        studentNotificationRepository.save(notification);
    }

    private SupervisorApplicationSummaryResponse toSummary(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();
        return SupervisorApplicationSummaryResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .courseCode(internship.getCourseCode() != null ? internship.getCourseCode().name() : null)
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .submittedAt(internship.getUpdatedAt())
                .build();
    }

    private SupervisorApplicationDetailResponse toDetail(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();

        var reportDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.REPORT);
        var resultDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.RESULT);

        Optional<InternshipEvaluation> latestEvaluation = internshipEvaluationRepository
                .findTopByInternshipIdOrderBySignedAtDesc(internship.getId());

        return SupervisorApplicationDetailResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .courseCode(internship.getCourseCode())
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .companyName(internship.getCompanyName())
                .supervisorEmail(internship.getSupervisorEmail())
                .supervisorName(internship.getSupervisorName())
                .reportUploaded(reportDoc.isPresent())
                .reportFileName(reportDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .resultUploaded(resultDoc.isPresent())
                .resultFileName(resultDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .submittedAt(internship.getUpdatedAt())
                .evaluationId(latestEvaluation.map(InternshipEvaluation::getId).orElse(null))
                .evaluationSupervisorEmail(latestEvaluation.map(InternshipEvaluation::getSupervisorEmail).orElse(null))
                .evaluationTechnicalSkills(latestEvaluation.map(InternshipEvaluation::getTechnicalSkills).orElse(null))
                .evaluationCommunication(latestEvaluation.map(InternshipEvaluation::getCommunication).orElse(null))
                .evaluationPunctuality(latestEvaluation.map(InternshipEvaluation::getPunctuality).orElse(null))
                .evaluationOverallPerformance(latestEvaluation.map(InternshipEvaluation::getOverallPerformance).orElse(null))
                .evaluationComments(latestEvaluation.map(InternshipEvaluation::getComments).orElse(null))
                .evaluationSignedAt(latestEvaluation.map(InternshipEvaluation::getSignedAt).orElse(null))
                .build();
    }

    private Internship requireInternship(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalStateException("internshipNotFound"));
    }
}

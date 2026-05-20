package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.ApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.ApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.ReviewDecisionRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InternshipReviewService {

    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final InternshipReviewRepository internshipReviewRepository;
    private final UserRepository userRepository;
    private final StudentNotificationRepository studentNotificationRepository;

    /**
     * Statuses surfaced to the coordinator/TA review queue. The queue is
     * <em>read-only</em> for everything except {@link InternshipStatus#UNDER_REVIEW};
     * the supervisor must sign the evaluation while the application is in
     * {@link InternshipStatus#WAITING_COMPANY_CONFIRMATION}, and the coordinator
     * only needs visibility (not action) during that step.
     * {@link #submitReview} enforces the action gate.
     */
    private static final List<InternshipStatus> COORDINATOR_VISIBLE_STATUSES = List.of(
            InternshipStatus.WAITING_COMPANY_CONFIRMATION,
            InternshipStatus.UNDER_REVIEW
    );

    @Transactional(readOnly = true)
    public List<ApplicationSummaryResponse> listApplications() {
        return internshipRepository
                .findByCurrentStatusIn(COORDINATOR_VISIBLE_STATUSES)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    private static final List<InternshipStatus> REVIEWABLE_STATUSES = List.of(
            InternshipStatus.SUBMITTED,
            InternshipStatus.RULE_CHECK_FAILED,
            InternshipStatus.WAITING_COMPANY_CONFIRMATION,
            InternshipStatus.WAITING_DOCUMENTS,
            InternshipStatus.UNDER_REVIEW,
            InternshipStatus.REVISION_REQUIRED,
            InternshipStatus.APPROVED,
            InternshipStatus.REJECTED,
            InternshipStatus.INVALIDATED,
            InternshipStatus.COMPLETED
    );

    @Transactional(readOnly = true)
    public Page<ApplicationSummaryResponse> listApplicationsPaged(
            List<InternshipStatus> statuses,
            String search,
            Pageable pageable) {
        List<InternshipStatus> effective = (statuses == null || statuses.isEmpty())
                ? REVIEWABLE_STATUSES
                : statuses;
        String searchClean = (search == null) ? "" : search.trim();
        return internshipRepository
                .findReviewableByStatusesAndSearch(effective, searchClean, pageable)
                .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public ApplicationDetailResponse getDetail(Long internshipId) {
        Internship internship = requireInternship(internshipId);
        return toDetail(internship);
    }

    @Transactional
    public ApplicationDetailResponse submitReview(Long internshipId, ReviewDecisionRequest req, String reviewerEmail) {
        Internship internship = requireInternship(internshipId);

        if (internship.getCurrentStatus() != InternshipStatus.UNDER_REVIEW) {
            throw new IllegalStateException("invalidStateTransition");
        }

        User reviewer = userRepository.findByEmail(reviewerEmail)
                .orElseThrow(() -> new IllegalStateException("reviewerNotFound"));

        // Coordinator/TA approval finalizes the workflow because the supervisor
        // has already signed the evaluation in the preceding WAITING_COMPANY_CONFIRMATION
        // step. APPROVED therefore transitions directly to COMPLETED.
        InternshipStatus newStatus = switch (req.getDecision()) {
            case APPROVED -> InternshipStatus.COMPLETED;
            case REJECTED -> InternshipStatus.REJECTED;
            case REVISION_REQUIRED -> InternshipStatus.REVISION_REQUIRED;
        };
        internship.setCurrentStatus(newStatus);
        internshipRepository.save(internship);

        InternshipReview review = InternshipReview.builder()
                .internship(internship)
                .reviewerUserId(reviewer.getId())
                .reviewerEmail(reviewerEmail)
                .decision(req.getDecision())
                .message(req.getMessage())
                .reviewedAt(Instant.now())
                .build();
        internshipReviewRepository.save(review);

        sendStudentNotification(internship, reviewer, req.getDecision(), req.getMessage());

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

    private void sendStudentNotification(Internship internship, User reviewer, ReviewDecision decision, String message) {
        User student = internship.getStudent().getUser();

        String course = internship.getCourseCode() != null ? internship.getCourseCode().name() : "Internship";
        String title = switch (decision) {
            case APPROVED -> course + " application approved";
            case REJECTED -> course + " application rejected";
            case REVISION_REQUIRED -> course + " application requires revision";
        };
        String body = (message != null && !message.isBlank())
                ? message
                : title + ".";

        StudentNotification notification = StudentNotification.builder()
                .recipientUser(student)
                .createdBy(reviewer)
                .dispatchGroupId(UUID.randomUUID().toString())
                .title(title)
                .message(body)
                .build();
        studentNotificationRepository.save(notification);
    }

    private ApplicationSummaryResponse toSummary(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();
        return ApplicationSummaryResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .studentUserId(user.getId())
                .courseCode(internship.getCourseCode() != null ? internship.getCourseCode().name() : null)
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .submittedAt(internship.getUpdatedAt())
                .build();
    }

    private ApplicationDetailResponse toDetail(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();

        var reportDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.REPORT);
        var resultDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.RESULT);

        var latestReview = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(internship.getId());

        return ApplicationDetailResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .studentUserId(user.getId())
                .courseCode(internship.getCourseCode())
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .supervisorEmail(internship.getSupervisorEmail())
                .supervisorName(internship.getSupervisorName())
                .companyName(internship.getCompanyName())
                .reportUploaded(reportDoc.isPresent())
                .reportFileName(reportDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .resultUploaded(resultDoc.isPresent())
                .resultFileName(resultDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .submittedAt(internship.getUpdatedAt())
                .reviewerEmail(latestReview.map(InternshipReview::getReviewerEmail).orElse(null))
                .reviewDecision(latestReview.map(InternshipReview::getDecision).orElse(null))
                .reviewMessage(latestReview.map(InternshipReview::getMessage).orElse(null))
                .reviewedAt(latestReview.map(InternshipReview::getReviewedAt).orElse(null))
                .build();
    }

    private Internship requireInternship(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalStateException("internshipNotFound"));
    }
}
